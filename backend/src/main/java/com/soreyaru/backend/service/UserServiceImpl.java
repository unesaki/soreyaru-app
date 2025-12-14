package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.UserSyncRequestDto;
import com.soreyaru.backend.dto.requestdto.UserUpdateRequestDto;
import com.soreyaru.backend.dto.responsedto.UserMeResponseDto;
import com.soreyaru.backend.dto.responsedto.UserSyncResponseDto;
import com.soreyaru.backend.entity.UserEntity;
import com.soreyaru.backend.exception.ResourceNotFoundException;
import com.soreyaru.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserSyncResult syncUser(UserSyncRequestDto dto) {
        Optional<UserEntity> optionalUser = userRepository.findByAuthProviderId(dto.getAuthProviderId());

        boolean isCreated;
        UserEntity user;

        if (optionalUser.isPresent()) {
            // ユーザーが存在する場合：更新
            user = optionalUser.get();
            user.setDisplayName(dto.getDisplayName() != null ? dto.getDisplayName() : user.getDisplayName());
            user.setEmail(dto.getEmail() != null ? dto.getEmail() : user.getEmail());
            isCreated = false;
        } else {
            // ユーザーが存在しない場合：新規作成
            user = new UserEntity();
            user.setAuthProviderId(dto.getAuthProviderId());
            user.setDisplayName(dto.getDisplayName());
            user.setEmail(dto.getEmail());
            user.setCurrentPoints(0); // 初期ポイント
            isCreated = true;
        }

        UserEntity savedUser = userRepository.save(user);

        UserSyncResponseDto responseDto = UserSyncResponseDto.builder()
                .userId(savedUser.getUserId())
                .currentPoints(savedUser.getCurrentPoints())
                .build();

        return new UserSyncResult(responseDto, isCreated);
    }

    @Override
    @Transactional(readOnly = true)
    public UserMeResponseDto getUserDetail(UUID userId) {
        UserEntity user = findUserByIdOrThrow(userId);
        return buildUserMeResponseDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserMeResponseDto> getAllUsers(Pageable pageable) {
        Page<UserEntity> userPage = userRepository.findAllByDeletedAtIsNull(pageable);
        return userPage.map(this::buildUserMeResponseDto);
    }

    @Override
    public UserMeResponseDto updateProfile(UUID userId, UserUpdateRequestDto dto) {
        UserEntity user = findUserByIdOrThrow(userId);

        if (StringUtils.hasText(dto.getDisplayName())) {
            user.setDisplayName(dto.getDisplayName());
        }
        if (StringUtils.hasText(dto.getEmail())) {
            user.setEmail(dto.getEmail());
        }

        UserEntity updatedUser = userRepository.save(user);
        return buildUserMeResponseDto(updatedUser);
    }

    @Override
    public void deleteAccount(UUID userId) {
        // findByIdのOptionalを使い、ユーザーが存在する場合のみ処理を実行
        userRepository.findById(userId).ifPresent(user -> {
            user.setDeletedAt(Instant.now());
            userRepository.save(user);
        });
    }

    private UserEntity findUserByIdOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません。 userId: " + userId));
    }

    private UserMeResponseDto buildUserMeResponseDto(UserEntity user) {
        return UserMeResponseDto.builder()
                .userId(user.getUserId())
                .displayName(user.getDisplayName())
                .email(user.getEmail())
                .currentPoints(user.getCurrentPoints())
                .build();
    }
}
