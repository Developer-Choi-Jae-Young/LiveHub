package org.example.livehub.repository;

import org.example.livehub.constants.AppConstants;
import org.example.livehub.entity.InfoBoard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InfoBoardRepository extends JpaRepository<InfoBoard, Integer> {
    Optional<InfoBoard> findByIdAndIsDel(long id, String isDel);

    /**
     * 조회수 원자적 증가 (동시성 문제 해결)
     */
    @Modifying
    @Query("UPDATE InfoBoard i SET i.viewCount = i.viewCount + 1 WHERE i.id = :id AND i.isDel = '" + AppConstants.YesNo.NO + "'")
    int incrementViewCountAtomic(@Param("id") long id);
}
