package com.syncflow.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;

public class CardDto {

    @Getter
    public static class CreateRequest {
        @NotBlank
        @Size(max = 200)
        private String title;

        @NotBlank
        private String columnKey;  // "todo" | "doing" | "done" | "archive"
    }

    @Getter
    public static class UpdateRequest {
        @NotBlank
        @Size(max = 200)
        private String title;

        private String description;

        @Size(max = 100)
        private String assignee;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate startDate;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dueDate;

        private List<LabelRequest> labels;
}

    @Getter
    public static class MoveRequest {
        @NotBlank
        private String columnKey;   // 이동할 컬럼

        @NotNull
        private Integer position;   // 컬럼 내 순서
    }

    @Getter
    public static class LabelRequest {
        @NotBlank
        @Size(max = 50)
        private String text;

        @NotBlank
        @Size(max = 20)
        private String color;
    }

    @Getter
    public static class CardResponse {
        private final Long id;
        private final String title;
        private final String description;
        private final String assignee;
        private final LocalDate startDate;
        private final LocalDate dueDate;
        private final String columnKey;
        private final Integer position;
        private final List<LabelResponse> labels;
        private final LocalDateTime createdAt;

        public CardResponse(Long id, String title, String description,
                            String assignee, LocalDate startDate, LocalDate dueDate,
                            String columnKey, Integer position,
                            List<LabelResponse> labels, LocalDateTime createdAt) {
            this.id          = id;
            this.title       = title;
            this.description = description;
            this.assignee    = assignee;
            this.startDate   = startDate;
            this.dueDate     = dueDate;
            this.columnKey   = columnKey;
            this.position    = position;
            this.labels      = labels;
            this.createdAt   = createdAt;
        }
    }

    @Getter
    public static class LabelResponse {
        private final Long id;
        private final String text;
        private final String color;

        public LabelResponse(Long id, String text, String color) {
            this.id    = id;
            this.text  = text;
            this.color = color;
        }
    }
}