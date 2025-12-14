package com.soreyaru.backend.dto.requestdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserSyncRequestDto {

    @NotBlank
    @Size(max = 255)
    private String authProviderId;

    @Email
    @Size(max = 255)
    private String email;

    @Size(max = 50)
    private String displayName;
}
