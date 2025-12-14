package com.soreyaru.backend.dto.requestdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequestDto {

    @Size(max = 50)
    private String displayName;

    @Email
    @Size(max = 255)
    private String email;
}
