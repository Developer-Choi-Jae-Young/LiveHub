package org.example.livehub.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SSE Emitter를 관리하는 싱글톤 컴포넌트
 * 정적 필드 대신 Spring Bean으로 관리하여 테스트와 유지보수성 향상
 */
@Slf4j
@Component
public class SseEmitterManager {
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    /**
     * 새로운 SSE Emitter 등록
     */
    public void register(Long userId, SseEmitter emitter) {
        emitters.put(userId, emitter);
        log.debug("SSE Emitter registered for user: {}", userId);
    }

    /**
     * SSE Emitter 조회
     */
    public SseEmitter get(Long userId) {
        return emitters.get(userId);
    }

    /**
     * SSE Emitter 제거
     */
    public void remove(Long userId) {
        emitters.remove(userId);
        log.debug("SSE Emitter removed for user: {}", userId);
    }

    /**
     * 특정 사용자의 SSE Emitter 존재 여부 확인
     */
    public boolean contains(Long userId) {
        return emitters.containsKey(userId);
    }

    /**
     * 전체 SSE Emitter 개수
     */
    public int size() {
        return emitters.size();
    }

    /**
     * 모든 SSE Emitter 제거 (테스트나 초기화용)
     */
    public void clear() {
        emitters.clear();
        log.info("All SSE Emitters cleared");
    }
}
