package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.constants.AppConstants;
import org.example.livehub.entity.Favorite;
import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
import org.example.livehub.exception.StreamInfoNotFoundException;
import org.example.livehub.repository.FavoriteRepository;
import org.example.livehub.repository.StreamInfoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final UserDetailsServiceImpl userDetailsService;
    private final StreamInfoRepository streamInfoRepository;

    /**
     * 특정 스트림을 팔로우한 사용자 목록 조회 (N+1 문제 해결)
     */
    @Transactional(readOnly = true)
    public List<Users> selectByStreamInfo(StreamInfo streamInfo) {
        // fetch join을 사용하여 N+1 문제 해결
        List<Favorite> favoriteList = favoriteRepository.findAllByStreamInfoAndIsDelWithUsers(
                streamInfo,
                AppConstants.YesNo.NO
        );

        return favoriteList.stream()
                .map(Favorite::getUsers)
                .distinct()
                .toList();
    }

    /**
     * 팔로우 토글 (팔로우 <-> 언팔로우)
     * 동시성 문제 해결: 비관적 락(PESSIMISTIC_WRITE) 사용
     *
     * @return 팔로우 상태 (true: 팔로우 중, false: 언팔로우 상태)
     */
    @Transactional
    public boolean toggleFollow(int streamId, String userId) {
        StreamInfo streamInfoEntity = streamInfoRepository.findById(streamId)
                .orElseThrow(() -> new StreamInfoNotFoundException("StreamInfo not found with id: " + streamId));
        Users userEntity = userDetailsService.findByUserId(userId);

        // 비관적 락으로 동시성 문제 해결
        Optional<Favorite> favoriteOptional = favoriteRepository.findByStreamInfoAndUsersWithLock(streamInfoEntity, userEntity);

        if (favoriteOptional.isPresent()) {
            Favorite favoriteEntity = favoriteOptional.get();
            // 이미 존재하면 토글
            boolean currentlyDeleted = AppConstants.YesNo.isYes(favoriteEntity.getIsDel());
            String newStatus = currentlyDeleted ? AppConstants.YesNo.NO : AppConstants.YesNo.YES;
            favoriteEntity.setIsDel(newStatus);

            boolean isNowFollowing = !currentlyDeleted;
            log.info("Toggled follow status for user {} on stream {}: following={}",
                    userId, streamId, isNowFollowing);
            return isNowFollowing;
        } else {
            // 새로 생성 (팔로우)
            Favorite newFavorite = Favorite.builder()
                    .users(userEntity)
                    .isDel(AppConstants.YesNo.NO)
                    .streamInfo(streamInfoEntity)
                    .build();

            favoriteRepository.save(newFavorite);
            log.info("Created new follow for user {} on stream {}", userId, streamId);
            return true; // 팔로우 중
        }
    }

    /**
     * 팔로우 상태 확인
     */
    @Transactional(readOnly = true)
    public boolean isFollowing(int streamId, String userId) {
        StreamInfo streamInfoEntity = streamInfoRepository.findById(streamId)
                .orElseThrow(() -> new StreamInfoNotFoundException("StreamInfo not found with id: " + streamId));
        Users userEntity = userDetailsService.findByUserId(userId);

        Favorite favoriteEntity = favoriteRepository.findByStreamInfoAndUsersAndIsDel(
                streamInfoEntity,
                userEntity,
                AppConstants.YesNo.NO
        );

        return favoriteEntity != null;
    }
}
