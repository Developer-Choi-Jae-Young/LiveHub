package org.example.livehub.repository;

import org.example.livehub.entity.InfoBoard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InfoBoardRepository extends JpaRepository<InfoBoard, Integer> {
    Page<InfoBoard> findAllByIsDelAndTitleContaining(Pageable pageable, String isDel, String title);
    Page<InfoBoard> findAllByIsDel(Pageable pageable, String isDel);

    Optional<InfoBoard> findByIdAndIsDel(long id, String isDel);
}
