package com.musicplatform.catalog.dto;

import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;

import java.util.List;

public record AlbumDetail(int id, String title, String coverUrl, ArtistSummary artist, int songCount,
                          List<SongSummary> songs) {
}
