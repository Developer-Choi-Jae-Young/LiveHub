package org.example.livehub.repository;

import jakarta.persistence.LockModeType;
import org.example.livehub.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findByUserId(String userId);

    Optional<Users> findByUserIdAndIsDel(String userId, String isDel);
    int countByStreamKey(String streamKey);

    Optional<Users> findByStreamKeyAndIsDel(String streamKey, String isDel);

    int countByUserId(String userId);
    
    // 동시성 문제 해결을 위한 비관적 락 (Pessimistic Write Lock)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Users u WHERE u.streamKey = :streamKey AND u.isDel = :isDel")
    Optional<Users> findByStreamKeyAndIsDelWithLock(@Param("streamKey") String streamKey, @Param("isDel") String isDel);
}
