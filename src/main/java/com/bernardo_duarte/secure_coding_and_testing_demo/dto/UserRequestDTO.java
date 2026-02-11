package com.bernardo_duarte.secure_coding_and_testing_demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRequestDTO {

    @NotBlank
    private String username;

    @NotBlank
    @Size(min = 6)
    private String password;
}
