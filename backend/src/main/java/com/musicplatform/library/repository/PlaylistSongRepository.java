package com.musicplatform.library.repository;

import com.musicplatform.library.entity.PlaylistSong;
import com.musicplatform.library.entity.PlaylistSongId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PlaylistSongRepository extends JpaRepository<PlaylistSong, PlaylistSongId> {

    List<PlaylistSong> findByPlaylistIdOrderByPositionAsc(int playlistId);

    List<PlaylistSong> findByPlaylistIdInOrderByPlaylistIdAscPositionAsc(Collection<Integer> playlistIds);

    boolean existsByPlaylistIdAndSongId(int playlistId, int songId);

    @Query("select coalesce(max(ps.position), 0) from PlaylistSong ps where ps.playlistId = :playlistId")
    int maxPosition(@Param("playlistId") int playlistId);

    /** Dồn các bài sau vị trí bị xoá lên 1 (unique position deferred nên không vướng giữa chừng). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update PlaylistSong ps set ps.position = ps.position - 1 "
            + "where ps.playlistId = :playlistId and ps.position > :position")
    void shiftUpAfter(@Param("playlistId") int playlistId, @Param("position") int position);
}
