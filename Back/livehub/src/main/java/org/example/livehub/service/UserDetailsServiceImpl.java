package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.constants.AppConstants;
import org.example.livehub.dto.request.*;
import org.example.livehub.dto.response.CheckIdDto;
import org.example.livehub.entity.Category;
import org.example.livehub.entity.UserDetailsImpl;
import org.example.livehub.entity.Users;
import org.example.livehub.exception.UserNotFoundException;
import org.example.livehub.global.ImageLogic;
import org.example.livehub.global.RandomKeyGenerator;
import org.example.livehub.repository.UsersRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UsersRepository usersRepository;
    private final CategoryService categoryService;
    private final ImageLogic imageLogic;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        Users user = usersRepository.findByUserIdAndIsDel(userId, AppConstants.YesNo.NO)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userId));
        return new UserDetailsImpl(user);
    }

    public Users findByUserId(String userId) throws UsernameNotFoundException {
        return usersRepository.findByUserIdAndIsDel(userId, AppConstants.YesNo.NO)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
    }

    @Transactional
    public HttpStatus save(UserRegisterDto userRegisterDto) {
        // 고유한 스트림 키 생성
        String randomStreamKey = generateUniqueStreamKey();
        if (randomStreamKey == null) {
            log.error("Failed to generate unique stream key after {} attempts",
                    AppConstants.RandomKey.MAX_RETRY_COUNT);
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }

        Users userEntity = Users.builder()
                .userId(userRegisterDto.getUserId())
                .name(userRegisterDto.getName())
                .email(userRegisterDto.getEmail())
                .password(userRegisterDto.getPassword())
                .streamKey(randomStreamKey)
                .role(AppConstants.UserRole.USER)
                .isDel(AppConstants.YesNo.NO)
                .description("")
                .build();

        usersRepository.save(userEntity);
        log.info("New user registered: {}", userRegisterDto.getUserId());
        return HttpStatus.OK;
    }

    /**
     * 고유한 스트림 키 생성
     * 최대 5번 재시도하며, 중복되지 않는 키를 생성합니다.
     */
    private String generateUniqueStreamKey() {
        for (int attempt = 0; attempt < AppConstants.RandomKey.MAX_RETRY_COUNT; attempt++) {
            String streamKey = RandomKeyGenerator.generateRandomKey();

            if (usersRepository.countByStreamKey(streamKey) == 0) {
                return streamKey;
            }

            log.warn("Stream key collision detected, retrying... (attempt {}/{})",
                    attempt + 1, AppConstants.RandomKey.MAX_RETRY_COUNT);
        }

        return null; // 5번 시도 후에도 실패
    }

    @Transactional
    public void updateStreamInfo(StreamInfoDto streamInfoDto) {
        Category categoryEntity = categoryService.getCategoryById(streamInfoDto.getCategory());
        Users usersEntity = usersRepository.findByUserId(streamInfoDto.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + streamInfoDto.getUserId()));

        if (categoryEntity == null) {
            throw new IllegalArgumentException("Invalid category ID: " + streamInfoDto.getCategory());
        }

        usersEntity.setCategory(categoryEntity);
        usersEntity.setStreamRoomTitle(streamInfoDto.getStreamRoomTitle());
        usersEntity.setDescription(streamInfoDto.getDescription());

        log.info("Updated stream info for user: {}", streamInfoDto.getUserId());
    }

    @Transactional
    public boolean updatePassword(PasswordEncoder passwordEncoder, UserUpdatePasswordDto dto) {
        Users userEntity = usersRepository.findByUserId(dto.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + dto.getUserId()));

        // 현재 비밀번호 확인
        if (!passwordEncoder.matches(dto.getCurrentPassword(), userEntity.getPassword())) {
            log.warn("Password update failed: incorrect current password for user {}", dto.getUserId());
            return false;
        }

        // 새 비밀번호로 변경
        userEntity.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        log.info("Password updated for user: {}", dto.getUserId());
        return true;
    }

    @Transactional
    public boolean updateProfile(String userId, MultipartFile file) {
        Users userEntity = usersRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        if (file != null && !file.isEmpty()) {
            try {
                String fileName = imageLogic.saveProfile(file, userEntity.getUserId());
                log.info("Profile image updated for user: {} (filename: {})", userId, fileName);
            } catch (java.io.IOException e) {
                log.error("Failed to save profile image for user: {}", userId, e);
                return false;
            } catch (IllegalArgumentException e) {
                log.error("Invalid file for user: {}", userId, e);
                return false;
            }
        } else {
            log.warn("No file provided for profile update: {}", userId);
        }

        return true;
    }

    @Transactional
    public boolean deleteUser(PasswordEncoder passwordEncoder, LoginDto loginDto) {
        Users userEntity = usersRepository.findByUserId(loginDto.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + loginDto.getUserId()));

        // 비밀번호 확인
        if (!passwordEncoder.matches(loginDto.getPassword(), userEntity.getPassword())) {
            log.warn("User deletion failed: incorrect password for user {}", loginDto.getUserId());
            return false;
        }

        // 소프트 삭제
        userEntity.setIsDel(AppConstants.YesNo.YES);
        log.info("User soft-deleted: {}", loginDto.getUserId());
        return true;
    }

    /**
     * 사용자 ID 중복 확인
     */
    @Transactional(readOnly = true)
    public CheckIdDto checkId(String checkId) {
        int count = usersRepository.countByUserId(checkId);
        boolean available = (count == 0);

        return CheckIdDto.builder()
                .available(available)
                .build();
    }
}
