package ust.servicetool.service.root.domain.avatar.service.impl;

import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.service.root.domain.avatar.Avatar;
import ust.servicetool.service.root.domain.avatar.AvatarItem;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.service.root.domain.avatar.exception.code.AvatarExceptionCode;
import ust.servicetool.service.root.domain.avatar.mapper.AvatarItemMapper;
import ust.servicetool.service.root.domain.avatar.mapper.AvatarMapper;
import ust.servicetool.service.root.domain.avatar.repository.AvatarRepository;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.utils.ImageUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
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
    private static final String AVATAR_DESCRIPTION_TEMPLATE = "%s image for avatar of user id=%d";

    private final AvatarRepository avatarRepository;
    private final AvatarMapper avatarMapper;
    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final AvatarItemMapper avatarItemMapper;

    @Override
    public Optional<Avatar> findByUserId(Long userId) {
        return avatarRepository.findByUserId(userId);
    }

    @Override
    public Map<AvatarSize, String> findAllItemsWithLinksMap(Long userId) {
        return findByUserId(userId)
                .map(avatar -> avatar.getItems().stream()
                        .collect(Collectors.toMap(AvatarItem::getAvatarSize, item -> {
                            var objectName = item.getDocument().getS3ObjectName();
                            return fileStorageService.getLink(objectName);
                        })))
                .orElseGet(Map::of);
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
        findByUserId(user.getId())
                .ifPresent(this::delete);
        var avatar = avatarMapper.build(user);
        var items = buildAvatarItems(avatar, userId, file);
        avatar.getItems().addAll(items);
        return avatarRepository.save(avatar);
    }

    private List<AvatarItem> buildAvatarItems(Avatar avatar, Long userId, MultipartFile file) {
        try {
            return ImageUtils.resizeImages(file.getInputStream(), AvatarSize.values()).entrySet().stream()
                    .map(entry -> {
                        var size = entry.getKey();
                        var image = entry.getValue();
                        return buildAvatarItem(size, image, avatar, userId, file);
                    })
                    .toList();
        } catch (Exception e) {
            throw new AbstractException(AvatarExceptionCode.IMAGE_UPLOADING_ERROR); // TODO some another exception
        }
    }

    private AvatarItem buildAvatarItem(AvatarSize avatarSize, BufferedImage image, Avatar avatar, Long userId,
                                       MultipartFile file) {
        try {
            var contentType = AvatarSize.ORIGINAL.equals(avatarSize) ? file.getContentType() : AVATAR_DEFAULT_CONTENT_TYPE;
            var type = MediaType.valueOf(contentType).getSubtype();
            var name = TYPE_TEMPLATE.formatted(avatarSize.getSizeName().toLowerCase(), type);
            var fileName = buildFileNamePrefix(avatarSize) + file.getOriginalFilename();
            var path = AVATAR_PATH_TEMPLATE.formatted(userId, getRandomFolderName(), name);
            var stream = ImageUtils.toInputStream(image, type);
            var objectName = fileStorageService.upload(stream, contentType, DocumentType.IMAGE, path);
            var document = buildDocument(name, fileName, objectName, avatarSize, userId, image);
            return avatarItemMapper.build(avatar, avatarSize, document);
        } catch (Exception e) {
            throw new AbstractException(AvatarExceptionCode.IMAGE_UPLOADING_ERROR); // TODO some another exception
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

    private Document buildDocument(String name, String fileName, String objectName, AvatarSize avatarSize, Long userId,
                                   BufferedImage image) {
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
        avatar.getItems().forEach(item -> {
            var path = item.getDocument().getS3ObjectName();
            fileStorageService.delete(path);
        });
        avatarRepository.delete(avatar);
    }
}
