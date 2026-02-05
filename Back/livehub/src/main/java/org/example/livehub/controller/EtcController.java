package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.dto.response.CategoryDto;
import org.example.livehub.global.ImageLogic;
import org.example.livehub.service.CategoryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/etc")
@RequiredArgsConstructor
public class EtcController {
    private final CategoryService categoryService;
    private final ImageLogic imageLogic;

    @Value("${app.base-url}")
    private String baseUrl;

    @GetMapping("/uploads/{imageName}")
    public ResponseEntity<Resource> getProfileImage(@PathVariable String imageName) {
        try {
            String uploadDir = System.getProperty("user.dir") + "/uploads/user";
            File dir = new File(uploadDir);

            if (!dir.exists() || !dir.isDirectory()) {
                log.error("Upload directory does not exist: {}", uploadDir);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            // 지원하는 확장자 목록
            String[] supportedExtensions = {".jpg", ".jpeg", ".png", ".gif", ".webp"};

            File matchedFile = null;
            for (String ext : supportedExtensions) {
                File candidate = new File(dir, imageName + ext);
                if (candidate.exists()) {
                    matchedFile = candidate;
                    break;
                }
            }

            if (matchedFile == null) {
                log.warn("Profile image not found: {}", imageName);
                return ResponseEntity.notFound().build();
            }

            String fileExtension = imageLogic.getFileExtension(matchedFile);
            MediaType mediaType = imageLogic.getMediaType(fileExtension);
            Resource resource = new FileSystemResource(matchedFile);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .body(resource);

        } catch (Exception e) {
            log.error("Error retrieving profile image: {}", imageName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @PostMapping("/image/uploads")
    public ResponseEntity<String> setImage(Authentication authentication, @RequestPart MultipartFile file) {
        try {
            String fileName = imageLogic.saveProfile(file, authentication.getName());
            String imageUrl = baseUrl + "/etc/uploads/" + fileName;
            return ResponseEntity.ok(imageUrl);
        } catch (IllegalArgumentException e) {
            log.error("Invalid file upload request: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (java.io.IOException e) {
            log.error("Error saving profile image", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/category")
    public ResponseEntity<List<CategoryDto>> getCategoryList() {
        List<CategoryDto> categoryList = categoryService.getCategoryList();
        return ResponseEntity.ok(categoryList);
    }
}
