package com.musicplatform.catalog.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Field không gửi = giữ nguyên. Riêng albumId phân biệt "không gửi" với "gửi null" (bỏ khỏi album,
 * thành single — Rule 6), nên đây là class có setter thay vì record.
 */
@Getter
@Setter
public class UpdateSongRequest {

    @Size(max = 150)
    private String title;
    private List<Integer> genreIds;
    private Integer albumId;
    private List<Integer> featuredArtistIds;

    @JsonIgnore
    @Setter(AccessLevel.NONE)
    private boolean albumIdSent;

    public void setAlbumId(Integer albumId) {
        this.albumId = albumId;
        this.albumIdSent = true;
    }
}
