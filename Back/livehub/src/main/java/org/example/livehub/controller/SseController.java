package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.config.SseEmitterManager;
import org.example.livehub.service.SseService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/sse")
@RequiredArgsConstructor
@Slf4j
public class SseController {
    private final SseService sseService;
    private final SseEmitterManager sseEmitterManager;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String userId) {
        return sseService.subscribe(userId);
    }

    /**
     * 현재 연결된 SSE 개수 조회 (디버깅/모니터링용)
     */
    @GetMapping("/connections/count")
    public int getConnectionCount() {
        return sseEmitterManager.size();
    }
}
