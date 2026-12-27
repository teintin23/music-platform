package com.musicplatform.library.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Một dòng của bảng follow (Rule 18: unfollow = xoá dòng). */
@Getter
@Setter
@NoArgsConstructor
public class Follow {

    private Integer userId;
    /** artist thuộc catalog → chỉ giữ id. */
    private Integer artistId;
    private LocalDateTime followedTime;
}
