package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.config.SseEmitterManager;
import org.example.livehub.dto.response.NotificationDto;
import org.example.livehub.entity.Users;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class SseService {
    private final UserDetailsServiceImpl userDetailsService;
    private final SseEmitterManager sseEmitterManager;

    public SseEmitter subscribe(String userId) {
        SseEmitter sseEmitter = new SseEmitter(Long.MAX_VALUE);
        Users userEntity = userDetailsService.findByUserId(userId);

        try {
            sseEmitter.send(SseEmitter.event().name("connect"));
        } catch (IOException e) {
            log.error("Failed to send SSE connect event for user: {}", userId, e);
        }

        Long userIdLong = Long.valueOf(userEntity.getId());
        sseEmitterManager.register(userIdLong, sseEmitter);

        // 연결 종료 처리
        sseEmitter.onCompletion(() -> sseEmitterManager.remove(userIdLong));
        sseEmitter.onTimeout(() -> sseEmitterManager.remove(userIdLong));
        sseEmitter.onError((e) -> sseEmitterManager.remove(userIdLong));

        return sseEmitter;
    }

    public void notifyMessage(String receiver, NotificationDto notificationDto) {
        Users userEntity = userDetailsService.findByUserId(receiver);
        long id = userEntity.getId();

        if (sseEmitterManager.contains(id)) {
            SseEmitter sseEmitterReceiver = sseEmitterManager.get(id);
            try {
                sseEmitterReceiver.send(SseEmitter.event().name("addMessage").data(notificationDto));
            } catch (Exception e) {
                log.error("Failed to send SSE notification to user: {}", receiver, e);
                sseEmitterManager.remove(id);
            }
        }
    }
}
