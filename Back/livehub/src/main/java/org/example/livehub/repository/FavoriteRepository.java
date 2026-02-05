package org.example.livehub.repository;

import jakarta.persistence.LockModeType;
import org.example.livehub.entity.Favorite;
import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {
    /**
     * N+1 문제 해결을 위한 fetch join 사용
     * StreamInfo로 Favorite 조회 시 Users도 함께 로드
     */
    @Query("SELECT f FROM Favorite f JOIN FETCH f.users WHERE f.streamInfo = :streamInfo AND f.isDel = :isDel")
    List<Favorite> findAllByStreamInfoAndIsDelWithUsers(@Param("streamInfo") StreamInfo streamInfo, @Param("isDel") String isDel);

    Favorite findByStreamInfoAndUsersAndIsDel(StreamInfo streamInfo, Users users, String isDel);

    /**
     * 동시성 문제 해결을 위한 비관적 락
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Favorite f WHERE f.streamInfo = :streamInfo AND f.users = :users")
    Optional<Favorite> findByStreamInfoAndUsersWithLock(@Param("streamInfo") StreamInfo streamInfo, @Param("users") Users users);
}
