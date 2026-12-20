package com.musicplatform.playback.repository;

import com.musicplatform.playback.entity.Play;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;

@Repository
public interface PlayRepository extends JpaRepository<Play, Integer> {
    
    /**
     * Đếm số stream (second_listened >= 15) cho danh sách bài hát.
     * Rule 13: Chỉ tính là stream khi >= 15 giây.
     * 
     * Returns List<Object[]> where each row is [songId, count].
     * Build the Map in the service layer.
     */
    @Query("""
        SELECT p.songId, COUNT(p.id)
        FROM Play p
        WHERE p.songId IN :songIds AND p.secondListened >= 15
        GROUP BY p.songId
        """)
    List<Object[]> countStreamsBySongIds(Collection<Integer> songIds);
}