package com.syncflow.api.controller;

import com.syncflow.api.dto.CommentDto;
import com.syncflow.api.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards/{cardId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public ResponseEntity<List<CommentDto.CommentResponse>> getComments(
            @PathVariable Long cardId) {
        return ResponseEntity.ok(commentService.getComments(cardId));
    }

    @PostMapping
    public ResponseEntity<CommentDto.CommentResponse> createComment(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long cardId,
            @Valid @RequestBody CommentDto.CreateRequest request) {
        return ResponseEntity.ok(
                commentService.createComment(user.getUsername(), cardId, request));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentDto.CommentResponse> updateComment(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long commentId,
            @Valid @RequestBody CommentDto.UpdateRequest request) {
        return ResponseEntity.ok(
                commentService.updateComment(user.getUsername(), commentId, request));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long commentId) {
        commentService.deleteComment(user.getUsername(), commentId);
        return ResponseEntity.noContent().build();
    }
}