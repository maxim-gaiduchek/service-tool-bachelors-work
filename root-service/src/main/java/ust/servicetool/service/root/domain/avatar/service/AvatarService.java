package ust.servicetool.service.root.domain.avatar.service;

import ust.servicetool.service.root.domain.avatar.Avatar;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface AvatarService {

    Optional<Avatar> findByUserId(Long userId);

    Map<AvatarSize, String> findAllItemsWithLinksMap(Long userId);

    Map<Long, Map<AvatarSize, String>> findAllItemsWithLinksMapsByUserIds(Collection<Long> userIds);

    Map<String, String> findAllItemsWithLinksStringMap(Long userId);

    Avatar create(Long userId, MultipartFile file);

    void delete(Long userId);
}
