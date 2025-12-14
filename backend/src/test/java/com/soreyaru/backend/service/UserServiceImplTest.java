package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.UserSyncRequestDto;
import com.soreyaru.backend.dto.requestdto.UserUpdateRequestDto;
import com.soreyaru.backend.dto.responsedto.UserMeResponseDto;
import com.soreyaru.backend.entity.UserEntity;
import com.soreyaru.backend.exception.ResourceNotFoundException;
import com.soreyaru.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserRepository userRepository;

    private UUID userId;
    private String authProviderId;
    private UserEntity userEntity;
    private UserSyncRequestDto syncRequestDto;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        authProviderId = "test-auth-id-123";

        userEntity = new UserEntity();
        userEntity.setUserId(userId);
        userEntity.setAuthProviderId(authProviderId);
        userEntity.setDisplayName("Test User");
        userEntity.setEmail("test@example.com");
        userEntity.setCurrentPoints(100);

        syncRequestDto = new UserSyncRequestDto();
        syncRequestDto.setAuthProviderId(authProviderId);
        syncRequestDto.setDisplayName("Updated Name");
        syncRequestDto.setEmail("updated@example.com");
    }

    @Nested
    @DisplayName("syncUserメソッドのテスト")
    class SyncUserTests {
        @Test
        @DisplayName("正常系（新規作成）: ユーザーが存在しない場合、新しいユーザーが作成される")
        void syncUser_createsNewUser_whenNotFound() {
            when(userRepository.findByAuthProviderId(authProviderId)).thenReturn(Optional.empty());
            when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
            UserService.UserSyncResult result = userService.syncUser(syncRequestDto);
            ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(captor.capture());
            assertThat(result.isCreated()).isTrue();
            assertThat(captor.getValue().getAuthProviderId()).isEqualTo(authProviderId);
        }

        @Test
        @DisplayName("正常系（更新）: ユーザーが存在する場合、情報が更新される")
        void syncUser_updatesExistingUser_whenFound() {
            when(userRepository.findByAuthProviderId(authProviderId)).thenReturn(Optional.of(userEntity));
            when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
            UserService.UserSyncResult result = userService.syncUser(syncRequestDto);
            ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(captor.capture());
            assertThat(result.isCreated()).isFalse();
            assertThat(captor.getValue().getDisplayName()).isEqualTo("Updated Name");
        }
    }

    @Nested
    @DisplayName("getUserDetailメソッドのテスト")
    class GetUserDetailTests {
        @Test
        @DisplayName("正常系: ユーザーが存在する場合、詳細情報DTOが返される")
        void getUserDetail_returnsDto_whenUserExists() {
            when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
            UserMeResponseDto result = userService.getUserDetail(userId);
            assertThat(result.getUserId()).isEqualTo(userId);
        }

        @Test
        @DisplayName("異常系: ユーザーが存在しない場合、ResourceNotFoundExceptionがスローされる")
        void getUserDetail_throwsException_whenUserNotFound() {
            when(userRepository.findById(userId)).thenReturn(Optional.empty());
            assertThrows(ResourceNotFoundException.class, () -> userService.getUserDetail(userId));
        }
    }

    @Nested
    @DisplayName("getAllUsersメソッドのテスト")
    class GetAllUsersTests {
        @Test
        @DisplayName("正常系: 論理削除されていないユーザーのページが返される")
        void getAllUsers_success() {
            Pageable pageable = Pageable.unpaged();
            Page<UserEntity> userPage = new PageImpl<>(List.of(userEntity));
            when(userRepository.findAllByDeletedAtIsNull(pageable)).thenReturn(userPage);
            Page<UserMeResponseDto> result = userService.getAllUsers(pageable);
            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().get(0).getUserId()).isEqualTo(userId);
        }
    }

    @Nested
    @DisplayName("updateProfileメソッドのテスト")
    class UpdateProfileTests {
        @Test
        @DisplayName("正常系: プロフィール情報が部分的に更新される")
        void updateProfile_success() {
            UserUpdateRequestDto updateDto = new UserUpdateRequestDto();
            updateDto.setDisplayName("New Display Name");
            when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
            when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));
            userService.updateProfile(userId, updateDto);
            ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(captor.capture());
            assertThat(captor.getValue().getDisplayName()).isEqualTo("New Display Name");
            assertThat(captor.getValue().getEmail()).isEqualTo("test@example.com"); // not changed
        }
    }

    @Nested
    @DisplayName("deleteAccountメソッドのテスト")
    class DeleteAccountTests {
        @Test
        @DisplayName("正常系: ユーザーが存在する場合、deletedAtが設定される")
        void deleteAccount_setsDeletedAt_whenUserExists() {
            when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
            userService.deleteAccount(userId);
            ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(captor.capture());
            assertThat(captor.getValue().getDeletedAt()).isNotNull();
        }

        @Test
        @DisplayName("正常系: ユーザーが存在しない場合、何も起こらず正常終了する")
        void deleteAccount_doesNothing_whenUserNotFound() {
            when(userRepository.findById(userId)).thenReturn(Optional.empty());
            userService.deleteAccount(userId);
            verify(userRepository, never()).save(any(UserEntity.class));
        }
    }
}