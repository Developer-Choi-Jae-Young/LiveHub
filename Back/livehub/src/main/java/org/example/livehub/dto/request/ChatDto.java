package org.example.livehub.dto.request;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatDto {
    private String userName;
    private String message;
}
