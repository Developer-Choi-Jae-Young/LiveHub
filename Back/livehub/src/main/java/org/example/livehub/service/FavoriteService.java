package org.example.livehub.service;

import lombok.RequiredArgsConstructor;
import org.example.livehub.entity.Favorite;
import org.example.livehub.entity.StreamInfo;
import org.example.livehub.entity.Users;
import org.example.livehub.repository.FavoriteRepository;
import org.example.livehub.repository.StreamInfoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final UserDetailsServiceImpl userDetailsService;
    private final StreamInfoRepository streamInfoRepository;

    public List<Users> selectByStreamInfo(StreamInfo streamInfo) {
        List<Favorite> favoriteList = favoriteRepository.findAllByStreamInfoAndIsDel(streamInfo, "N");
        return favoriteList.stream().map(favorite -> favorite.getUsers()).distinct().toList();
    }

    @Transactional
    public Boolean setFollow(int streamId, String userId) {
        boolean returnValue = false;
        StreamInfo streamInfoEntity = streamInfoRepository.findById(streamId).orElseThrow(() -> new RuntimeException("Not Found StreamInfo"));
        Users userEntity = userDetailsService.findByUserId(userId);

        Favorite favoriteEntity = favoriteRepository.findByStreamInfoAndUsers(streamInfoEntity, userEntity);

        if(favoriteEntity != null) {
            favoriteEntity.setIsDel(favoriteEntity.getIsDel().equals("N") ? "Y" : "N");
            returnValue = true;
        } else {
            if(favoriteRepository.save(Favorite.builder()
                    .users(userEntity)
                    .isDel("N")
                    .streamInfo(streamInfoEntity)
                    .build()) != null) {
                returnValue = true;
            }
        }

        return returnValue;
    }

    public String isFollow(int streamId, String userId) {
        String returnValue = "N";

        StreamInfo streamInfoEntity = streamInfoRepository.findById(streamId).orElseThrow(() -> new RuntimeException("Not Found StreamInfo"));
        Users userEntity = userDetailsService.findByUserId(userId);

        Favorite favoriteEntity = favoriteRepository.findByStreamInfoAndUsersAndIsDel(streamInfoEntity, userEntity, "N");

        if(favoriteEntity != null) {
            returnValue = "Y";
        }

        return returnValue;
    }
}
