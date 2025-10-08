package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.dto.request.InfoBoardListDto;
import org.example.livehub.dto.request.UpdateInfoBoardDto;
import org.example.livehub.dto.request.WriteInfoBoardDto;
import org.example.livehub.dto.response.InfoBoardDto;
import org.example.livehub.dto.response.StreamInfoDto;
import org.example.livehub.entity.InfoBoard;
import org.example.livehub.repository.InfoBoardRepository;
import org.example.livehub.repository.custom.InfoBoardCustomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InfoBoardService {
    private final InfoBoardRepository infoBoardRepository;
    private final InfoBoardCustomRepository infoBoardCustomRepository;

    public List<InfoBoardDto> selectInfoBoardList(InfoBoardListDto infoBoardListDto) {
//        Pageable pageable = PageRequest.of(infoBoardListDto.getPage(), infoBoardListDto.getSize(), Sort.by(Sort.Direction.DESC, "createDate"));
//        Page<InfoBoard> pageResult;
//
//        if (infoBoardListDto.getSearch() == null || infoBoardListDto.getSearch().trim().isEmpty()) {
//            pageResult = infoBoardRepository.findAllByIsDel(pageable, "N");
//        } else {
//            pageResult = infoBoardRepository.findAllByIsDelAndTitleContaining(pageable, "N", infoBoardListDto.getSearch());
//        }
//
//        return pageResult.map(entity -> InfoBoardDto.builder().
//                id(entity.getId())
//                .title(entity.getTitle())
//                .important(entity.getIsImportant())
//                .views(entity.getViewCount())
//                .date(entity.getCreateDate()).content(entity.getContents())
//                .build()).toList();
        return infoBoardCustomRepository.findAll(infoBoardListDto).stream().map(entity -> InfoBoardDto.builder().                 id(entity.getId())
                .title(entity.getTitle())
                .important(entity.getIsImportant())
                .views(entity.getViewCount())
                .date(entity.getCreateDate()).content(entity.getContents())
                .build()).toList();
    }

    public String saveInfoBoard(WriteInfoBoardDto writeInfoBoardDto) {
        InfoBoard infoBoardEntity = InfoBoard.builder().title(writeInfoBoardDto.getTitle())
                .isDel("N")
                .contents(writeInfoBoardDto.getContent())
                .isImportant(writeInfoBoardDto.getImportant() ? "Y" : "N")
                .viewCount(0).build();

        infoBoardRepository.save(infoBoardEntity);
        return "작성에 성공하였습니다.";
    }

    public int selectInfoBoardListCount() {
        return infoBoardRepository.findAll().size();
    }

    @Transactional
    public Boolean deleteInfoBoard(long id) {
        Boolean returnValue = false;

        InfoBoard infoBoardEntity = infoBoardRepository.findByIdAndIsDel(id, "N").orElseThrow(() -> new RuntimeException("조회된 공지사항이 없습니다."));

        if(infoBoardEntity != null) {
            infoBoardEntity.setIsDel("Y");
            returnValue = true;
        }

        return returnValue;
    }

    @Transactional
    public InfoBoardDto selectInfoBoard(long id) {
        InfoBoard infoBoardEnity = infoBoardRepository.findByIdAndIsDel(id, "N").orElseThrow(() -> new RuntimeException("조회된 공지사항이 없습니다."));

        infoBoardEnity.setViewCount(infoBoardEnity.getViewCount() + 1);

        return InfoBoardDto.builder()
                .id(infoBoardEnity.getId())
                .title(infoBoardEnity.getTitle())
                .views(infoBoardEnity.getViewCount())
                .content(infoBoardEnity.getContents())
                .date(infoBoardEnity.getCreateDate())
                .important(infoBoardEnity.getIsImportant())
                .build();
    }

    @Transactional
    public Boolean updateInfoBoard(long id, UpdateInfoBoardDto updateInfoBoardDto) {
        Boolean returnValue = false;
        InfoBoard infoBoardEnity = infoBoardRepository.findByIdAndIsDel(id, "N").orElseThrow(() -> new RuntimeException("조회된 공지사항이 없습니다."));

        if (infoBoardEnity != null) {
            infoBoardEnity.setIsImportant(updateInfoBoardDto.isImportent() ? "Y" : "N");
            infoBoardEnity.setContents(updateInfoBoardDto.getContent());
            infoBoardEnity.setTitle(updateInfoBoardDto.getTitle());
            returnValue = true;
        }

        return returnValue;
    }
}
