package com.musicplatform.user.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Một dòng của bảng app_user (database/init.sql §6.2.1). Owner: [Hoàng Anh].
 * Đọc / ghi bằng JDBC trong {@link com.musicplatform.user.repository.AppUserRepository}.
 */
@Getter
@Setter
@NoArgsConstructor
public class AppUser {

    private Integer userId;
    private String username;
    private String email;
    private String passwordHash;
    private String role;
    private LocalDateTime createdTime;
}
