package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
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

@RestController
@RequestMapping("/etc")
@RequiredArgsConstructor
public class EtcController {
    private final CategoryService categoryService;
    @Value("${app.base-url}")
    private String baseUrl;

    @GetMapping("/uploads/{imageName}")
    public ResponseEntity<Resource> getProfileImage(@PathVariable String imageName) {
        try {
            String uploadDir = System.getProperty("user.dir") + "/uploads/user";
            File dir = new File(uploadDir);

            if (!dir.exists() || !dir.isDirectory()) {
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
                return ResponseEntity.notFound().build();
            }

            String fileExtension = ImageLogic.getFileExtension(matchedFile);
            MediaType mediaType = ImageLogic.getMediaType(fileExtension);
            Resource resource = new FileSystemResource(matchedFile);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @PostMapping("/image/uploads")
    public ResponseEntity<String> setImage(Authentication authentication, @RequestPart MultipartFile file) {
        return new ResponseEntity<>(baseUrl + "/etc/uploads/" + ImageLogic.saveProfile(file, authentication.getName()), HttpStatus.OK);
    }

    @GetMapping("/category")
    public ResponseEntity<List<CategoryDto>> getCategoryList() {
        return new ResponseEntity<>(categoryService.getCategoryList(), HttpStatus.OK);
    }
}
