package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.request.UserRegisterDto;
import org.example.livehub.dto.response.CheckIdDto;
import org.example.livehub.dto.response.UserDto;
import org.example.livehub.entity.Users;
import org.example.livehub.service.UserDetailsServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UsersController {
    private final UserDetailsServiceImpl userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@RequestBody UserRegisterDto userRegisterDto) {
        userRegisterDto.setPassword(passwordEncoder.encode(userRegisterDto.getPassword()));
        HttpStatus httpStatus = userDetailsService.save(userRegisterDto);

        String returnMessage = switch (httpStatus) {
            case OK -> "회원가입에 성공하였습니다.";
            case BAD_REQUEST -> "회원가입에 실패하였습니다.";
            default -> "시스템 점검이 필요합니다.";
        };

        return ResponseEntity.status(httpStatus).body(returnMessage);
    }

    @GetMapping("/get-current-member")
    public ResponseEntity<UserDto> getCurrentMember(Authentication authentication) {
        String userId = authentication.getName();
        Users userEntity = userDetailsService.findByUserId(userId);

        UserDto userDto = UserDto.builder()
                .id(userEntity.getId())
                .userId(userEntity.getUserId())
                .name(userEntity.getName())
                .role(userEntity.getRole())
                .streamKey(userEntity.getStreamKey())
                .streamRoomTitle(userEntity.getStreamRoomTitle())
                .category(userEntity.getCategory() != null ? userEntity.getCategory().getId() : 0)
                .description(userEntity.getDescription())
                .build();

        return ResponseEntity.ok(userDto);
    }

    @GetMapping("/check-id")
    public ResponseEntity<CheckIdDto> checkId(@RequestParam String userId) {
        CheckIdDto checkIdDto = userDetailsService.checkId(userId);
        return ResponseEntity.ok(checkIdDto);
    }
}
