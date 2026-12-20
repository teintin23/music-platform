package com.musicplatform.catalog.dto;

import com.musicplatform.catalog.api.dto.AlbumSummary;
import com.musicplatform.catalog.api.dto.SongSummary;

import java.util.List;

public record ArtistDetail(int id, String name, String avatarUrl, long followerCount,
                           List<AlbumSummary> albums, List<SongSummary> singles, List<SongSummary> appearsOn) {
}
