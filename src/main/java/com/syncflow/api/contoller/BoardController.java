package com.syncflow.api.controller;

import com.syncflow.api.dto.BoardDto;
import com.syncflow.api.dto.CardDto;
import com.syncflow.api.service.BoardService;
import com.syncflow.api.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;
    private final CardService  cardService;

    @PostMapping
    public ResponseEntity<BoardDto.BoardResponse> createBoard(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody BoardDto.CreateRequest request) {
        return ResponseEntity.ok(boardService.createBoard(user.getUsername(), request));
    }

    @GetMapping
    public ResponseEntity<List<BoardDto.BoardSummary>> getMyBoards(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(boardService.getMyBoards(user.getUsername()));
    }

    @GetMapping("/{boardId}")
    public ResponseEntity<BoardDto.BoardResponse> getBoard(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long boardId) {
        return ResponseEntity.ok(boardService.getBoard(user.getUsername(), boardId));
    }

    @DeleteMapping("/{boardId}")
    public ResponseEntity<Void> deleteBoard(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long boardId) {
        boardService.deleteBoard(user.getUsername(), boardId);
        return ResponseEntity.noContent().build();
    }

    // ── 카드 API ────────────────────────────────────────────────────────────

    @PostMapping("/{boardId}/cards")
    public ResponseEntity<CardDto.CardResponse> createCard(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long boardId,
            @Valid @RequestBody CardDto.CreateRequest request) {
        return ResponseEntity.ok(cardService.createCard(user.getUsername(), boardId, request));
    }

    @GetMapping("/{boardId}/cards")
    public ResponseEntity<List<CardDto.CardResponse>> getCards(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long boardId) {
        return ResponseEntity.ok(cardService.getCards(user.getUsername(), boardId));
    }
}