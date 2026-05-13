package com.syncflow.api.repository;

import com.syncflow.api.domain.Board;
import com.syncflow.api.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {

    List<Board> findAllByOwnerOrderByCreatedAtDesc(User owner);

    @Query("SELECT b FROM Board b JOIN FETCH b.columns WHERE b.id = :id")
    Optional<Board> findByIdWithColumns(@Param("id") Long id);
}