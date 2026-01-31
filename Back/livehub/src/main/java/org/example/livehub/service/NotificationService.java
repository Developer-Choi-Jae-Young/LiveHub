package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.constants.AppConstants;
import org.example.livehub.dto.response.NotificationDto;
import org.example.livehub.entity.Notification;
import org.example.livehub.entity.Users;
import org.example.livehub.entity.enums.NotificationType;
import org.example.livehub.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserDetailsServiceImpl userDetailsService;
    private final FavoriteService favoriteService;
    private final SseService sseService;

    @Transactional
    public void saveNotification(String userId, String message) {
        Users userEntity = userDetailsService.findByUserId(userId);
        
        // 팔로워 목록 조회 (한 번에 조회)
        List<Users> followers = favoriteService.selectByStreamInfo(userEntity.getStreamInfo());
        
        if (followers.isEmpty()) {
            log.debug("No followers to notify for stream: {}", userId);
            return;
        }
        
        // 각 팔로워에게 알림 생성 및 전송
        for (Users follower : followers) {
            Notification notification = Notification.builder()
                .isRead(AppConstants.YesNo.NO)
                .contents(message)
                .notificationType(NotificationType.LIVE)
                .users(follower)
                .build();
            
            Notification savedNotification = notificationRepository.save(notification);
            
            // SSE로 실시간 알림 전송
            try {
                NotificationDto notificationDto = NotificationDto.builder()
                    .message(savedNotification.getContents())
                    .id(savedNotification.getId())
                    .read(AppConstants.YesNo.isYes(savedNotification.getIsRead()))
                    .type(savedNotification.getNotificationType().name())
                    .build();
                
                sseService.notifyMessage(follower.getUserId(), notificationDto);
            } catch (Exception e) {
                log.error("Failed to send SSE notification to user: {}", follower.getUserId(), e);
                // SSE 전송 실패해도 알림은 DB에 저장되므로 계속 진행
            }
        }
        
        log.info("Sent {} notifications for stream: {}", followers.size(), userId);
    }

    public List<NotificationDto> selectNotificationList(String userId) {
        Users userEntity = userDetailsService.findByUserId(userId);
        
        return notificationRepository.findAllByUsers(userEntity).stream()
            .map(entity -> NotificationDto.builder()
                .message(entity.getContents())
                .id(entity.getId())
                .read(AppConstants.YesNo.isYes(entity.getIsRead()))
                .type(entity.getNotificationType().name())
                .build())
            .toList();
    }

    @Transactional
    public void readAll(String userId) {
        Users userEntity = userDetailsService.findByUserId(userId);
        List<Notification> notifications = notificationRepository.findAllByUsers(userEntity);
        
        // Batch update로 변경 권장
        notifications.forEach(notification -> notification.setIsRead(AppConstants.YesNo.YES));
        
        log.info("Marked {} notifications as read for user: {}", notifications.size(), userId);
    }
}
