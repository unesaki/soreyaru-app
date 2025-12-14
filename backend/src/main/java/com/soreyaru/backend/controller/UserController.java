package com.soreyaru.backend.controller;

import com.soreyaru.backend.dto.requestdto.UserSyncRequestDto;
import com.soreyaru.backend.dto.requestdto.UserUpdateRequestDto;
import com.soreyaru.backend.dto.responsedto.UserMeResponseDto;
import com.soreyaru.backend.dto.responsedto.UserSyncResponseDto;
import com.soreyaru.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<Page<UserMeResponseDto>> getAllUsers(Pageable pageable) {
        Page<UserMeResponseDto> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @PostMapping("/sync")
    public ResponseEntity<UserSyncResponseDto> syncUser(@RequestBody @Validated UserSyncRequestDto requestDto) {
        UserService.UserSyncResult result = userService.syncUser(requestDto);

        if (result.isCreated()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(result.getDto());
        } else {
            return ResponseEntity.ok(result.getDto());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<UserMeResponseDto> getMe(Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        UserMeResponseDto responseDto = userService.getUserDetail(userId);
        return ResponseEntity.ok(responseDto);
    }

    @PatchMapping("/me")
    public ResponseEntity<UserMeResponseDto> updateProfile(@RequestBody @Validated UserUpdateRequestDto requestDto, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        UserMeResponseDto responseDto = userService.updateProfile(userId, requestDto);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteAccount(Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        userService.deleteAccount(userId);
        return ResponseEntity.noContent().build();
    }
}
