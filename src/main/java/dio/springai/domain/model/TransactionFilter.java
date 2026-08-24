package dio.springai.domain.model;

import java.time.LocalDate;

public record TransactionFilter(
        TransactionType type,
        String category,
        LocalDate from,
        LocalDate to
) {

    public static TransactionFilter all() {
        return new TransactionFilter(null, null, null, null);
    }
}
