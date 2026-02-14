package ru.post.PostUserApp.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.post.PostUserApp.dto.UserStatusDto;
import ru.post.PostUserApp.repository.PostUserRepository;

import java.util.UUID;

@Slf4j
@Service
public class PostUserService {

    @Autowired
    private PostUserRepository userRepository;

    public UserStatusDto getUserStatus(UUID userId) {
        return userRepository.findByUuid(userId)
                .map(user -> UserStatusDto.builder()
                        .userId(user.getUuid())
                        .active(user.isActive())
                        .exists(true)
                        .build())
                .orElseGet(() -> UserStatusDto.builder()
                        .userId(null)
                        .active(false)
                        .exists(false)
                        .build());
    }
}
