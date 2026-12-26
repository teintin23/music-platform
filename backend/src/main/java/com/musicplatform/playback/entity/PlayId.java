package com.musicplatform.playback.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Khoá của quan hệ Plays (M:N Listener–Song). Một listener nghe lại cùng một bài nhiều lần
 * (Rule 14), nên started_time nằm trong khoá cùng hai khoá ngoại.
 */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PlayId implements Serializable {
    private Integer userId;
    private Integer songId;
    private LocalDateTime startedTime;
}
