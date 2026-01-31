package org.example.livehub.repository;

import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StreamInfoRepository extends JpaRepository<StreamInfo, Integer> {
    Page<StreamInfo> findAllByIsLiveOrderByViewCountDesc(String isLive, Pageable pageable);

    Page<StreamInfo> findAllByIsLiveAndUsers_Category_ContentsAndUsers_StreamRoomTitle(String isLive, String category, String search, Pageable pageable);

    Page<StreamInfo> findAllByIsLiveAndUsers_Category_Contents(String isLive, String category, Pageable pageable);

    Page<StreamInfo> findAllByIsLiveAndUsers_StreamRoomTitle(String isLive, String search, Pageable pageable);

    Optional<StreamInfo> findByUsers(Users users);
    
    // 동시성 문제 해결을 위한 원자적 업데이트 쿼리
    @Modifying
    @Query("UPDATE StreamInfo s SET s.viewCount = s.viewCount + 1 WHERE s.id = :id")
    int incrementViewCountAtomic(@Param("id") int id);
    
    @Modifying
    @Query("UPDATE StreamInfo s SET s.viewCount = s.viewCount - 1 WHERE s.id = :id AND s.viewCount > 0")
    int decrementViewCountAtomic(@Param("id") int id);
}
