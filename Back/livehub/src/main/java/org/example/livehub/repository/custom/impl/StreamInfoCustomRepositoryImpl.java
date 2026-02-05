package org.example.livehub.repository.custom.impl;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.AllArgsConstructor;
import org.example.livehub.constants.AppConstants;
import org.example.livehub.dto.request.StreamInfoListDto;
import org.example.livehub.entity.StreamInfo;
import org.example.livehub.repository.custom.StreamInfoCustomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

import static org.example.livehub.entity.QUsers.users;
import static org.example.livehub.entity.QCategory.category;
import static org.example.livehub.entity.QStreamInfo.streamInfo;

@Repository
@AllArgsConstructor
public class StreamInfoCustomRepositoryImpl implements StreamInfoCustomRepository {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<StreamInfo> findAll(StreamInfoListDto streamInfoListDto) {
        // 1. 콘텐츠 쿼리 (데이터 목록 조회)
        List<StreamInfo> content = jpaQueryFactory
                .selectFrom(streamInfo)
                .join(streamInfo.users, users).fetchJoin()
                .join(streamInfo.users.category, category).fetchJoin()
                .where(
                        searchTitle(streamInfoListDto.getSearch()),
                        categoryContents(streamInfoListDto.getCategory()),
                        streamInfo.isLive.eq(AppConstants.StreamStatus.LIVE)
                )
                .offset(streamInfoListDto.getPage() * streamInfoListDto.getSize())   // 페이지 시작점
                .limit(streamInfoListDto.getSize())    // 한 페이지에 보여줄 개수
                .fetch();

        // 2. 카운트 쿼리 (전체 데이터 수 조회)
        Long total = jpaQueryFactory
                .select(streamInfo.count())
                .from(streamInfo)
                .where(
                        searchTitle(streamInfoListDto.getSearch()),
                        categoryContents(streamInfoListDto.getCategory()),
                        streamInfo.isLive.eq(AppConstants.StreamStatus.LIVE)
                )
                .fetchOne();

        // 3. Page 객체로 변환하여 반환
        return new PageImpl<>(content, PageRequest.of(streamInfoListDto.getPage(), streamInfoListDto.getSize()), total);
    }

    private BooleanExpression searchTitle(String search) {
        return StringUtils.hasText(search) ? streamInfo.users.streamRoomTitle.contains(search) : null;
    }

    public BooleanExpression categoryContents(String category) {
        return StringUtils.hasText(category) ? streamInfo.users.category.contents.eq(category) : null;
    }
}