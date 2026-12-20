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

/** Credit của một artist trên một bài: đúng 1 main, còn lại featured (Rule 8, 9). */
@Entity
@Table(name = "song_artist")
@IdClass(SongArtistId.class)
@Getter @NoArgsConstructor
public class SongArtist {

    public static final String MAIN = "main";
    public static final String FEATURED = "featured";

    @Id
    @Column(name = "song_id")
    private Integer songId;

    @Id
    @Column(name = "artist_id")
    private Integer artistId;

    @Column(name = "credit_role", nullable = false)
    private String creditRole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", insertable = false, updatable = false)
    private Artist artist;

    public SongArtist(Integer songId, Integer artistId, String creditRole) {
        this.songId = songId;
        this.artistId = artistId;
        this.creditRole = creditRole;
    }
}
