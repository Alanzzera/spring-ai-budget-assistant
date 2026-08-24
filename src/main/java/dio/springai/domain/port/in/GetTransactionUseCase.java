package dio.springai.domain.port.in;

import dio.springai.domain.model.Transaction;

import java.util.UUID;

public interface GetTransactionUseCase {

    Transaction getById(UUID id);
}
