package dio.springai.application.service;

import dio.springai.domain.exception.InvalidTransactionException;
import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionFilter;
import dio.springai.domain.model.TransactionType;
import dio.springai.domain.port.in.CreateTransactionUseCase;
import dio.springai.domain.port.out.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(transactionRepository);
    }

    @Test
    void shouldCreateAndPersistValidTransaction() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction transaction = transactionService.create(new CreateTransactionUseCase.Command(
                "Groceries", new BigDecimal("150.00"), TransactionType.EXPENSE, "food", LocalDate.now()));

        assertThat(transaction.description()).isEqualTo("Groceries");
        assertThat(transaction.type()).isEqualTo(TransactionType.EXPENSE);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldRejectTransactionWithNonPositiveAmount() {
        assertThatThrownBy(() -> transactionService.create(new CreateTransactionUseCase.Command(
                "Groceries", new BigDecimal("-10.00"), TransactionType.EXPENSE, "food", LocalDate.now())))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void shouldRejectTransactionWithFutureDate() {
        assertThatThrownBy(() -> transactionService.create(new CreateTransactionUseCase.Command(
                "Salary", new BigDecimal("100.00"), TransactionType.INCOME, "job", LocalDate.now().plusDays(1))))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void shouldSummarizeIncomeAndExpensesByCategory() {
        when(transactionRepository.findAll(any(TransactionFilter.class))).thenReturn(List.of(
                Transaction.create("Salary", new BigDecimal("3000.00"), TransactionType.INCOME, "job", LocalDate.now()),
                Transaction.create("Groceries", new BigDecimal("200.00"), TransactionType.EXPENSE, "food", LocalDate.now()),
                Transaction.create("Restaurant", new BigDecimal("50.00"), TransactionType.EXPENSE, "food", LocalDate.now())
        ));

        var summary = transactionService.summarize(TransactionFilter.all());

        assertThat(summary.totalIncome()).isEqualTo(new BigDecimal("3000.00"));
        assertThat(summary.totalExpense()).isEqualTo(new BigDecimal("250.00"));
        assertThat(summary.balance()).isEqualTo(new BigDecimal("2750.00"));
        assertThat(summary.totalsByCategory().get("food")).isEqualTo(new BigDecimal("-250.00"));
    }
}
