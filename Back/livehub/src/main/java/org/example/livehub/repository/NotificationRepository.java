package org.example.livehub.repository;

import org.example.livehub.entity.Notification;
import org.example.livehub.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findAllByUsers(Users users);
}
