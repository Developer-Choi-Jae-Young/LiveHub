package org.example.livehub.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "users", indexes = {
        @Index(name = "idx_user_id", columnList = "userId"),
        @Index(name = "idx_stream_key", columnList = "streamKey"),
        @Index(name = "idx_is_del", columnList = "isDel"),
        @Index(name = "idx_user_id_is_del", columnList = "userId, isDel"),
        @Index(name = "idx_stream_key_is_del", columnList = "streamKey, isDel")
})
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String userId;
    private String email;
    private String name;
    private String password;
    @ColumnDefault("'N'")
    private String isDel;
    private String streamKey;
    private String streamRoomTitle;
    private String description;
    private String role;
    @OneToMany(mappedBy = "users")
    private List<Notification> notificationList;
    @OneToMany(mappedBy = "users")
    private List<InfoBoard> infoBoardList;
    @OneToOne(mappedBy = "users")
    private StreamInfo streamInfo;
    @OneToMany(mappedBy = "users")
    private List<Favorite> favoriteList;
    @OneToOne
    private Category category;

    public void setStreamRoomTitle(String streamRoomTitle) {
        this.streamRoomTitle = streamRoomTitle;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setIsDel(String isDel) {
        this.isDel = isDel;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setNotification(Notification notification) {
        notification.setUsers(this);
        this.notificationList.add(notification);
    }

    public void setStreamInfo(StreamInfo streamInfo) {
        streamInfo.setUsers(this);
        this.streamInfo = streamInfo;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
