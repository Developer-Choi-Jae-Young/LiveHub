package org.example.livehub.repository;

import org.example.livehub.entity.Favorite;
import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {
    List<Favorite> findAllByStreamInfoAndIsDel(StreamInfo streamInfo, String isDel);

    Favorite findByStreamInfoAndUsersAndIsDel(StreamInfo streamInfo, Users users, String isDel);

    Favorite findByStreamInfoAndUsers(StreamInfo streamInfo, Users users);

    List<Favorite> findAllByUsersAndIsDel(Users users, String isDel);
}
