package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.SongArtist;
import com.musicplatform.catalog.entity.SongArtistId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface SongArtistRepository extends JpaRepository<SongArtist, SongArtistId> {

    /** Main đứng đầu (Rule 9). Bỏ featured artist đã bị gỡ (Rule 28); main luôn giữ vì admin cần thấy. */
    @Query("""
            select c from SongArtist c join fetch c.artist a
            where c.songId in :songIds and (c.creditRole = 'main' or a.removedTime is null)
            order by c.songId, case when c.creditRole = 'main' then 0 else 1 end, a.name, a.id
            """)
    List<SongArtist> findCredits(Collection<Integer> songIds);

    boolean existsBySongIdAndArtistIdAndCreditRole(int songId, int artistId, String creditRole);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("insert into SongArtist (songId, artistId, creditRole) values (:songId, :artistId, :creditRole)")
    void insert(int songId, int artistId, String creditRole);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from SongArtist c where c.songId = :songId and c.creditRole = 'featured'")
    void deleteFeatured(int songId);
}
