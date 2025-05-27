package org.example.livehub.dto.response;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private long id;
    private String type;
    private String message;
    private boolean read;
}
