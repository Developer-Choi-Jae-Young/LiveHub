package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import org.example.livehub.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/favorite")
public class FavoriteController {
    private final FavoriteService favoriteService;

    @PostMapping("/follow/{streamId}")
    public ResponseEntity<Boolean> setFollow(@PathVariable int streamId, Authentication authentication) {
        boolean result = favoriteService.toggleFollow(streamId, authentication.getName());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/isfollow/{streamId}")
    public ResponseEntity<Boolean> isFollow(@PathVariable int streamId, Authentication authentication) {
        boolean isFollowing = favoriteService.isFollowing(streamId, authentication.getName());
        return ResponseEntity.ok(isFollowing);
    }
}
