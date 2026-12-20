package com.musicplatform.catalog.controller;

import com.musicplatform.catalog.api.dto.AlbumSummary;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.dto.CreateArtistProfileRequest;
import com.musicplatform.catalog.dto.SongDetail;
import com.musicplatform.catalog.dto.SongUploadData;
import com.musicplatform.catalog.dto.StudioSong;
import com.musicplatform.catalog.dto.UpdateSongRequest;
import com.musicplatform.catalog.service.ArtistProfileService;
import com.musicplatform.catalog.service.StudioService;
import com.musicplatform.security.CurrentUserProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Artist workspace. artistId luôn lấy từ token. Contract: docs/api/catalog.md (Studio). */
@RestController
@RequestMapping("/api/studio")
@RequiredArgsConstructor
class StudioController {

    private final StudioService studio;
    private final ArtistProfileService profiles;
    private final CurrentUserProvider currentUser;

    @PostMapping("/profile")
    @ResponseStatus(HttpStatus.CREATED)
    ArtistSummary createProfile(@Valid @RequestBody CreateArtistProfileRequest req) {
        return profiles.create(currentUser.require(), req.artistName());
    }

    @GetMapping("/profile")
    ArtistSummary profile() {
        return profiles.get(currentUser.requireArtist());
    }

    @PatchMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ArtistSummary updateProfile(@RequestParam(required = false) String artistName,
                                @RequestPart(required = false) MultipartFile avatar) {
        return profiles.update(currentUser.requireArtist(), artistName, avatar);
    }

    @GetMapping("/songs")
    List<StudioSong> songs() {
        return studio.mySongs(currentUser.requireArtist());
    }

    @PostMapping(value = "/songs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    SongDetail uploadSong(@RequestPart MultipartFile file, @RequestPart(required = false) MultipartFile cover,
                          @Valid @RequestPart SongUploadData data) {
        return studio.upload(currentUser.requireArtist(), data, file, cover);
    }

    @PatchMapping("/songs/{id}")
    SongDetail updateSong(@PathVariable int id, @Valid @RequestBody UpdateSongRequest req) {
        return studio.updateSong(currentUser.requireArtist(), id, req);
    }

    @GetMapping("/albums")
    List<AlbumSummary> albums() {
        return studio.myAlbums(currentUser.requireArtist());
    }

    @PostMapping(value = "/albums", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    AlbumSummary createAlbum(@RequestParam String title, @RequestPart(required = false) MultipartFile cover) {
        return studio.createAlbum(currentUser.requireArtist(), title, cover);
    }

    @PatchMapping(value = "/albums/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    AlbumSummary updateAlbum(@PathVariable int id, @RequestParam(required = false) String title,
                             @RequestPart(required = false) MultipartFile cover) {
        return studio.updateAlbum(currentUser.requireArtist(), id, title, cover);
    }
}
