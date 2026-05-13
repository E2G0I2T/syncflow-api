package com.syncflow.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

public class AuthDto {

    @Getter
    public static class SignupRequest {
        @Email
        @NotBlank
        private String email;

        @NotBlank
        @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
        private String password;

        @NotBlank
        @Size(max = 50)
        private String name;
    }

    @Getter
    public static class LoginRequest {
        @Email
        @NotBlank
        private String email;

        @NotBlank
        private String password;
    }

    @Getter
    public static class TokenResponse {
        private final String accessToken;
        private final String email;
        private final String name;

        public TokenResponse(String accessToken, String email, String name) {
            this.accessToken = accessToken;
            this.email       = email;
            this.name        = name;
        }
    }
}