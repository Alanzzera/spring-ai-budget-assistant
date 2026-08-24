package dio.springai.domain.port.in;

import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionFilter;

import java.util.List;

public interface ListTransactionsUseCase {

    List<Transaction> list(TransactionFilter filter);
}
