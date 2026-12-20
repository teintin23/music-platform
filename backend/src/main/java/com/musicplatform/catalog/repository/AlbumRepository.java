package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Album;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AlbumRepository extends JpaRepository<Album, Integer> {

    String SELECT = """
            select a as album,
                   (select count(s) from Song s where s.album = a and s.removedTime is null) as songCount
            from Album a join fetch a.artist ar
            """;
    /** Rule 28: album và artist sở hữu đều chưa bị gỡ. */
    String VISIBLE = " where a.removedTime is null and ar.removedTime is null ";

    @Query(SELECT + VISIBLE + "and a.id = :id")
    Optional<AlbumWithCount> findVisible(int id);

    /** Album không có cột thời gian tạo: id lớn hơn = mới hơn. */
    @Query(SELECT + VISIBLE + "and ar.id = :artistId order by a.id desc")
    List<AlbumWithCount> findVisibleByArtist(int artistId);

    @Query(SELECT + VISIBLE + """
            and a.title ilike :contains escape '!'
            order by case when a.title ilike :startsWith escape '!' then 0 else 1 end, a.title, a.id
            """)
    List<AlbumWithCount> search(String contains, String startsWith, Limit limit);

    // --- admin ---

    @Query(value = SELECT + " where a.title ilike :contains escape '!'" + AdminFilter.ALBUM_OR_ARTIST
            + "order by a.id desc",
            countQuery = "select count(a) from Album a where a.title ilike :contains escape '!'"
                    + AdminFilter.ALBUM_OR_ARTIST)
    Page<AlbumWithCount> findForAdmin(String contains, boolean withRemoved, boolean withActive, Pageable pageable);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "update album set removed_by = :adminId, removed_time = now() "
            + "where album_id = :id and removed_time is null", nativeQuery = true)
    void remove(int id, int adminId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Album a set a.removedBy = null, a.removedTime = null where a.id = :id")
    void restore(int id);
}
