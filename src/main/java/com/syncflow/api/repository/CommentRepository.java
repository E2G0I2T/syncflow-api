package com.syncflow.api.repository;

import com.syncflow.api.domain.Card;
import com.syncflow.api.domain.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("SELECT c FROM Comment c JOIN FETCH c.user WHERE c.card.id = :cardId ORDER BY c.createdAt ASC")
    List<Comment> findAllByCardIdWithUser(@Param("cardId") Long cardId);

    @Query("SELECT c FROM Comment c JOIN FETCH c.user WHERE c.id = :id")
    Optional<Comment> findByIdWithUser(@Param("id") Long id);
}