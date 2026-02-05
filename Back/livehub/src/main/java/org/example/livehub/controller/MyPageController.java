package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.request.LoginDto;
import org.example.livehub.dto.request.StreamInfoDto;
import org.example.livehub.dto.request.UserUpdatePasswordDto;
import org.example.livehub.service.UserDetailsServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mypage")
public class MyPageController {
    private final UserDetailsServiceImpl userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/modify/streaminfo")
    public ResponseEntity<String> updateStreamInfo(@RequestBody StreamInfoDto streamInfoDto) {
        userDetailsService.updateStreamInfo(streamInfoDto);
        return ResponseEntity.ok("수정하였습니다.");
    }

    @PostMapping("/modify/profile")
    public ResponseEntity<String> updateProfile(Authentication authentication, @RequestPart(value = "file", required = false) MultipartFile file) {
        if (userDetailsService.updateProfile(authentication.getName(), file)) {
            return ResponseEntity.ok("변경에 완료하였습니다.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("변경에 실패하였습니다.");
        }
    }

    @PostMapping("/modify/password")
    public ResponseEntity<Boolean> updatePassword(@RequestBody UserUpdatePasswordDto userUpdatePasswordDto) {
        if (userDetailsService.updatePassword(passwordEncoder, userUpdatePasswordDto)) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(false);
        }
    }

    @PostMapping("/delete")
    public ResponseEntity<Boolean> deleteUser(@RequestBody LoginDto loginDto) {
        if (userDetailsService.deleteUser(passwordEncoder, loginDto)) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(false);
        }
    }
}
