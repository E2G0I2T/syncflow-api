package com.syncflow.api.repository;

import com.syncflow.api.domain.BoardColumn;
import com.syncflow.api.domain.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {

    @Query("SELECT c FROM Card c LEFT JOIN FETCH c.labels " +
           "WHERE c.column.board.id = :boardId ORDER BY c.column.position, c.position")
    List<Card> findAllByBoardIdWithLabels(@Param("boardId") Long boardId);

    int countByColumn(BoardColumn column);
}