package org.example.livehub.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreamInfoViewDto {
    private long id;
    private String title;
    private String streamerName;
    private String category;
    private int viewers;
    private String description;
    private LocalDateTime startedAt;
    private String tags;
    private String streamUrl;
    private String isLive;
    private int followers;
    private int totalViews;
}
