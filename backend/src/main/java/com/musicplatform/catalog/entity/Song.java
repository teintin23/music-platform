package com.musicplatform.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "song")
@Getter @Setter @NoArgsConstructor
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "song_id")
    private Integer id;

    /** null = single (Rule 6). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "album_id")
    private Album album;

    @Column(nullable = false)
    private String title;

    /** Giây, 15-30. */
    @Column(nullable = false)
    private Integer duration;

    @Column(name = "file_url", nullable = false)
    private String fileKey;

    @Column(name = "cover_url")
    private String coverKey;

    /** DB tự ghi now() lúc insert (Rule 10). */
    @Generated
    @JdbcTypeCode(SqlTypes.LOCAL_DATE_TIME)
    @Column(name = "uploaded_time", nullable = false, insertable = false, updatable = false)
    private LocalDateTime uploadedTime;

    @Column(name = "removed_by")
    private Integer removedBy;

    @JdbcTypeCode(SqlTypes.LOCAL_DATE_TIME)
    @Column(name = "removed_time")
    private LocalDateTime removedTime;
}
