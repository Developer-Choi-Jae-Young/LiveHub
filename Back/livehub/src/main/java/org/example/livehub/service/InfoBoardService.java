package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.constants.AppConstants;
import org.example.livehub.dto.request.InfoBoardListDto;
import org.example.livehub.dto.request.UpdateInfoBoardDto;
import org.example.livehub.dto.request.WriteInfoBoardDto;
import org.example.livehub.dto.response.InfoBoardDto;
import org.example.livehub.entity.InfoBoard;
import org.example.livehub.exception.InfoBoardNotFoundException;
import org.example.livehub.repository.InfoBoardRepository;
import org.example.livehub.repository.custom.InfoBoardCustomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InfoBoardService {
    private final InfoBoardRepository infoBoardRepository;
    private final InfoBoardCustomRepository infoBoardCustomRepository;

    @Transactional(readOnly = true)
    public List<InfoBoardDto> selectInfoBoardList(InfoBoardListDto infoBoardListDto) {
        return infoBoardCustomRepository.findAll(infoBoardListDto).stream()
                .map(entity -> InfoBoardDto.builder()
                        .id(entity.getId())
                        .title(entity.getTitle())
                        .important(entity.getIsImportant())
                        .views(entity.getViewCount())
                        .date(entity.getCreateDate())
                        .content(entity.getContents())
                        .build())
                .toList();
    }

    @Transactional
    public String saveInfoBoard(WriteInfoBoardDto writeInfoBoardDto) {
        InfoBoard infoBoardEntity = InfoBoard.builder()
                .title(writeInfoBoardDto.getTitle())
                .isDel(AppConstants.YesNo.NO)
                .contents(writeInfoBoardDto.getContent())
                .isImportant(AppConstants.YesNo.fromBoolean(writeInfoBoardDto.getImportant()))
                .viewCount(0)
                .build();

        infoBoardRepository.save(infoBoardEntity);
        return "작성에 성공하였습니다.";
    }

    @Transactional(readOnly = true)
    public int selectInfoBoardListCount() {
        return infoBoardRepository.findAll().size();
    }

    @Transactional
    public Boolean deleteInfoBoard(long id) {
        InfoBoard infoBoardEntity = infoBoardRepository.findByIdAndIsDel(id, AppConstants.YesNo.NO)
                .orElseThrow(() -> new InfoBoardNotFoundException("공지사항을 찾을 수 없습니다. ID: " + id));

        infoBoardEntity.setIsDel(AppConstants.YesNo.YES);
        return true;
    }

    @Transactional
    public InfoBoardDto selectInfoBoard(long id) {
        InfoBoard infoBoardEntity = infoBoardRepository.findByIdAndIsDel(id, AppConstants.YesNo.NO)
                .orElseThrow(() -> new InfoBoardNotFoundException("공지사항을 찾을 수 없습니다. ID: " + id));

        int currentViewCount = infoBoardEntity.getViewCount();

        // 조회수 원자적 증가 (동시성 문제 해결)
        int updated = infoBoardRepository.incrementViewCountAtomic(id);
        if (updated == 0) {
            log.warn("Failed to increment view count for InfoBoard id: {}", id);
        }

        return InfoBoardDto.builder()
                .id(infoBoardEntity.getId())
                .title(infoBoardEntity.getTitle())
                .views(currentViewCount + 1) // 증가된 값 반영
                .content(infoBoardEntity.getContents())
                .date(infoBoardEntity.getCreateDate())
                .important(infoBoardEntity.getIsImportant())
                .build();
    }

    @Transactional
    public Boolean updateInfoBoard(long id, UpdateInfoBoardDto updateInfoBoardDto) {
        InfoBoard infoBoardEntity = infoBoardRepository.findByIdAndIsDel(id, AppConstants.YesNo.NO)
                .orElseThrow(() -> new InfoBoardNotFoundException("공지사항을 찾을 수 없습니다. ID: " + id));

        infoBoardEntity.setIsImportant(AppConstants.YesNo.fromBoolean(updateInfoBoardDto.isImportant()));
        infoBoardEntity.setContents(updateInfoBoardDto.getContent());
        infoBoardEntity.setTitle(updateInfoBoardDto.getTitle());

        return true;
    }
}
