package org.example.livehub.repository;

import org.example.livehub.entity.Notification;
import org.example.livehub.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    /**
     * N+1 문제가 발생하지 않도록 간단 조회 (연관관계 없음)
     */
    List<Notification> findAllByUsers(Users users);
    
    /**
     * 특정 사용자의 모든 알림을 읽음 처리 (Batch Update)
     * N+1 문제 해결을 위한 벌크 업데이트
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = :isRead WHERE n.users = :users")
    int updateAllIsReadByUsers(@Param("users") Users users, @Param("isRead") String isRead);
}
