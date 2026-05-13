package com.syncflow.api.repository;

import com.syncflow.api.domain.Board;
import com.syncflow.api.domain.BoardColumn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BoardColumnRepository extends JpaRepository<BoardColumn, Long> {

    Optional<BoardColumn> findByBoardAndColumnKey(Board board, String columnKey);
}