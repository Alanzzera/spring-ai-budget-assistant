package dio.springai.domain.model;

import java.math.BigDecimal;
import java.util.Map;

public record TransactionSummary(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        Map<String, BigDecimal> totalsByCategory
) {
}
