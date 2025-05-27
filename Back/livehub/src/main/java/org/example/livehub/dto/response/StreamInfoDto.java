package org.example.livehub.dto.response;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreamInfoDto {
    private long id;
    private String title;
    private String streamerName;
    private String category;
    private int viewers;
}
