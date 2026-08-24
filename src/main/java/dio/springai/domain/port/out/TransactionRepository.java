package dio.springai.domain.port.out;

import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionFilter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

    Optional<Transaction> findById(UUID id);

    List<Transaction> findAll(TransactionFilter filter);
}
