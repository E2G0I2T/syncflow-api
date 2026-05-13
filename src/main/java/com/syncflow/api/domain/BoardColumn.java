package com.syncflow.api.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "board_columns")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BoardColumn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String title;

    // 컬럼 식별자 (todo / doing / done / archive)
    @Column(nullable = false, length = 20)
    private String columnKey;

    @Column(nullable = false)
    private Integer position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;

    @OneToMany(mappedBy = "column", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<Card> cards = new ArrayList<>();

    @Builder
    public BoardColumn(String title, String columnKey, Integer position, Board board) {
        this.title     = title;
        this.columnKey = columnKey;
        this.position  = position;
        this.board     = board;
    }
}