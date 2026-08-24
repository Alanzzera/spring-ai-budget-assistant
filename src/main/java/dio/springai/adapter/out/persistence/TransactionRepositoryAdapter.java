package dio.springai.adapter.out.persistence;

import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionFilter;
import dio.springai.domain.port.out.TransactionRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;

    public TransactionRepositoryAdapter(TransactionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        jpaRepository.save(toEntity(transaction));
        return transaction;
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Transaction> findAll(TransactionFilter filter) {
        return jpaRepository.findAll(TransactionSpecifications.from(filter))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private TransactionJpaEntity toEntity(Transaction transaction) {
        return new TransactionJpaEntity(
                transaction.id(), transaction.description(), transaction.amount(), transaction.type(),
                transaction.category(), transaction.occurredOn(), transaction.createdAt());
    }

    private Transaction toDomain(TransactionJpaEntity entity) {
        return Transaction.reconstruct(
                entity.getId(), entity.getDescription(), entity.getAmount(), entity.getType(),
                entity.getCategory(), entity.getOccurredOn(), entity.getCreatedAt());
    }
}
