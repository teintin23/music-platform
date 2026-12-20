package com.musicplatform.library.repository;

import com.musicplatform.library.entity.Playlist;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlaylistRepository extends JpaRepository<Playlist, Integer> {

    List<Playlist> findByUserIdOrderByCreatedTimeDescPlaylistIdDesc(int userId);

    List<Playlist> findByUserIdAndPublicPlaylistTrueOrderByCreatedTimeDescPlaylistIdDesc(int userId);

    /** Khoá dòng playlist khi sửa danh sách bài, để 2 request thêm bài cùng lúc không trùng position. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Playlist p where p.playlistId = :id")
    Optional<Playlist> findForUpdate(@Param("id") int id);
}
