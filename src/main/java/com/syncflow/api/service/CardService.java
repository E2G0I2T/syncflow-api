package com.syncflow.api.service;

import com.syncflow.api.domain.*;
import com.syncflow.api.dto.CardDto;
import com.syncflow.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository        cardRepository;
    private final BoardRepository       boardRepository;
    private final BoardColumnRepository boardColumnRepository;
    private final LabelRepository       labelRepository;
    private final UserRepository        userRepository;

    @Transactional
    public CardDto.CardResponse createCard(String email, Long boardId,
                                           CardDto.CreateRequest request) {
        Board board = getBoard(boardId, email);
        BoardColumn column = boardColumnRepository
                .findByBoardAndColumnKey(board, request.getColumnKey())
                .orElseThrow(() -> new IllegalArgumentException("컬럼을 찾을 수 없습니다."));

        int position = cardRepository.countByColumn(column);
        Card card = Card.builder()
                .title(request.getTitle())
                .position(position)
                .column(column)
                .build();
        cardRepository.save(card);
        return toResponse(card);
    }

    @Transactional(readOnly = true)
    public List<CardDto.CardResponse> getCards(String email, Long boardId) {
        getBoard(boardId, email); // 권한 확인
        return cardRepository.findAllByBoardIdWithLabels(boardId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CardDto.CardResponse updateCard(String email, Long cardId,
                                           CardDto.UpdateRequest request) {
        Card card = getCard(cardId, email);

        card.update(request.getTitle(), request.getDescription(),
                request.getAssignee(), request.getStartDate(), request.getDueDate());

        // 라벨 전체 교체
        labelRepository.deleteAllByCard(card);
        card.getLabels().clear();

        if (request.getLabels() != null) {
            request.getLabels().forEach(labelReq -> {
                Label label = Label.builder()
                        .text(labelReq.getText())
                        .color(labelReq.getColor())
                        .card(card)
                        .build();
                labelRepository.save(label);
                card.getLabels().add(label);
            });
        }
        return toResponse(card);
    }

    @Transactional
    public CardDto.CardResponse moveCard(String email, Long cardId,
                                         CardDto.MoveRequest request) {
        Card card = getCard(cardId, email);
        Board board = card.getColumn().getBoard();

        BoardColumn targetColumn = boardColumnRepository
                .findByBoardAndColumnKey(board, request.getColumnKey())
                .orElseThrow(() -> new IllegalArgumentException("컬럼을 찾을 수 없습니다."));

        card.moveToColumn(targetColumn, request.getPosition());
        return toResponse(card);
    }

    @Transactional
    public void deleteCard(String email, Long cardId) {
        Card card = getCard(cardId, email);
        cardRepository.delete(card);
    }

    // ── 헬퍼 ────────────────────────────────────────────────────────────────

    private Board getBoard(Long boardId, String email) {
        Board board = boardRepository.findByIdWithColumns(boardId)
                .orElseThrow(() -> new IllegalArgumentException("보드를 찾을 수 없습니다."));
        if (!board.getOwner().getEmail().equals(email)) {
            throw new AccessDeniedException("접근 권한이 없습니다.");
        }
        return board;
    }

    private Card getCard(Long cardId, String email) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("카드를 찾을 수 없습니다."));
        if (!card.getColumn().getBoard().getOwner().getEmail().equals(email)) {
            throw new AccessDeniedException("접근 권한이 없습니다.");
        }
        return card;
    }

    private CardDto.CardResponse toResponse(Card card) {
        List<CardDto.LabelResponse> labels = card.getLabels().stream()
                .map(l -> new CardDto.LabelResponse(l.getId(), l.getText(), l.getColor()))
                .collect(Collectors.toList());

        return new CardDto.CardResponse(
                card.getId(),
                card.getTitle(),
                card.getDescription(),
                card.getAssignee(),
                card.getStartDate(),
                card.getDueDate(),
                card.getColumn().getColumnKey(),
                card.getPosition(),
                labels,
                card.getCreatedAt());
    }
}