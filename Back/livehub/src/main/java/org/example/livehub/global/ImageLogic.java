package org.example.livehub.global;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class ImageLogic {
    
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    
    @Value("${file.upload.path:uploads/user/}")
    private String uploadBasePath;
    
    /**
     * 파일의 확장자를 확인하기 위한 메소드
     * @param file 확인하고자 하는 파일을 입력
     * @return 해당 파일의 확장자
     */
    public String getFileExtension(File file) {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("파일이 존재하지 않습니다.");
        }
        
        String name = file.getName();
        int lastDotIndex = name.lastIndexOf('.');
        
        if (lastDotIndex == -1 || lastDotIndex == name.length() - 1) {
            throw new IllegalArgumentException("유효한 파일 확장자가 없습니다.");
        }
        
        return name.substring(lastDotIndex + 1).toLowerCase();
    }

    /**
     * 이미지 확장자를 고려하여 MediaType을 return한다.
     * @param extension 이미지 확장자
     * @return MediaType
     */
    public MediaType getMediaType(String extension) {
        if (extension == null || extension.isEmpty()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        
        return switch (extension.toLowerCase()) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }

    /**
     * 요청받은 파일명을 분리하여 회원아이디를 파일명에 붙힘 확장자 포함
     * @param file 요청받은 MultipartFile 타입의 파일
     * @return 회원아이디 더해진 파일명
     */
    private String profileNameSplitDot(MultipartFile file, String memberId) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("파일이 비어있습니다.");
        }
        
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.contains(".")) {
            throw new IllegalArgumentException("유효하지 않은 파일명입니다.");
        }
        
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        
        // 허용된 확장자 검증
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("허용되지 않은 파일 형식입니다. 허용 형식: " + ALLOWED_EXTENSIONS);
        }
        
        return memberId + "." + extension;
    }

    /**
     * 요청받은 파일명을 분리하여 회원아이디를 파일명에 붙힘 확장자 미포함
     * @param file 요청받은 MultipartFile 타입의 파일
     * @return 회원아이디 더해진 파일명
     */
    private String profileNameSplit(MultipartFile file, String memberId) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("파일이 비어있습니다.");
        }
        
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.contains(".")) {
            throw new IllegalArgumentException("유효하지 않은 파일명입니다.");
        }
        
        return memberId;
    }

    /**
     * 프로필 파일 저장을 위한 메서드
     * @param file 요청받은 MultipartFile 타입의 변수
     * @param memberId 회원 ID
     * @return 저장한 파일명
     * @throws IOException 파일 저장 중 오류 발생 시
     */
    public String saveProfile(MultipartFile file, String memberId) throws IOException {
        // 입력 검증
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("파일이 비어있습니다.");
        }
        
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException("회원 ID가 유효하지 않습니다.");
        }
        
        // 파일 크기 검증
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("파일 크기가 제한을 초과했습니다. 최대 크기: " + (MAX_FILE_SIZE / 1024 / 1024) + "MB");
        }

        // 업로드 디렉토리 설정
        Path uploadPath = Paths.get(System.getProperty("user.dir"), uploadBasePath);
        
        // 디렉토리 생성
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath);
                log.info("Created upload directory: {}", uploadPath);
            } catch (IOException e) {
                log.error("Failed to create upload directory: {}", uploadPath, e);
                throw new IOException("업로드 디렉토리 생성에 실패했습니다: " + uploadPath, e);
            }
        }

        String fileNameDot = profileNameSplitDot(file, memberId);
        String fileName = profileNameSplit(file, memberId);

        Path destinationPath = uploadPath.resolve(fileNameDot);
        
        try {
            // 기존 파일 삭제 (같은 회원ID의 다른 확장자 파일들)
            deleteExistingProfileFiles(uploadPath, memberId);
            
            // 파일 저장
            file.transferTo(destinationPath.toFile());
            log.info("Profile image saved successfully: {}", destinationPath);
            
            return fileName;
        } catch (IOException e) {
            log.error("Failed to save profile image for memberId: {}", memberId, e);
            throw new IOException("프로필 이미지 저장에 실패했습니다.", e);
        }
    }
    
    /**
     * 기존 프로필 파일 삭제 (확장자 변경 시 이전 파일 제거용)
     */
    private void deleteExistingProfileFiles(Path uploadPath, String memberId) throws IOException {
        for (String ext : ALLOWED_EXTENSIONS) {
            Path existingFile = uploadPath.resolve(memberId + "." + ext);
            if (Files.exists(existingFile)) {
                try {
                    Files.delete(existingFile);
                    log.debug("Deleted existing profile file: {}", existingFile);
                } catch (IOException e) {
                    log.warn("Failed to delete existing profile file: {}", existingFile, e);
                    // 기존 파일 삭제 실패는 치명적이지 않으므로 계속 진행
                }
            }
        }
    }
}
