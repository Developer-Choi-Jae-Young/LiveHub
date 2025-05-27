package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.response.NotificationDto;
import org.example.livehub.entity.Notification;
import org.example.livehub.entity.Users;
import org.example.livehub.entity.enums.NotificationType;
import org.example.livehub.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserDetailsServiceImpl userDetailsService;
    private final FavoriteService favoriteService;
    private final SseService sseService;

    @Transactional
    public void saveNotification(String userId ,String message) {
       Notification notificationEntity = Notification.builder().isRead("N").contents(message).notificationType(NotificationType.LIVE).build();
       Users userEntity = userDetailsService.findByUserId(userId);

        for(Users entity : favoriteService.selectByStreamInfo(userEntity.getStreamInfo())) {
            Notification result = notificationRepository.save(notificationEntity);
            entity.setNotification(result);
            if(result != null) {
                sseService.notifyMessage(entity.getUserId() ,NotificationDto.builder().message(result.getContents()).id(result.getId()).read(Objects.equals(result.getIsRead(), "Y")).type(String.valueOf(result.getNotificationType())).build());
            }
        }
    }

    public List<NotificationDto> selectNotificationList(String userId) {
        return notificationRepository.findAllByUsers(userDetailsService.findByUserId(userId)).stream().map(entity -> NotificationDto.builder().message(entity.getContents()).id(entity.getId()).read(Objects.equals(entity.getIsRead(), "Y")).type(String.valueOf(entity.getNotificationType())).build()).toList();
    }

    @Transactional
    public boolean readAll(String userId) {
        boolean returnValue = false;
        Users userEntity = userDetailsService.findByUserId(userId);
        for( Notification notification : notificationRepository.findAllByUsers(userEntity) ) {
            notification.setIsRead("Y");
        }

        returnValue = true;
        return returnValue;
    }
}
