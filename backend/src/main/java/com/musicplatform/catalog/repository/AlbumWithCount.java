package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Album;

/** Album (kèm artist) và số bài chưa bị gỡ trong album. */
public interface AlbumWithCount {

    Album getAlbum();

    long getSongCount();
}
