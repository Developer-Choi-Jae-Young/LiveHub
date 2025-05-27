package org.example.livehub.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private long id;
    private String userId;
    private String name;
    private String role;
    private String streamKey;
    private String streamRoomTitle;
    private long category;
    private String description;
}
