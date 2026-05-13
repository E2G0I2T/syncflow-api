package com.syncflow.api.controller;

import com.syncflow.api.dto.CardDto;
import com.syncflow.api.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PutMapping("/{cardId}")
    public ResponseEntity<CardDto.CardResponse> updateCard(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long cardId,
            @Valid @RequestBody CardDto.UpdateRequest request) {
        return ResponseEntity.ok(cardService.updateCard(user.getUsername(), cardId, request));
    }

    @PatchMapping("/{cardId}/move")
    public ResponseEntity<CardDto.CardResponse> moveCard(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long cardId,
            @Valid @RequestBody CardDto.MoveRequest request) {
        return ResponseEntity.ok(cardService.moveCard(user.getUsername(), cardId, request));
    }

    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long cardId) {
        cardService.deleteCard(user.getUsername(), cardId);
        return ResponseEntity.noContent().build();
    }
}