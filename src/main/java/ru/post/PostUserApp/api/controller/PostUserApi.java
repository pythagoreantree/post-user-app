package ru.post.PostUserApp.api.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ru.post.PostUserApp.dto.UserStatusDto;
import ru.post.PostUserApp.service.PostUserService;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class PostUserApi {

    @Autowired
    private PostUserService userService;

    @GetMapping("/{userId}/status")
    public UserStatusDto getUserStatus(@PathVariable UUID userId) {
        log.info("GET /api/v1/users/{}/status", userId);

        return userService.getUserStatus(userId);
    }
}
