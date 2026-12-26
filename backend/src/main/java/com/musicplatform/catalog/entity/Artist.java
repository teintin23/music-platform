package com.musicplatform.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
}
