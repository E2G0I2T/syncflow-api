package com.syncflow.api.service;

import com.syncflow.api.domain.Board;
import com.syncflow.api.domain.BoardColumn;
import com.syncflow.api.domain.User;
import com.syncflow.api.dto.BoardDto;
import com.syncflow.api.repository.BoardColumnRepository;
import com.syncflow.api.repository.BoardRepository;
import com.syncflow.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository       boardRepository;
    private final BoardColumnRepository boardColumnRepository;
    private final UserRepository        userRepository;

    // 기본 컬럼 4개 정의
    private static final String[][] DEFAULT_COLUMNS = {
        {"todo",    "할 일 📝",   "0"},
        {"doing",   "진행 중 🚀", "1"},
        {"done",    "완료 ✅",    "2"},
        {"archive", "보관함 📦",  "3"},
    };

    @Transactional
    public BoardDto.BoardResponse createBoard(String email,
                                              BoardDto.CreateRequest request) {
        User user = getUser(email);
        Board board = Board.builder()
                .title(request.getTitle())
                .owner(user)
                .build();
        boardRepository.save(board);

        // 기본 컬럼 자동 생성
        for (String[] col : DEFAULT_COLUMNS) {
            BoardColumn column = BoardColumn.builder()
                    .title(col[1])
                    .columnKey(col[0])
                    .position(Integer.parseInt(col[2]))
                    .board(board)
                    .build();
            boardColumnRepository.save(column);
            board.getColumns().add(column);
        }

        return toResponse(board);
    }

    @Transactional(readOnly = true)
    public List<BoardDto.BoardSummary> getMyBoards(String email) {
        User user = getUser(email);
        return boardRepository.findAllByOwnerOrderByCreatedAtDesc(user)
                .stream()
                .map(board -> {
                    int cardCount = board.getColumns().stream()
                            .mapToInt(col -> col.getCards().size())
                            .sum();
                    return new BoardDto.BoardSummary(
                            board.getId(),
                            board.getTitle(),
                            board.getOwner().getName(),
                            board.getCreatedAt(),
                            cardCount);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BoardDto.BoardResponse getBoard(String email, Long boardId) {
        Board board = boardRepository.findByIdWithColumns(boardId)
                .orElseThrow(() -> new IllegalArgumentException("보드를 찾을 수 없습니다."));
        checkOwner(board, email);
        return toResponse(board);
    }

    @Transactional
    public void deleteBoard(String email, Long boardId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new IllegalArgumentException("보드를 찾을 수 없습니다."));
        checkOwner(board, email);
        boardRepository.delete(board);
    }

    // ── 헬퍼 ────────────────────────────────────────────────────────────────

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }

    private void checkOwner(Board board, String email) {
        if (!board.getOwner().getEmail().equals(email)) {
            throw new AccessDeniedException("접근 권한이 없습니다.");
        }
    }

    private BoardDto.BoardResponse toResponse(Board board) {
        List<BoardDto.ColumnResponse> columns = board.getColumns().stream()
                .map(col -> new BoardDto.ColumnResponse(
                        col.getId(), col.getColumnKey(),
                        col.getTitle(), col.getPosition()))
                .collect(Collectors.toList());

        return new BoardDto.BoardResponse(
                board.getId(),
                board.getTitle(),
                board.getOwner().getName(),
                board.getCreatedAt(),
                columns);
    }
}