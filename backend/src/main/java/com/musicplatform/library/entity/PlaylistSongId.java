package com.musicplatform.library.entity;

import java.io.Serializable;

public record PlaylistSongId(Integer playlistId, Integer songId) implements Serializable {
    public PlaylistSongId() {
        this(null, null);
    }
}
