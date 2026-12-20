package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface GenreRepository extends JpaRepository<Genre, Integer> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, int id);

    long countByIdIn(Collection<Integer> ids);

    /** Chỉ đếm bài listener nhìn thấy. */
    @Query("""
            select g.id as id, g.name as name,
                   (select count(sg) from SongGenre sg join sg.song s left join s.album al
                    where sg.genreId = g.id and""" + SongRepository.VISIBLE + """
                   ) as songCount
            from Genre g order by g.name
            """)
    List<GenreCount> findAllWithVisibleSongCount();

    /** Đếm mọi bài, kể cả đã gỡ. */
    @Query("""
            select g.id as id, g.name as name,
                   (select count(sg) from SongGenre sg where sg.genreId = g.id) as songCount
            from Genre g order by g.name
            """)
    List<GenreCount> findAllWithSongCount();
}
