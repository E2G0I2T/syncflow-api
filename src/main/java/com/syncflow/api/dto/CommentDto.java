package com.syncflow.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

import java.time.LocalDateTime;

public class CommentDto {

    @Getter
    public static class CreateRequest {
        @NotBlank
        private String content;
    }

    @Getter
    public static class UpdateRequest {
        @NotBlank
        private String content;
    }

    @Getter
    public static class CommentResponse {
        private final Long id;
        private final String content;
        private final Long userId;
        private final String userName;
        private final LocalDateTime createdAt;

        public CommentResponse(Long id, String content,
                               Long userId, String userName,
                               LocalDateTime createdAt) {
            this.id        = id;
            this.content   = content;
            this.userId    = userId;
            this.userName  = userName;
            this.createdAt = createdAt;
        }
    }
}