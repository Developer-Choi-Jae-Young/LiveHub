package org.example.livehub.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "info_board", indexes = {
    @Index(name = "idx_is_del", columnList = "isDel"),
    @Index(name = "idx_is_important", columnList = "isImportant"),
    @Index(name = "idx_create_date", columnList = "createDate")
})
public class InfoBoard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String isImportant;
    private String title;
    private String contents;
    @ColumnDefault("'N'")
    private String isDel;
    @CreationTimestamp
    private Date createDate;
    private int viewCount;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private Users users;

    public void setIsDel(String isDel) {
        this.isDel = isDel;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    public void setIsImportant(String isImportant) {
        this.isImportant = isImportant;
    }
}
