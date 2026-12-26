package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Artist;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ArtistRepository extends JpaRepository<Artist, Integer> {

    boolean existsByIdAndRemovedByIsNull(int id);

    Optional<Artist> findByIdAndRemovedByIsNull(int id);

    List<Artist> findByIdInAndRemovedByIsNull(Collection<Integer> ids);

    @Query(value = "select a from Artist a where a.removedBy is null order by a.name, a.id",
            countQuery = "select count(a) from Artist a where a.removedBy is null")
    Page<Artist> findVisible(Pageable pageable);

    @Query("""
            select a from Artist a
            where a.removedBy is null and a.name ilike :contains escape '!'
            order by case when a.name ilike :startsWith escape '!' then 0 else 1 end, a.name, a.id
            """)
    List<Artist> search(String contains, String startsWith, Limit limit);

    /** Rule 4: hai request cùng lúc thì chỉ một request chèn được. Trả số dòng đã chèn (0 = đã có profile). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "insert into artist (artist_id, artist_name) values (:userId, :name) on conflict do nothing",
            nativeQuery = true)
    int insertIfAbsent(int userId, String name);

    // --- admin ---

    @Query(value = "select a from Artist a where a.name ilike :contains escape '!'" + AdminFilter.ALBUM_OR_ARTIST
            + "order by a.name, a.id",
            countQuery = "select count(a) from Artist a where a.name ilike :contains escape '!'"
                    + AdminFilter.ALBUM_OR_ARTIST)
    Page<Artist> findForAdmin(String contains, boolean withRemoved, boolean withActive, Pageable pageable);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "update artist set removed_by = :adminId "
            + "where artist_id = :id and removed_by is null", nativeQuery = true)
    void remove(int id, int adminId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Artist a set a.removedBy = null where a.id = :id")
    void restore(int id);
}
