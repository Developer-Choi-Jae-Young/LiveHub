package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import org.example.livehub.controller.SseController;
import org.example.livehub.dto.response.NotificationDto;
import org.example.livehub.entity.Users;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class SseService {
    private final UserDetailsServiceImpl userDetailsService;
    public SseEmitter subscribe(String userId) {
        SseEmitter sseEmitter = new SseEmitter(Long.MAX_VALUE);
        Users userEntity = userDetailsService.findByUserId(userId);

        try {
            sseEmitter.send(SseEmitter.event().name("connect"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 3. 저장
        SseController.sseEmitters.put((long)userEntity.getId(), sseEmitter);

        // 4. 연결 종료 처리
        sseEmitter.onCompletion(() -> SseController.sseEmitters.remove(userId));	// sseEmitter 연결이 완료될 경우
        sseEmitter.onTimeout(() -> SseController.sseEmitters.remove(userId));		// sseEmitter 연결에 타임아웃이 발생할 경우
        sseEmitter.onError((e) -> SseController.sseEmitters.remove(userId));		// sseEmitter 연결에 오류가 발생할 경우

        return sseEmitter;
    }

    public void notifyMessage(String receiver, NotificationDto notificationDto) {
        Users userEntity = userDetailsService.findByUserId(receiver);
        long id = userEntity.getId();

        if (SseController.sseEmitters.containsKey(id)) {
            SseEmitter sseEmitterReceiver = SseController.sseEmitters.get(id);
            try {
                sseEmitterReceiver.send(SseEmitter.event().name("addMessage").data(notificationDto));
            } catch (Exception e) {
                SseController.sseEmitters.remove(id);
            }
        }
    }
}
