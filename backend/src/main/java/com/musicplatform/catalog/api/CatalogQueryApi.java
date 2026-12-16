package com.musicplatform.catalog.api;

import java.util.Optional;

public interface CatalogQueryApi {
    boolean isArtist(int userId);
    Optional<Integer> findDurationSec(int songId);
    // Các method khác có thể thêm sau khi Linh merge PR
}
