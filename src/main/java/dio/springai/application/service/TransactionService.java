package dio.springai.application.service;

import dio.springai.domain.exception.TransactionNotFoundException;
import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionFilter;
import dio.springai.domain.model.TransactionSummary;
import dio.springai.domain.model.TransactionType;
import dio.springai.domain.port.in.CreateTransactionUseCase;
import dio.springai.domain.port.in.GetTransactionSummaryUseCase;
import dio.springai.domain.port.in.GetTransactionUseCase;
import dio.springai.domain.port.in.ListTransactionsUseCase;
import dio.springai.domain.port.out.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransactionService implements CreateTransactionUseCase, ListTransactionsUseCase,
        GetTransactionUseCase, GetTransactionSummaryUseCase {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public Transaction create(Command command) {
        Transaction transaction = Transaction.create(
                command.description(),
                command.amount(),
                command.type(),
                command.category(),
                command.occurredOn());
        return transactionRepository.save(transaction);
    }

    @Override
    public List<Transaction> list(TransactionFilter filter) {
        return transactionRepository.findAll(filter);
    }

    @Override
    public Transaction getById(UUID id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Override
    public TransactionSummary summarize(TransactionFilter filter) {
        List<Transaction> transactions = transactionRepository.findAll(filter);

        BigDecimal totalIncome = sumByType(transactions, TransactionType.INCOME);
        BigDecimal totalExpense = sumByType(transactions, TransactionType.EXPENSE);
        BigDecimal balance = totalIncome.subtract(totalExpense);

        Map<String, BigDecimal> totalsByCategory = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::category,
                        Collectors.reducing(BigDecimal.ZERO, this::signedAmount, BigDecimal::add)));

        return new TransactionSummary(totalIncome, totalExpense, balance, totalsByCategory);
    }

    private BigDecimal sumByType(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.type() == type)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal signedAmount(Transaction transaction) {
        return transaction.type() == TransactionType.EXPENSE
                ? transaction.amount().negate()
                : transaction.amount();
    }
}
