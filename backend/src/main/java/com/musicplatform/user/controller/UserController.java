package com.musicplatform.user.controller;

import com.musicplatform.security.CurrentUserProvider;
import com.musicplatform.user.dto.ChangePasswordRequest;
import com.musicplatform.user.dto.MeResponse;
import com.musicplatform.user.dto.UpdateMeRequest;
import com.musicplatform.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Contract: docs/api/user.md. */
@RestController
@RequestMapping("/api/users/me")
class UserController {

    private final UserService userService;
    private final CurrentUserProvider currentUser;

    UserController(UserService userService, CurrentUserProvider currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }

    @GetMapping
    MeResponse me() {
        return userService.me(currentUser.require().id());
    }

    @PatchMapping
    MeResponse update(@Valid @RequestBody UpdateMeRequest req) {
        return userService.update(currentUser.require().id(), req);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(currentUser.require().id(), req);
    }
}
