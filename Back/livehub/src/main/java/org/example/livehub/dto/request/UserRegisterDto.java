package org.example.livehub.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterDto {
    private String userId;
    private String name;
    private String email;
    private String password;
}
