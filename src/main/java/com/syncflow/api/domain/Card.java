package com.syncflow.api.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cards")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    // 리치 텍스트 HTML
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String assignee;

    private LocalDate startDate;
    private LocalDate dueDate;

    @Column(nullable = false)
    private Integer position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "column_id", nullable = false)
    private BoardColumn column;

    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Label> labels = new ArrayList<>();

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public Card(String title, String description, String assignee,
                LocalDate startDate, LocalDate dueDate,
                Integer position, BoardColumn column) {
        this.title       = title;
        this.description = description;
        this.assignee    = assignee;
        this.startDate   = startDate;
        this.dueDate     = dueDate;
        this.position    = position;
        this.column      = column;
    }

    public void update(String title, String description, String assignee,
                       LocalDate startDate, LocalDate dueDate) {
        this.title       = title;
        this.description = description;
        this.assignee    = assignee;
        this.startDate   = startDate;
        this.dueDate     = dueDate;
    }

    public void moveToColumn(BoardColumn newColumn, Integer newPosition) {
        this.column   = newColumn;
        this.position = newPosition;
    }
}