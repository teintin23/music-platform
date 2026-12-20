package com.musicplatform.library.entity;

import java.io.Serializable;

public record LikedSongId(Integer userId, Integer songId) implements Serializable {
    public LikedSongId() {
        this(null, null);
    }
}
