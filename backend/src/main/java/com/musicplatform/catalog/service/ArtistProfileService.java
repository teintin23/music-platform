package com.musicplatform.catalog.service;

import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.entity.Artist;
import com.musicplatform.catalog.repository.ArtistRepository;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

/** Artist profile của chính mình (spec 2.1). Rules 1, 4. */
@Service
@RequiredArgsConstructor
public class ArtistProfileService {

    private final ArtistRepository artists;
    private final CatalogMapper mapper;
    private final MediaUploader media;
    private final TransactionTemplate tx;

    @Transactional
    public ArtistSummary create(CurrentUser user, String artistName) {
        if (user.isAdmin()) {
            throw new ApiException(ErrorCode.ADMIN_CANNOT_BE_ARTIST);                  // Rule 1
        }
        String name = Texts.require(artistName, Texts.ARTIST_NAME_MAX, "artistName");
        if (artists.insertIfAbsent(user.id(), name) == 0) {
            throw new ApiException(ErrorCode.ALREADY_ARTIST);                          // Rule 4
        }
        return get(user.id());
    }

    @Transactional(readOnly = true)
    public ArtistSummary get(int artistId) {
        return artists.findById(artistId).map(mapper::toSummary)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_AN_ARTIST));
    }

    /** artistName / avatar null = giữ nguyên. */
    public ArtistSummary update(int artistId, String artistName, MultipartFile avatar) {
        String name = artistName == null ? null : Texts.require(artistName, Texts.ARTIST_NAME_MAX, "artistName");
        media.checkImage(avatar, MediaUploader.MAX_AVATAR_BYTES, "avatar");

        String newKey = media.store("avatars", avatar);
        String oldKey;
        try {
            oldKey = tx.execute(status -> {
                Artist artist = artists.findById(artistId)
                        .orElseThrow(() -> new ApiException(ErrorCode.NOT_AN_ARTIST));
                String previous = artist.getAvatarKey();
                if (name != null) {
                    artist.setName(name);
                }
                if (newKey != null) {
                    artist.setAvatarKey(newKey);
                }
                return previous;
            });
        } catch (RuntimeException e) {
            media.discard(newKey);
            throw e;
        }
        if (newKey != null) {
            media.discard(oldKey);
        }
        return get(artistId);
    }
}
