package com.syncflow.api.service;

import com.syncflow.api.domain.Card;
import com.syncflow.api.domain.Comment;
import com.syncflow.api.domain.User;
import com.syncflow.api.dto.CommentDto;
import com.syncflow.api.repository.CardRepository;
import com.syncflow.api.repository.CommentRepository;
import com.syncflow.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final CardRepository    cardRepository;
    private final UserRepository    userRepository;

    @Transactional(readOnly = true)
    public List<CommentDto.CommentResponse> getComments(Long cardId) {
        return commentRepository.findAllByCardIdWithUser(cardId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CommentDto.CommentResponse createComment(String email, Long cardId,
                                                    CommentDto.CreateRequest request) {
        User user = getUser(email);
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("카드를 찾을 수 없습니다."));

        Comment comment = Comment.builder()
                .content(request.getContent())
                .card(card)
                .user(user)
                .build();
        commentRepository.save(comment);
        return toResponse(comment);
    }

    @Transactional
    public CommentDto.CommentResponse updateComment(String email, Long commentId,
                                                    CommentDto.UpdateRequest request) {
        Comment comment = getCommentWithAuth(email, commentId);
        comment.update(request.getContent());
        return toResponse(comment);
    }

    @Transactional
    public void deleteComment(String email, Long commentId) {
        Comment comment = getCommentWithAuth(email, commentId);
        commentRepository.delete(comment);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }

    private Comment getCommentWithAuth(String email, Long commentId) {
        Comment comment = commentRepository.findByIdWithUser(commentId)
                .orElseThrow(() -> new IllegalArgumentException("댓글을 찾을 수 없습니다."));
        if (!comment.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("접근 권한이 없습니다.");
        }
        return comment;
    }

    private CommentDto.CommentResponse toResponse(Comment comment) {
        return new CommentDto.CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getUser().getId(),
                comment.getUser().getName(),
                comment.getCreatedAt());
    }
}