package com.musicplatform.library.entity;

import java.io.Serializable;

public record FollowId(Integer userId, Integer artistId) implements Serializable {
    public FollowId() {
        this(null, null);
    }
}
