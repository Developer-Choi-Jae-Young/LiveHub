package org.example.livehub.repository.custom;

import org.example.livehub.dto.request.InfoBoardListDto;
import org.example.livehub.entity.InfoBoard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InfoBoardCustomRepository {
    Page<InfoBoard> findAll(InfoBoardListDto infoBoardListDto);
}
