package com.syncflow.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

public class BoardDto {

    @Getter
    public static class CreateRequest {
        @NotBlank
        @Size(max = 100)
        private String title;
    }

    @Getter
    public static class BoardResponse {
        private final Long id;
        private final String title;
        private final String ownerName;
        private final LocalDateTime createdAt;
        private final List<ColumnResponse> columns;

        public BoardResponse(Long id, String title, String ownerName,
                             LocalDateTime createdAt, List<ColumnResponse> columns) {
            this.id        = id;
            this.title     = title;
            this.ownerName = ownerName;
            this.createdAt = createdAt;
            this.columns   = columns;
        }
    }

    @Getter
    public static class ColumnResponse {
        private final Long id;
        private final String columnKey;
        private final String title;
        private final Integer position;

        public ColumnResponse(Long id, String columnKey, String title, Integer position) {
            this.id        = id;
            this.columnKey = columnKey;
            this.title     = title;
            this.position  = position;
        }
    }

    @Getter
    public static class BoardSummary {
        private final Long id;
        private final String title;
        private final String ownerName;
        private final LocalDateTime createdAt;
        private final int cardCount;

        public BoardSummary(Long id, String title, String ownerName,
                            LocalDateTime createdAt, int cardCount) {
            this.id        = id;
            this.title     = title;
            this.ownerName = ownerName;
            this.createdAt = createdAt;
            this.cardCount = cardCount;
        }
    }
}