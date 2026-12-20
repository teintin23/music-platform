package com.musicplatform.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Bảng follow (Rule 18: unfollow = xoá dòng). */
@Entity
@Table(name = "follow")
@IdClass(FollowId.class)
@Getter
@Setter
@NoArgsConstructor
public class Follow {

    @Id
    @Column(name = "user_id")
    private Integer userId;

    /** artist thuộc catalog → chỉ giữ id. */
    @Id
    @Column(name = "artist_id")
    private Integer artistId;

    @Column(name = "followed_time", nullable = false)
    private LocalDateTime followedTime;
}
