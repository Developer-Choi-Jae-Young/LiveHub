package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.request.*;
import org.example.livehub.dto.response.CheckIdDto;
import org.example.livehub.entity.Category;
import org.example.livehub.entity.UserDetailsImpl;
import org.example.livehub.entity.Users;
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

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UsersRepository usersRepository;
    private final CategoryService categoryService;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        Users user = usersRepository.findByUserIdAndIsDel(userId, "N").orElseThrow(() -> new RuntimeException("User Not Found"));
        return new UserDetailsImpl(user);
    }

    public Users findByUserId(String userId) throws UsernameNotFoundException {
        return usersRepository.findByUserIdAndIsDel(userId, "N").orElseThrow(() -> new RuntimeException("User Not Found"));
    }

    @Transactional
    public HttpStatus save(UserRegisterDto userRegisterDto) {
        String randomStreamKey = null;
        int count = 0;

        while(count < 5) {
            count++;
            randomStreamKey = RandomKeyGenerator.generateRandomKey();
            if(usersRepository.countByStreamKey(randomStreamKey) > 0) {
                return HttpStatus.BAD_REQUEST;
            }
        }


        Users userEntity = Users.builder()
                .userId(userRegisterDto.getUserId())
                .name(userRegisterDto.getName())
                .email(userRegisterDto.getEmail())
                .password(userRegisterDto.getPassword())
                .streamKey(randomStreamKey)
                .role("USER")
                .isDel("N")
                .description("")
                .build();

        usersRepository.save(userEntity);
        return HttpStatus.OK;
    }

    @Transactional
    public String updateStreamInfo(StreamInfoDto streamInfoDto) {
        Category categoryEntity = categoryService.getCategoryById(streamInfoDto.getCategory());
        Users usersEntity = usersRepository.findByUserId(streamInfoDto.getUserId()).orElseThrow(() -> new RuntimeException("User Not Found"));;

        String returnMessage = null;

        if(categoryEntity != null && usersEntity != null) {
            usersEntity.setCategory(categoryEntity);
            usersEntity.setStreamRoomTitle(streamInfoDto.getStreamRoomTitle());
            usersEntity.setDescription(streamInfoDto.getDescription());
            returnMessage = "변경을 완료 하였습니다.";
        } else {
            returnMessage = "변경에 실패하셨습니다.";
        }

        return returnMessage;
    }

    @Transactional
    public Boolean updatePassword(PasswordEncoder passwordEncoder, UserUpdatePasswordDto userUpdatePasswordDto) {
        Users userEntity = usersRepository.findByUserId(userUpdatePasswordDto.getUserId()).orElseThrow(()->new RuntimeException("User Not Found"));
        Boolean returnValue = false;

        if(userEntity != null) {
            if (passwordEncoder.matches(userUpdatePasswordDto.getCurrentPassword(), userEntity.getPassword())) {
                userEntity.setPassword(passwordEncoder.encode(userUpdatePasswordDto.getNewPassword()));
                returnValue = true;
            } else {
                returnValue = false;
            }
        } else {
            returnValue = false;
        }

        return returnValue;
    }

    public Boolean updateProfile(String userId, MultipartFile file) {
        Users userEntity = usersRepository.findByUserId(userId).orElseThrow(()->new RuntimeException("User Not Found"));

        if (userEntity == null) {
            return false;
        }

        String fileName = "";
        if (file != null && !file.isEmpty()) {
            fileName = ImageLogic.saveProfile(file, userEntity.getUserId());
        }

        return true;
    }

    @Transactional
    public Boolean deleteUser(PasswordEncoder passwordEncoder, LoginDto loginDto) {
        Users userEntity = usersRepository.findByUserId(loginDto.getUserId()).orElseThrow(()->new RuntimeException("User Not Found"));
        Boolean returnValue = false;

        if(userEntity != null) {
            if(passwordEncoder.matches(loginDto.getPassword(), userEntity.getPassword())) {
                userEntity.setIsDel("Y");
                returnValue = true;
            } else {
                returnValue = false;
            }
        } else {
            returnValue = false;
        }

        return returnValue;
    }

    public CheckIdDto checkId(String checkId) {
        int count = usersRepository.countByUserId(checkId);

        boolean result = true;
        if(count > 0) {
            result = false;
        }

        return CheckIdDto.builder().available(result).build();
    }
}
