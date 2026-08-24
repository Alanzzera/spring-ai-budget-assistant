package dio.springai.adapter.out.persistence;

import dio.springai.domain.model.TransactionFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public final class TransactionSpecifications {

    private TransactionSpecifications() {
    }

    public static Specification<TransactionJpaEntity> from(TransactionFilter filter) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            if (filter.type() != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("type"), filter.type()));
            }
            if (filter.category() != null) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.equal(criteriaBuilder.lower(root.get("category")),
                                filter.category().toLowerCase()));
            }
            if (filter.from() != null) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.greaterThanOrEqualTo(root.get("occurredOn"), filter.from()));
            }
            if (filter.to() != null) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.lessThanOrEqualTo(root.get("occurredOn"), filter.to()));
            }
            return predicate;
        };
    }
}
