package org.example.livehub.repository.custom.impl;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.AllArgsConstructor;
import org.example.livehub.constants.AppConstants;
import org.example.livehub.dto.request.InfoBoardListDto;
import org.example.livehub.entity.InfoBoard;
import org.example.livehub.repository.custom.InfoBoardCustomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

import static org.example.livehub.entity.QInfoBoard.infoBoard;

@Repository
@AllArgsConstructor
public class InfoBoardCustomRepositoryImpl implements InfoBoardCustomRepository {
    private final JPAQueryFactory jpaQueryFactory;

    public Page<InfoBoard> findAll(InfoBoardListDto infoBoardListDto) {
        List<InfoBoard> content = jpaQueryFactory
                .selectFrom(infoBoard)
                .where(
                        titleContains(infoBoardListDto.getSearch()),
                        isImportantEq(infoBoardListDto.getImportant()),
                        infoBoard.isDel.eq(AppConstants.YesNo.NO)
                )
                .offset(infoBoardListDto.getPage() * infoBoardListDto.getSize())   // 페이지 시작점
                .limit(infoBoardListDto.getSize())    // 한 페이지에 보여줄 개수
                .fetch();

        Long total = jpaQueryFactory
                .select(infoBoard.count())
                .from(infoBoard)
                .where(
                        titleContains(infoBoardListDto.getSearch()),
                        isImportantEq(infoBoardListDto.getImportant()),
                        infoBoard.isDel.eq(AppConstants.YesNo.NO)
                )
                .fetchOne();

        // 3. Page 객체로 변환하여 반환
        return new PageImpl<>(content, PageRequest.of(infoBoardListDto.getPage(), infoBoardListDto.getSize()), total);
    }

    private BooleanExpression titleContains(String search) {
        return StringUtils.hasText(search) ? infoBoard.title.contains(search) : null;
    }

    private BooleanExpression isImportantEq(String important) {
        return StringUtils.hasText(important) ? infoBoard.isImportant.eq(important) : null;
    }
}
