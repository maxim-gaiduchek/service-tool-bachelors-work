package ust.servicetool.service.root.controller.avatar;

import ust.servicetool.service.root.controller.avatar.api.AvatarApi;
import ust.servicetool.service.root.domain.avatar.dto.AvatarDto;
import ust.servicetool.service.root.domain.avatar.mapper.AvatarMapper;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class AvatarController implements AvatarApi {

    private final AvatarService avatarService;
    private final AvatarMapper avatarMapper;

    @Override
    public AvatarDto create(Long userId, MultipartFile file) {
        var avatar = avatarService.create(userId, file);
        return avatarMapper.toDto(avatar);
    }

    @Override
    public void delete(Long userId) {
        avatarService.delete(userId);
    }
}
