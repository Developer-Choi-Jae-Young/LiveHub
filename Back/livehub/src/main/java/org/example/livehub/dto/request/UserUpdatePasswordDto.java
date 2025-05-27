package org.example.livehub.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdatePasswordDto {
    private String userId;
    private String currentPassword;
    private String newPassword;
}
