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
        return new ResponseEntity<>("수정하였습니다.", HttpStatus.OK);
    }

    @PostMapping("/modify/profile")
    public ResponseEntity<String> updateProfile(Authentication authentication, @RequestPart( value = "file", required = false) MultipartFile file) {
        String returnMessage = null;
        HttpStatus returnHttpStatus = null;

        if(userDetailsService.updateProfile(authentication.getName(), file)) {
            returnMessage = "변경에 완료하였습니다.";
            returnHttpStatus = HttpStatus.OK;
        } else {
            returnMessage = "변경에 실패하였습니다.";
            returnHttpStatus = HttpStatus.BAD_REQUEST;
        }

        return new ResponseEntity<>(returnMessage, returnHttpStatus);
    }

    @PostMapping("/modify/password")
    public ResponseEntity<Boolean> updatePassword(@RequestBody UserUpdatePasswordDto userUpdatePasswordDto) {
        if(userDetailsService.updatePassword(passwordEncoder, userUpdatePasswordDto)) {
            return new ResponseEntity<>(true, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/delete")
    public ResponseEntity<Boolean> deleteUser(@RequestBody LoginDto loginDto) {
        if(userDetailsService.deleteUser(passwordEncoder, loginDto)) {
            return new ResponseEntity<>(true, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
        }
    }
}
