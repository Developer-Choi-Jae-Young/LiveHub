package org.example.livehub.repository;

import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StreamInfoRepository extends JpaRepository<StreamInfo, Integer> {
    Page<StreamInfo> findAllByIsLiveOrderByViewCountDesc(String isLive, Pageable pageable);

    Page<StreamInfo> findAllByIsLiveAndUsers_Category_ContentsAndUsers_StreamRoomTitle(String isLive, String category, String search, Pageable pageable);

    Page<StreamInfo> findAllByIsLiveAndUsers_Category_Contents(String isLive, String category, Pageable pageable);

    Page<StreamInfo> findAllByIsLiveAndUsers_StreamRoomTitle(String isLive, String search, Pageable pageable);

    Optional<StreamInfo> findByUsers(Users users);
}
