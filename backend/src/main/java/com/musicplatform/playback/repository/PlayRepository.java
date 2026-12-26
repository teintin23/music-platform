package com.musicplatform.playback.repository;

import com.musicplatform.playback.entity.Play;
import com.musicplatform.playback.entity.PlayId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface PlayRepository extends JpaRepository<Play, PlayId> {
    
    /**
     * Đếm số stream (second_listened >= 15) cho danh sách bài hát.
     * Rule 13: Chỉ tính là stream khi >= 15 giây.
     * 
     * Returns List<Object[]> where each row is [songId, count].
     * Build the Map in the service layer.
     */
    @Query("""
        SELECT p.songId, COUNT(p)
        FROM Play p
        WHERE p.songId IN :songIds AND p.secondListened >= 15
        GROUP BY p.songId
        """)
    List<Object[]> countStreamsBySongIds(Collection<Integer> songIds);

    /**
     * Ghi một lượt nghe (Rule 14). Khoá là (user_id, song_id, started_time), nên client gửi lại
     * đúng lượt nghe đó (mạng chập chờn, bấm lại) thì không sinh dòng trùng.
     *
     * @return 1 nếu ghi mới, 0 nếu lượt nghe này đã được ghi
     */
    @Modifying
    @Query(value = """
        INSERT INTO play (user_id, song_id, started_time, second_listened)
        VALUES (:userId, :songId, :startedTime, :secondListened)
        ON CONFLICT DO NOTHING
        """, nativeQuery = true)
    int insertIgnoringDuplicate(int userId, int songId, LocalDateTime startedTime, int secondListened);
}
