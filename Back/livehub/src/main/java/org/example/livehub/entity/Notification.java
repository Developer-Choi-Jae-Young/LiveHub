package org.example.livehub.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.livehub.entity.enums.NotificationType;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "notification", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_is_read", columnList = "isRead"),
    @Index(name = "idx_user_is_read", columnList = "user_id, isRead")
})
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Enumerated(value = EnumType.STRING)
    private NotificationType notificationType;
    private String contents;
    @ColumnDefault("'N'")
    private String isRead;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users users;

    public void setUsers(Users users) {
        this.users = users;
    }

    public void setIsRead(String isRead) {
        this.isRead = isRead;
    }
}
