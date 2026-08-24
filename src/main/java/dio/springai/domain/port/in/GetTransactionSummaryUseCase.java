package dio.springai.domain.port.in;

import dio.springai.domain.model.TransactionFilter;
import dio.springai.domain.model.TransactionSummary;

public interface GetTransactionSummaryUseCase {

    TransactionSummary summarize(TransactionFilter filter);
}
