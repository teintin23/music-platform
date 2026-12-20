package com.musicplatform.security;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
class CurrentUserProviderImpl implements CurrentUserProvider {

    private final ArtistStatusLookup artistStatus;

    CurrentUserProviderImpl(ArtistStatusLookup artistStatus) {
        this.artistStatus = artistStatus;
    }

    @Override
    public CurrentUser require() {
        return find().orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
    }

    @Override
    public Optional<CurrentUser> find() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken token)) {
            return Optional.empty();
        }
        Jwt jwt = token.getToken();
        return Optional.of(new CurrentUser(
                Integer.parseInt(jwt.getSubject()),
                jwt.getClaimAsString(JwtService.CLAIM_USERNAME),
                jwt.getClaimAsString(JwtService.CLAIM_ROLE)));
    }

    @Override
    public int requireArtist() {
        CurrentUser user = require();
        if (!artistStatus.isArtist(user.id())) {
            throw new ApiException(ErrorCode.NOT_AN_ARTIST);
        }
        return user.id();
    }

    @Override
    public void requireAdmin() {
        CurrentUser user = require();
        if (!user.isAdmin()) {
            throw new ApiException(ErrorCode.FORBIDDEN, "Admin access required");
        }
    }
}
