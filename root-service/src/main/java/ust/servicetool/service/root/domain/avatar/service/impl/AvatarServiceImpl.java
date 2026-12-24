package ust.servicetool.service.root.domain.avatar.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.exception.FileStorageException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.avatar.Avatar;
import ust.servicetool.service.root.domain.avatar.AvatarItem;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.service.root.domain.avatar.exception.code.AvatarExceptionCode;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.utils.TransactionUtils;
import ust.servicetool.service.root.domain.avatar.mapper.AvatarItemMapper;
import ust.servicetool.service.root.domain.avatar.mapper.AvatarMapper;
import ust.servicetool.service.root.domain.avatar.repository.AvatarRepository;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.utils.ImageUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Lazy})
public class AvatarServiceImpl implements AvatarService {

    private static final String TYPE_TEMPLATE = "%s.%s";

    private static final String AVATAR_PATH_TEMPLATE = "users/%d/avatars/%s/%s";
    private static final String AVATAR_DEFAULT_CONTENT_TYPE = MediaType.IMAGE_PNG_VALUE;
    private static final String IMAGE_CONTENT_TYPE_PREFIX = "image/";
    private static final String AVATAR_DESCRIPTION_TEMPLATE = "%s image for avatar of user id=%d";
    private static final long MAX_IMAGE_PIXELS = 40_000_000L;

    private final AvatarRepository avatarRepository;
    private final AvatarMapper avatarMapper;
    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final AvatarItemMapper avatarItemMapper;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public Optional<Avatar> findByUserId(Long userId) {
        return avatarRepository.findByUserId(userId);
    }

    @Override
    public Map<AvatarSize, String> findAllItemsWithLinksMap(Long userId) {
        return findByUserId(userId)
                .map(this::buildItemsWithLinksMap)
                .orElseGet(Map::of);
    }

    @Override
    public Map<Long, Map<AvatarSize, String>> findAllItemsWithLinksMapsByUserIds(Collection<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return avatarRepository.findAllByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(avatar -> avatar.getUser().getId(), this::buildItemsWithLinksMap));
    }

    private Map<AvatarSize, String> buildItemsWithLinksMap(Avatar avatar) {
        return avatar.getItems().stream()
                .collect(Collectors.toMap(AvatarItem::getAvatarSize, item -> {
                    var objectName = item.getDocument().getS3ObjectName();
                    return fileStorageService.getLink(objectName);
                }));
    }

    @Override
    public Map<String, String> findAllItemsWithLinksStringMap(Long userId) {
        return findAllItemsWithLinksMap(userId).entrySet().stream()
                .collect(Collectors.toMap(entry -> entry.getKey().toString(), Map.Entry::getValue));
    }

    @Override
    @Transactional
    public Avatar create(Long userId, MultipartFile file) {
        var user = userService.getByIdOrThrow(userId);
        userService.checkIsNotDeleted(user);
        var originalImage = readImage(file);
        findByUserId(user.getId())
                .ifPresent(this::delete);
        var avatar = avatarMapper.build(user);
        var items = buildAvatarItems(avatar, userId, file, originalImage);
        avatar.getItems().addAll(items);
        return avatarRepository.save(avatar);
    }

    private BufferedImage readImage(MultipartFile file) {
        if (!StringUtils.startsWith(file.getContentType(), IMAGE_CONTENT_TYPE_PREFIX)) {
            throw new ValidationException(AvatarExceptionCode.INVALID_IMAGE);
        }
        try (var inputStream = file.getInputStream();
             var imageInputStream = ImageIO.createImageInputStream(inputStream)) {
            var readers = imageInputStream == null ? null : ImageIO.getImageReaders(imageInputStream);
            if (readers == null || !readers.hasNext()) {
                throw new ValidationException(AvatarExceptionCode.INVALID_IMAGE);
            }
            var reader = readers.next();
            try {
                reader.setInput(imageInputStream, true, true);
                checkResolution((long) reader.getWidth(0) * reader.getHeight(0));
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new ValidationException(AvatarExceptionCode.INVALID_IMAGE);
        }
    }

    private void checkResolution(long pixels) {
        if (pixels > MAX_IMAGE_PIXELS) {
            throw new ValidationException(AvatarExceptionCode.IMAGE_RESOLUTION_TOO_LARGE,
                    errorParamMapper.mapToParamDto(MAX_IMAGE_PIXELS));
        }
    }

    private List<AvatarItem> buildAvatarItems(Avatar avatar, Long userId, MultipartFile file,
                                              BufferedImage originalImage) {
        return ImageUtils.resizeImages(originalImage, AvatarSize.values()).entrySet().stream()
                .map(entry -> {
                    var size = entry.getKey();
                    var image = entry.getValue();
                    return buildAvatarItem(size, image, avatar, userId, file);
                })
                .toList();
    }

    private AvatarItem buildAvatarItem(AvatarSize avatarSize, BufferedImage image, Avatar avatar, Long userId,
                                       MultipartFile file) {
        var contentType = AvatarSize.ORIGINAL.equals(avatarSize) ? file.getContentType() : AVATAR_DEFAULT_CONTENT_TYPE;
        var type = MediaType.valueOf(contentType).getSubtype();
        var name = TYPE_TEMPLATE.formatted(avatarSize.getSizeName().toLowerCase(), type);
        var fileName = buildFileNamePrefix(avatarSize) + file.getOriginalFilename();
        var path = AVATAR_PATH_TEMPLATE.formatted(userId, getRandomFolderName(), name);
        var bytes = convertImageToBytes(image, type);
        var stream = new ByteArrayInputStream(bytes);
        var objectName = fileStorageService.upload(stream, bytes.length, contentType, DocumentType.IMAGE, path);
        TransactionUtils.runAfterRollback(() -> fileStorageService.delete(objectName));
        var document = buildDocument(name, fileName, objectName, contentType, avatarSize, userId, image);
        return avatarItemMapper.build(avatar, avatarSize, document);
    }

    private byte[] convertImageToBytes(BufferedImage image, String type) {
        try {
            return ImageUtils.toByteArray(image, type);
        } catch (IOException e) {
            throw new FileStorageException(AvatarExceptionCode.IMAGE_UPLOADING_ERROR, e);
        }
    }

    private String buildFileNamePrefix(AvatarSize size) {
        if (AvatarSize.ORIGINAL.equals(size)) {
            return StringUtils.EMPTY;
        }
        return size.getSizeCode() + "_";
    }

    private String getRandomFolderName() {
        return Long.toString(new Date().getTime());
    }

    private Document buildDocument(String name, String fileName, String objectName, String contentType,
                                   AvatarSize avatarSize, Long userId, BufferedImage image) {
        var description = AVATAR_DESCRIPTION_TEMPLATE.formatted(avatarSize.getSizeName(), userId);
        long size = image.getData().getDataBuffer().getSize();
        return Document.builder()
                .name(name)
                .fileName(fileName)
                .s3ObjectName(objectName)
                .description(description)
                .size(size)
                .width(image.getWidth())
                .height(image.getHeight())
                .contentType(contentType)
                .documentType(DocumentType.IMAGE)
                .accessType(DocumentAccessType.PUBLIC_READ)
                .build();
    }

    @Override
    @Transactional
    public void delete(Long userId) {
        findByUserId(userId)
                .ifPresent(this::delete);
    }

    private void delete(Avatar avatar) {
        var objectNames = avatar.getItems().stream()
                .map(item -> item.getDocument().getS3ObjectName())
                .toList();
        avatarRepository.delete(avatar);
        TransactionUtils.runAfterCommit(() -> objectNames.forEach(fileStorageService::delete));
    }
}
