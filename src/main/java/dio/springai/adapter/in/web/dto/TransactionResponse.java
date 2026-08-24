package dio.springai.adapter.in.web.dto;

import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String description,
        BigDecimal amount,
        TransactionType type,
        String category,
        LocalDate occurredOn
) {

    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.id(), transaction.description(), transaction.amount(),
                transaction.type(), transaction.category(), transaction.occurredOn());
    }
}
