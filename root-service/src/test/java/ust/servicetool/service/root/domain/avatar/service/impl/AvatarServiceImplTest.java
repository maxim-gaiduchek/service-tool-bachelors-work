package ust.servicetool.service.root.domain.avatar.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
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
import ust.servicetool.service.root.domain.avatar.mapper.AvatarItemMapper;
import ust.servicetool.service.root.domain.avatar.mapper.AvatarMapper;
import ust.servicetool.service.root.domain.avatar.repository.AvatarRepository;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.service.UserService;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvatarServiceImplTest {

    @Mock
    private AvatarRepository avatarRepository;
    @Mock
    private AvatarMapper avatarMapper;
    @Mock
    private UserService userService;
    @Mock
    private FileStorageService fileStorageService;
    @Mock
    private AvatarItemMapper avatarItemMapper;
    @Mock
    private ErrorParamMapper errorParamMapper;

    @InjectMocks
    private AvatarServiceImpl avatarService;

    private User user;
    private Long userId;

    @BeforeEach
    void setUp() {
        userId = 1L;
        user = mock(User.class);
    }

    @Test
    void findByUserId_shouldReturnAvatar_whenAvatarExists() {
        var avatar = Avatar.builder().build();

        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.of(avatar));

        var result = avatarService.findByUserId(userId);

        assertThat(result).isPresent().contains(avatar);
    }

    @Test
    void findAllItemsWithLinksMap_shouldReturnEmptyMap_whenAvatarDoesNotExist() {
        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.empty());

        var result = avatarService.findAllItemsWithLinksMap(userId);

        assertThat(result).isEmpty();
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void findAllItemsWithLinksMap_shouldReturnLinksMappedByAvatarSize_whenAvatarExists() {
        var originalDocument = Document.builder()
                .s3ObjectName("users/1/avatars/folder/original.png")
                .build();
        var smallDocument = Document.builder()
                .s3ObjectName("users/1/avatars/folder/small.png")
                .build();

        var avatar = Avatar.builder()
                .items(new ArrayList<>())
                .build();

        avatar.getItems().add(AvatarItem.builder()
                .avatarSize(AvatarSize.ORIGINAL)
                .document(originalDocument)
                .avatar(avatar)
                .build());
        avatar.getItems().add(AvatarItem.builder()
                .avatarSize(AvatarSize.SMALL)
                .document(smallDocument)
                .avatar(avatar)
                .build());

        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.of(avatar));
        when(fileStorageService.getLink("users/1/avatars/folder/original.png")).thenReturn("link-original");
        when(fileStorageService.getLink("users/1/avatars/folder/small.png")).thenReturn("link-small");

        var result = avatarService.findAllItemsWithLinksMap(userId);

        assertThat(result)
                .hasSize(2)
                .containsEntry(AvatarSize.ORIGINAL, "link-original")
                .containsEntry(AvatarSize.SMALL, "link-small");
    }

    @Test
    void findAllItemsWithLinksStringMap_shouldReturnLinksMappedByStringKey() {
        var originalDocument = Document.builder()
                .s3ObjectName("users/1/avatars/folder/original.png")
                .build();

        var avatar = Avatar.builder()
                .items(new ArrayList<>())
                .build();

        avatar.getItems().add(AvatarItem.builder()
                .avatarSize(AvatarSize.ORIGINAL)
                .document(originalDocument)
                .avatar(avatar)
                .build());

        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.of(avatar));
        when(fileStorageService.getLink("users/1/avatars/folder/original.png")).thenReturn("link-original");

        var result = avatarService.findAllItemsWithLinksStringMap(userId);

        assertThat(result)
                .hasSize(1)
                .containsEntry(AvatarSize.ORIGINAL.toString(), "link-original");
    }

    @Test
    void create_shouldCreateAvatarWithAllSizes_whenFileIsValid() throws Exception {
        var file = createImageFile("avatar.png", "image/png", 800, 800);
        var avatar = Avatar.builder()
                .user(user)
                .items(new ArrayList<>())
                .build();

        when(user.getId()).thenReturn(userId);
        when(userService.getByIdOrThrow(userId)).thenReturn(user);
        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(avatarMapper.build(user)).thenReturn(avatar);

        when(fileStorageService.upload(any(), anyLong(), anyString(), eq(DocumentType.IMAGE), anyString()))
                .thenAnswer(invocation -> invocation.getArgument(4));

        when(avatarItemMapper.build(any(Avatar.class), any(AvatarSize.class), any(Document.class)))
                .thenAnswer(invocation -> AvatarItem.builder()
                        .avatar(invocation.getArgument(0))
                        .avatarSize(invocation.getArgument(1))
                        .document(invocation.getArgument(2))
                        .build());

        when(avatarRepository.save(any(Avatar.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = avatarService.create(userId, file);

        assertThat(result).isNotNull();
        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getItems()).hasSize(AvatarSize.values().length);

        assertThat(result.getItems())
                .extracting(AvatarItem::getAvatarSize)
                .containsExactlyInAnyOrderElementsOf(EnumSet.allOf(AvatarSize.class));

        assertThat(result.getItems())
                .extracting(AvatarItem::getDocument)
                .allSatisfy(document -> {
                    assertThat(document.getDocumentType()).isEqualTo(DocumentType.IMAGE);
                    assertThat(document.getAccessType()).isEqualTo(DocumentAccessType.PUBLIC_READ);
                    assertThat(document.getS3ObjectName()).contains("users/" + userId + "/avatars/");
                    assertThat(document.getWidth()).isNotNull();
                    assertThat(document.getHeight()).isNotNull();
                    assertThat(document.getSize()).isNotNull();
                });

        var originalItem = result.getItems().stream()
                .filter(item -> AvatarSize.ORIGINAL.equals(item.getAvatarSize()))
                .findFirst()
                .orElseThrow();

        assertThat(originalItem.getDocument().getName()).endsWith(".png");
        assertThat(originalItem.getDocument().getFileName()).isEqualTo("avatar.png");

        var smallItem = result.getItems().stream()
                .filter(item -> AvatarSize.SMALL.equals(item.getAvatarSize()))
                .findFirst()
                .orElseThrow();

        assertThat(smallItem.getDocument().getFileName()).isEqualTo("small_avatar.png");

        verify(fileStorageService, times(AvatarSize.values().length))
                .upload(any(), anyLong(), anyString(), eq(DocumentType.IMAGE), anyString());
        verify(avatarRepository).save(avatar);
    }

    @Test
    void create_shouldDeleteExistingAvatarBeforeCreatingNewOne() throws Exception {
        var file = createImageFile("avatar.png", "image/png", 800, 800);

        var existingAvatar = Avatar.builder()
                .items(new ArrayList<>())
                .build();
        existingAvatar.getItems().add(AvatarItem.builder()
                .avatarSize(AvatarSize.ORIGINAL)
                .document(Document.builder().s3ObjectName("old/original.png").build())
                .avatar(existingAvatar)
                .build());

        var newAvatar = Avatar.builder()
                .user(user)
                .items(new ArrayList<>())
                .build();

        when(user.getId()).thenReturn(userId);
        when(userService.getByIdOrThrow(userId)).thenReturn(user);
        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.of(existingAvatar));
        when(avatarMapper.build(user)).thenReturn(newAvatar);

        when(fileStorageService.upload(any(), anyLong(), anyString(), eq(DocumentType.IMAGE), anyString()))
                .thenAnswer(invocation -> invocation.getArgument(4));

        when(avatarItemMapper.build(any(Avatar.class), any(AvatarSize.class), any(Document.class)))
                .thenAnswer(invocation -> AvatarItem.builder()
                        .avatar(invocation.getArgument(0))
                        .avatarSize(invocation.getArgument(1))
                        .document(invocation.getArgument(2))
                        .build());

        when(avatarRepository.save(any(Avatar.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        avatarService.create(userId, file);

        verify(fileStorageService).delete("old/original.png");
        verify(avatarRepository).delete(existingAvatar);
        verify(avatarRepository).save(newAvatar);
    }

    @Test
    void create_shouldThrowValidationException_whenContentTypeIsNotImage() throws Exception {
        var file = createImageFile("avatar.txt", "text/plain", 100, 100);

        when(userService.getByIdOrThrow(userId)).thenReturn(user);

        assertThatThrownBy(() -> avatarService.create(userId, file))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AvatarExceptionCode.INVALID_IMAGE);

        verifyNoInteractions(avatarRepository, fileStorageService);
    }

    @Test
    void create_shouldThrowValidationExceptionAndKeepExistingAvatar_whenFileIsNotImage() {
        var file = new MockMultipartFile(
                "file",
                "avatar.png",
                "image/png",
                "not-an-image".getBytes()
        );

        when(userService.getByIdOrThrow(userId)).thenReturn(user);

        assertThatThrownBy(() -> avatarService.create(userId, file))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AvatarExceptionCode.INVALID_IMAGE);

        verifyNoInteractions(avatarRepository, fileStorageService);
    }

    @Test
    void create_shouldPropagateFileStorageException_whenUploadFails() throws Exception {
        var file = createImageFile("avatar.png", "image/png", 100, 100);
        var avatar = Avatar.builder()
                .user(user)
                .items(new ArrayList<>())
                .build();
        var uploadException = new FileStorageException(AvatarExceptionCode.IMAGE_UPLOADING_ERROR,
                new IllegalStateException("S3 is unavailable"));

        when(user.getId()).thenReturn(userId);
        when(userService.getByIdOrThrow(userId)).thenReturn(user);
        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(avatarMapper.build(user)).thenReturn(avatar);
        when(fileStorageService.upload(any(), anyLong(), anyString(), eq(DocumentType.IMAGE), anyString()))
                .thenThrow(uploadException);

        assertThatThrownBy(() -> avatarService.create(userId, file))
                .isSameAs(uploadException);

        verify(avatarRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowValidationException_whenImageResolutionIsTooLarge() throws Exception {
        var image = new BufferedImage(8_000, 5_001, BufferedImage.TYPE_BYTE_BINARY);
        var output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        var file = new MockMultipartFile("file", "huge.png", "image/png", output.toByteArray());

        when(userService.getByIdOrThrow(userId)).thenReturn(user);

        assertThatThrownBy(() -> avatarService.create(userId, file))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AvatarExceptionCode.IMAGE_RESOLUTION_TOO_LARGE);

        verifyNoInteractions(avatarRepository, fileStorageService);
    }

    @Test
    void delete_shouldDeleteFilesOnlyAfterCommit_whenTransactionIsActive() {
        var avatar = Avatar.builder()
                .items(new ArrayList<>())
                .build();
        avatar.getItems().add(AvatarItem.builder()
                .avatarSize(AvatarSize.ORIGINAL)
                .document(Document.builder().s3ObjectName("path/original.png").build())
                .avatar(avatar)
                .build());
        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.of(avatar));

        TransactionSynchronizationManager.initSynchronization();
        try {
            avatarService.delete(userId);

            verify(avatarRepository).delete(avatar);
            verify(fileStorageService, never()).delete(anyString());

            TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
            verify(fileStorageService).delete("path/original.png");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void delete_shouldDeleteAvatarAndAllFiles_whenAvatarExists() {
        var avatar = Avatar.builder()
                .items(new ArrayList<>())
                .build();

        avatar.getItems().add(AvatarItem.builder()
                .avatarSize(AvatarSize.ORIGINAL)
                .document(Document.builder().s3ObjectName("path/original.png").build())
                .avatar(avatar)
                .build());
        avatar.getItems().add(AvatarItem.builder()
                .avatarSize(AvatarSize.SMALL)
                .document(Document.builder().s3ObjectName("path/small.png").build())
                .avatar(avatar)
                .build());

        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.of(avatar));

        avatarService.delete(userId);

        verify(fileStorageService).delete("path/original.png");
        verify(fileStorageService).delete("path/small.png");
        verify(avatarRepository).delete(avatar);
    }

    @Test
    void delete_shouldDoNothing_whenAvatarDoesNotExist() {
        when(avatarRepository.findByUserId(userId)).thenReturn(Optional.empty());

        avatarService.delete(userId);

        verify(avatarRepository, never()).delete(any());
        verify(fileStorageService, never()).delete(anyString());
    }

    private MockMultipartFile createImageFile(String fileName, String contentType, int width, int height) throws Exception {
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        var outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", outputStream);
        return new MockMultipartFile(
                "file",
                fileName,
                contentType,
                outputStream.toByteArray()
        );
    }
}
