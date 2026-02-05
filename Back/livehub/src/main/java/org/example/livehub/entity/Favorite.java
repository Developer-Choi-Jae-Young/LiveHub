package org.example.livehub.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "favorite", 
    indexes = {
        @Index(name = "idx_stream_id", columnList = "stream_id"),
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_is_del", columnList = "isDel"),
        @Index(name = "idx_stream_user", columnList = "stream_id, user_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_stream_user", columnNames = {"stream_id", "user_id"})
    }
)
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ColumnDefault("'N'")
    private String isDel;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users users;
    @ManyToOne
    @JoinColumn(name = "stream_id")
    private StreamInfo streamInfo;

    public void setIsDel(String isDel) {
        this.isDel = isDel;
    }
}
