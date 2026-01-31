package org.example.livehub.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "stream_info", indexes = {
    @Index(name = "idx_is_live", columnList = "isLive"),
    @Index(name = "idx_view_count", columnList = "viewCount")
})
public class StreamInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private int viewCount;
    private String isLive;
    private LocalDateTime startedAt;
    @OneToMany(mappedBy = "streamInfo")
    private List<Favorite> favoriteList;
    @OneToOne
    @JoinColumn(name = "user_id")
    private Users users;

    public void setIsLive(String isLive) {
        this.isLive = isLive;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public void setUsers(Users users) {
        this.users = users;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
}
