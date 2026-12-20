package com.musicplatform.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/** artist_id = user_id của chủ tài khoản (Rule 4). */
@Entity
@Table(name = "artist")
@Getter @Setter @NoArgsConstructor
public class Artist {

    @Id
    @Column(name = "artist_id")
    private Integer id;

    @Column(name = "artist_name", nullable = false)
    private String name;

    /** Object key trong bucket, hoặc URL http(s) đầy đủ (dữ liệu demo). */
    @Column(name = "avatar_url")
    private String avatarKey;

    @Column(name = "removed_by")
    private Integer removedBy;

    // LOCAL_DATE_TIME: đọc đúng giờ trong DB, không bị hibernate.jdbc.time_zone=UTC dịch giờ.
    @JdbcTypeCode(SqlTypes.LOCAL_DATE_TIME)
    @Column(name = "removed_time")
    private LocalDateTime removedTime;
}
