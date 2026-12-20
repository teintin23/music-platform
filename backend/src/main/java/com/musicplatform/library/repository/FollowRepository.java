package com.musicplatform.library.repository;

import com.musicplatform.library.entity.Follow;
import com.musicplatform.library.entity.FollowId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FollowRepository extends JpaRepository<Follow, FollowId> {

    long countByArtistId(int artistId);

    List<Follow> findByUserIdOrderByFollowedTimeDescArtistIdDesc(int userId);
}
