package com.volunteer.system.dto;

import com.volunteer.system.common.enums.RoleType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {

    @NotBlank(message = "username is required")
    @Size(min = 4, max = 20, message = "username length must be 4-20")
    private String username;

    @NotBlank(message = "password is required")
    @Size(min = 6, max = 20, message = "password length must be 6-20")
    private String password;

    @NotBlank(message = "realName is required")
    private String realName;

    @NotBlank(message = "phone is required")
    private String phone;

    @Email(message = "email format is invalid")
    private String email;

    @NotNull(message = "role is required")
    private RoleType role;
}
