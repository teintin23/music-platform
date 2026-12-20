package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.SongGenre;
import com.musicplatform.catalog.entity.SongGenreId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface SongGenreRepository extends JpaRepository<SongGenre, SongGenreId> {

    @Query("select sg from SongGenre sg join fetch sg.genre g where sg.songId in :songIds order by sg.songId, g.name")
    List<SongGenre> findWithGenre(Collection<Integer> songIds);

    boolean existsByGenreId(int genreId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("insert into SongGenre (songId, genreId) values (:songId, :genreId)")
    void insert(int songId, int genreId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from SongGenre sg where sg.songId = :songId")
    void deleteBySongId(int songId);
}
