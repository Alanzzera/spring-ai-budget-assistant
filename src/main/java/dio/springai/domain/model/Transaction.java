package dio.springai.domain.model;

import dio.springai.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class Transaction {

    private final UUID id;
    private final String description;
    private final BigDecimal amount;
    private final TransactionType type;
    private final String category;
    private final LocalDate occurredOn;
    private final Instant createdAt;

    private Transaction(UUID id, String description, BigDecimal amount, TransactionType type,
                         String category, LocalDate occurredOn, Instant createdAt) {
        this.id = id;
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.occurredOn = occurredOn;
        this.createdAt = createdAt;
    }

    public static Transaction create(String description, BigDecimal amount, TransactionType type,
                                      String category, LocalDate occurredOn) {
        validate(description, amount, type, category, occurredOn);
        return new Transaction(UUID.randomUUID(), description.trim(), amount, type,
                category.trim(), occurredOn, Instant.now());
    }

    public static Transaction reconstruct(UUID id, String description, BigDecimal amount, TransactionType type,
                                           String category, LocalDate occurredOn, Instant createdAt) {
        validate(description, amount, type, category, occurredOn);
        return new Transaction(Objects.requireNonNull(id, "o id não pode ser nulo"), description, amount, type,
                category, occurredOn, createdAt);
    }

    private static void validate(String description, BigDecimal amount, TransactionType type,
                                   String category, LocalDate occurredOn) {
        if (description == null || description.isBlank()) {
            throw new InvalidTransactionException("A descrição não pode estar em branco");
        }
        if (category == null || category.isBlank()) {
            throw new InvalidTransactionException("A categoria não pode estar em branco");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("O valor deve ser maior que zero");
        }
        if (type == null) {
            throw new InvalidTransactionException("O tipo da transação é obrigatório");
        }
        if (occurredOn == null) {
            throw new InvalidTransactionException("A data da transação é obrigatória");
        }
        if (occurredOn.isAfter(LocalDate.now())) {
            throw new InvalidTransactionException("A data da transação não pode estar no futuro");
        }
    }

    public UUID id() {
        return id;
    }

    public String description() {
        return description;
    }

    public BigDecimal amount() {
        return amount;
    }

    public TransactionType type() {
        return type;
    }

    public String category() {
        return category;
    }

    public LocalDate occurredOn() {
        return occurredOn;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
