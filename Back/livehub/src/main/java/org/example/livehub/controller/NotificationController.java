package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.response.NotificationDto;
import org.example.livehub.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notification")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/list")
    public ResponseEntity<List<NotificationDto>> selectList(Authentication authentication) {
        List<NotificationDto> notifications = notificationService.selectNotificationList(authentication.getName());
        return ResponseEntity.ok(notifications);
    }

    @PostMapping("/readall")
    public ResponseEntity<Void> readAll(Authentication authentication) {
        notificationService.readAll(authentication.getName());
        return ResponseEntity.ok().build();
    }
}
