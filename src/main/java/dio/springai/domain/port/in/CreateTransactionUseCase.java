package dio.springai.domain.port.in;

import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface CreateTransactionUseCase {

    Transaction create(Command command);

    record Command(
            String description,
            BigDecimal amount,
            TransactionType type,
            String category,
            LocalDate occurredOn) {
    }
}
