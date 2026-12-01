package kz.KEZ.FinanceTracker.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kz.KEZ.FinanceTracker.dto.TransactionDTO;
import kz.KEZ.FinanceTracker.dto.TransactionResponseDTO;
import kz.KEZ.FinanceTracker.exception.ResourceNotFoundException;
import kz.KEZ.FinanceTracker.models.User;
import kz.KEZ.FinanceTracker.repositories.UserRepository;
import kz.KEZ.FinanceTracker.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Транзакции", description = "Методы для работы с доходами и расходами")
public class TransactionController {

    private final TransactionService transactionService;
    private final UserRepository userRepository;

    @Operation(summary = "Создание транзакции")
    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(
            @RequestBody TransactionDTO transactionDTO) {
        User user = getCurrentUser();
        TransactionResponseDTO created = transactionService.createTransaction(user, transactionDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Получить все транзакции пользователя",
            description = "Возвращает список всех финансовых операций пользователя"
    )
    @GetMapping
    public ResponseEntity<Page<TransactionResponseDTO>> getUserTransactions(
            @PageableDefault(size = 20) Pageable pageable) {
        User user = getCurrentUser();
        return ResponseEntity.ok(transactionService.getUserTransactions(user, pageable));
    }

    @Operation(summary = "Последние транзакции", description = "Возвращает N последних операций для главного экрана")
    @GetMapping("/recent")
    public ResponseEntity<List<TransactionResponseDTO>> getRecentTransactions(
            @RequestParam(defaultValue = "5") int limit) {
        User user = getCurrentUser();
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return ResponseEntity.ok(transactionService.getRecent(user, safeLimit));
    }

    @Operation(summary = "Удаление транзакции")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        User user = getCurrentUser();
        transactionService.deleteTransaction(user, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Получение баланса по всем счетам")
    @GetMapping("/balance")
    public ResponseEntity<Map<String, BigDecimal>> getBalance() {
        User user = getCurrentUser();
        BigDecimal balance = transactionService.getBalance(user);
        return ResponseEntity.ok(Map.of("balance", balance));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: " + email));
    }
}
