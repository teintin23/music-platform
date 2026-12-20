package com.musicplatform.library.repository;

import com.musicplatform.library.entity.LikedSong;
import com.musicplatform.library.entity.LikedSongId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface LikedSongRepository extends JpaRepository<LikedSong, LikedSongId> {

    List<LikedSong> findByUserIdOrderByLikedTimeDescSongIdDesc(int userId);

    @Query("select l.songId from LikedSong l where l.userId = :userId and l.songId in :songIds")
    List<Integer> findLikedSongIds(@Param("userId") int userId, @Param("songIds") Collection<Integer> songIds);
}
