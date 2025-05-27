package org.example.livehub.repository;

import org.example.livehub.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findByUserId(String userId);

    Optional<Users> findByUserIdAndIsDel(String userId, String isDel);
    int countByStreamKey(String streamKey);

    Optional<Users> findByStreamKeyAndIsDel(String streamKey, String isDel);

    int countByUserId(String userId);
}
