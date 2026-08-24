package dio.springai.adapter.in.web.dto;

import dio.springai.domain.model.TransactionSummary;

import java.math.BigDecimal;
import java.util.Map;

public record TransactionSummaryResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        Map<String, BigDecimal> totalsByCategory
) {

    public static TransactionSummaryResponse from(TransactionSummary summary) {
        return new TransactionSummaryResponse(
                summary.totalIncome(), summary.totalExpense(), summary.balance(), summary.totalsByCategory());
    }
}
