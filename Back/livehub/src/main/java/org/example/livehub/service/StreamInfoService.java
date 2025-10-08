package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.dto.request.StreamInfoListDto;
import org.example.livehub.dto.response.StreamInfoDto;
import org.example.livehub.dto.response.StreamInfoViewDto;
import org.example.livehub.entity.Category;
import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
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
    public boolean save(String streamKey) {
        boolean returnValue = false;

        Users userEntity = usersRepository.findByStreamKeyAndIsDel(streamKey ,"N").orElseThrow(()->new RuntimeException("User Not Found"));
        StreamInfo streamInfoEntity = userEntity.getStreamInfo();
        if(streamInfoEntity == null) {
            StreamInfo newStreamInfoEntity = StreamInfo.builder().viewCount(0).isLive("Y").startedAt(LocalDateTime.now()).build();
            streamInfoRepository.save(newStreamInfoEntity);
            userEntity.setStreamInfo(newStreamInfoEntity);
        } else {
            streamInfoEntity.setIsLive("Y");
            streamInfoEntity.setViewCount(0);
            streamInfoEntity.setStartedAt(LocalDateTime.now());

            notificationService.saveNotification(userEntity.getUserId(), userEntity.getUserId() + "님의 라이브가 시작되었습니다.");
        }

        returnValue = true;

        return returnValue;
    }

    @Transactional
    public StreamInfoViewDto selectStreamInfoView(int id) {
        StreamInfo streamInfoEntity = streamInfoRepository.findById(id).orElseThrow(() -> new RuntimeException("Not Found StreamInfo"));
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
    public boolean liveOff(String streamKey) {
        boolean returnValue = false;
        Users usersEntity = usersRepository.findByStreamKeyAndIsDel(streamKey, "N").orElseThrow(() -> new RuntimeException("Not Found Users"));

        if(usersEntity != null) {
            usersEntity.getStreamInfo().setIsLive("N");
            returnValue = true;
        }

        return returnValue;
    }

    @Transactional
    public void incrementViewCount(int id) {
        StreamInfo streamInfoEntity = streamInfoRepository.findById(id).orElseThrow(() -> new RuntimeException("Not Fount StreamInfo"));
        streamInfoEntity.setViewCount(streamInfoEntity.getViewCount() + 1);
    }

    @Transactional
    public void decrementViewCount(int id) {
        StreamInfo streamInfoEntity = streamInfoRepository.findById(id).orElseThrow(() -> new RuntimeException("Not Fount StreamInfo"));
        streamInfoEntity.setViewCount(streamInfoEntity.getViewCount() - 1);
    }
}
