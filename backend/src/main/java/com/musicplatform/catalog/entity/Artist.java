package com.musicplatform.catalog.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Một dòng của bảng artist. artist_id = user_id của chủ tài khoản (Rule 4). */
@Getter @Setter @NoArgsConstructor
public class Artist {

    private Integer id;
    private String name;
    /** Object key trong bucket, hoặc URL http(s) đầy đủ (dữ liệu demo). */
    private String avatarKey;
    /** Admin đã gỡ; null = chưa bị gỡ (Rule 28). */
    private Integer removedBy;
}
