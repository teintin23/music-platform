package com.musicplatform.security;

import java.util.Optional;

public interface CurrentUserProvider {
    CurrentUser require();
    Optional<CurrentUser> find();
    int requireArtist();
    void requireAdmin();
}
