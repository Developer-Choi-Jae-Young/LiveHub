package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.constants.AppConstants;
import org.example.livehub.dto.request.StreamInfoListDto;
import org.example.livehub.dto.response.StreamInfoDto;
import org.example.livehub.dto.response.StreamInfoViewDto;
import org.example.livehub.entity.Category;
import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
import org.example.livehub.exception.StreamInfoNotFoundException;
import org.example.livehub.exception.UserNotFoundException;
import org.example.livehub.repository.StreamInfoRepository;
import org.example.livehub.repository.UsersRepository;
import org.example.livehub.repository.custom.StreamInfoCustomRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StreamInfoService {
    private final StreamInfoRepository streamInfoRepository;
    private final UsersRepository usersRepository;
    private final NotificationService notificationService;
    private final StreamInfoCustomRepository streamInfoCustomRepository;

    public List<StreamInfoDto> selectStreamInfoList(StreamInfoListDto streamInfoListDto) {
        List<StreamInfoDto> streamInfoDtoList = null;

        Pageable pageable = PageRequest.of(streamInfoListDto.getPage(), streamInfoListDto.getSize(), Sort.by(Sort.Direction.DESC, "viewCount"));
        /*
        if(streamInfoListDto.getCategory().isEmpty() && streamInfoListDto.getSearch().isEmpty()) {
            streamInfoDtoList = streamInfoRepository.findAllByIsLiveOrderByViewCountDesc("Y", pageable).stream().map(entity -> StreamInfoDto.builder()
                            .id(entity.getId())
                            .title(entity.getUsers().getStreamRoomTitle())
                            .category(entity.getUsers().getCategory().getContents())
                            .streamerName(entity.getUsers().getUserId())
                            .viewers(entity.getViewCount())
                            .build()).toList();
        } else if(streamInfoListDto.getCategory().isEmpty() && !streamInfoListDto.getSearch().isEmpty()) {
            streamInfoDtoList = streamInfoRepository.findAllByIsLiveAndUsers_StreamRoomTitle("Y", streamInfoListDto.getSearch(), pageable).stream().map(entity -> StreamInfoDto.builder()
                    .id(entity.getId())
                    .title(entity.getUsers().getStreamRoomTitle())
                    .category(entity.getUsers().getCategory().getContents())
                    .streamerName(entity.getUsers().getUserId())
                    .viewers(entity.getViewCount())
                    .build()).toList();
        } else if(!streamInfoListDto.getCategory().isEmpty() && streamInfoListDto.getSearch().isEmpty()) {
            streamInfoDtoList = streamInfoRepository.findAllByIsLiveAndUsers_Category_Contents("Y", streamInfoListDto.getCategory(), pageable).stream().map(entity -> StreamInfoDto.builder()
                    .id(entity.getId())
                    .title(entity.getUsers().getStreamRoomTitle())
                    .category(entity.getUsers().getCategory().getContents())
                    .streamerName(entity.getUsers().getUserId())
                    .viewers(entity.getViewCount())
                    .build()).toList();
        } else {
            streamInfoDtoList = streamInfoRepository.findAllByIsLiveAndUsers_Category_ContentsAndUsers_StreamRoomTitle("Y", streamInfoListDto.getCategory(), streamInfoListDto.getSearch(), pageable).stream().map(entity -> StreamInfoDto.builder()
                    .id(entity.getId())
                    .title(entity.getUsers().getStreamRoomTitle())
                    .category(entity.getUsers().getCategory().getContents())
                    .streamerName(entity.getUsers().getUserId())
                    .viewers(entity.getViewCount())
                    .build()).toList();
        }*/

        streamInfoDtoList = streamInfoCustomRepository.findAll(streamInfoListDto).stream().map(entity -> StreamInfoDto.builder()
                .id(entity.getId())
                .title(entity.getUsers().getStreamRoomTitle())
                .category(entity.getUsers().getCategory().getContents())
                .streamerName(entity.getUsers().getUserId())
                .viewers(entity.getViewCount())
                .build()).toList();

        return streamInfoDtoList;
    }

    @Transactional
    public void save(String streamKey) {
        // 비관적 락으로 동시성 문제 방지
        Users userEntity = usersRepository.findByStreamKeyAndIsDelWithLock(streamKey, AppConstants.YesNo.NO)
            .orElseThrow(() -> new UserNotFoundException("User not found with streamKey: " + streamKey));
        
        StreamInfo streamInfoEntity = userEntity.getStreamInfo();
        if(streamInfoEntity == null) {
            StreamInfo newStreamInfoEntity = StreamInfo.builder()
                .viewCount(0)
                .isLive(AppConstants.StreamStatus.LIVE)
                .startedAt(LocalDateTime.now())
                .build();
            streamInfoRepository.save(newStreamInfoEntity);
            userEntity.setStreamInfo(newStreamInfoEntity);
            log.info("Created new StreamInfo for user: {}", streamKey);
        } else {
            streamInfoEntity.setIsLive(AppConstants.StreamStatus.LIVE);
            streamInfoEntity.setViewCount(0);
            streamInfoEntity.setStartedAt(LocalDateTime.now());
            log.info("Restarted stream for user: {}", streamKey);

            notificationService.saveNotification(userEntity.getUserId(), userEntity.getUserId() + "님의 라이브가 시작되었습니다.");
        }
    }

    @Transactional
    public StreamInfoViewDto selectStreamInfoView(int id) {
        StreamInfo streamInfoEntity = streamInfoRepository.findById(id)
            .orElseThrow(() -> new StreamInfoNotFoundException("StreamInfo not found with id: " + id));
        Users userEntity = streamInfoEntity.getUsers();
        Category categoryEntity = userEntity.getCategory();

        return StreamInfoViewDto.builder()
                .id(streamInfoEntity.getId())
                .description(userEntity.getDescription())
                .startedAt(streamInfoEntity.getStartedAt())
                .viewers(streamInfoEntity.getViewCount())
                .streamUrl(userEntity.getStreamKey())
                .streamerName(userEntity.getName())
                .title(userEntity.getStreamRoomTitle())
                .totalViews(0)
                .category(categoryEntity.getContents())
                .followers(0)
                .isLive(streamInfoEntity.getIsLive())
                .build();
    }

    @Transactional
    public void liveOff(String streamKey) {
        Users usersEntity = usersRepository.findByStreamKeyAndIsDel(streamKey, AppConstants.YesNo.NO)
            .orElseThrow(() -> new UserNotFoundException("User not found with streamKey: " + streamKey));
        
        usersEntity.getStreamInfo().setIsLive(AppConstants.StreamStatus.OFFLINE);
        log.info("Stream ended for user: {}", streamKey);
    }

    @Transactional
    public void incrementViewCount(int id) {
        int updatedRows = streamInfoRepository.incrementViewCountAtomic(id);
        if (updatedRows == 0) {
            throw new StreamInfoNotFoundException("StreamInfo not found with id: " + id);
        }
        log.debug("Incremented viewCount for streamInfo id: {}", id);
    }

    @Transactional
    public void decrementViewCount(int id) {
        int updatedRows = streamInfoRepository.decrementViewCountAtomic(id);
        if (updatedRows == 0) {
            // StreamInfo가 없거나 viewCount가 이미 0인 경우
            log.warn("Failed to decrement viewCount for streamInfo id: {} (not found or already 0)", id);
        }
        log.debug("Decremented viewCount for streamInfo id: {}", id);
    }
}
