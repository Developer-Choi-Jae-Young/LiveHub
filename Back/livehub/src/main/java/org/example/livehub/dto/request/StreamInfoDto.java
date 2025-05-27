package org.example.livehub.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StreamInfoDto {
    private String userId;
    private String streamRoomTitle;
    private long category;
    private String description;
}
