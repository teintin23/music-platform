package com.musicplatform.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Mỗi bài có ít nhất 1 genre (Rule 5). */
@Entity
@Table(name = "song_genre")
@IdClass(SongGenreId.class)
@Getter @NoArgsConstructor
public class SongGenre {

    @Id
    @Column(name = "song_id")
    private Integer songId;

    @Id
    @Column(name = "genre_id")
    private Integer genreId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id", insertable = false, updatable = false)
    private Song song;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genre_id", insertable = false, updatable = false)
    private Genre genre;

    public SongGenre(Integer songId, Integer genreId) {
        this.songId = songId;
        this.genreId = genreId;
    }
}
