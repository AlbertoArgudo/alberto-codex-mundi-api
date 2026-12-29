package com.alberto.codexmundi.dto;

import com.alberto.codexmundi.domain.UniverseRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddMemberRequest(
        @NotBlank
        @Email
        String email,

        @NotNull
        UniverseRole role
) {
}
