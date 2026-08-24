package dio.springai.adapter.in.web;

import dio.springai.adapter.in.web.dto.CreateTransactionRequest;
import dio.springai.adapter.in.web.dto.TransactionResponse;
import dio.springai.adapter.in.web.dto.TransactionSummaryResponse;
import dio.springai.domain.model.TransactionFilter;
import dio.springai.domain.model.TransactionType;
import dio.springai.domain.port.in.CreateTransactionUseCase;
import dio.springai.domain.port.in.GetTransactionSummaryUseCase;
import dio.springai.domain.port.in.GetTransactionUseCase;
import dio.springai.domain.port.in.ListTransactionsUseCase;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final GetTransactionUseCase getTransactionUseCase;
    private final GetTransactionSummaryUseCase getTransactionSummaryUseCase;

    public TransactionController(CreateTransactionUseCase createTransactionUseCase,
            ListTransactionsUseCase listTransactionsUseCase,
            GetTransactionUseCase getTransactionUseCase,
            GetTransactionSummaryUseCase getTransactionSummaryUseCase) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.listTransactionsUseCase = listTransactionsUseCase;
        this.getTransactionUseCase = getTransactionUseCase;
        this.getTransactionSummaryUseCase = getTransactionSummaryUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody CreateTransactionRequest request) {
        var transaction = createTransactionUseCase.create(new CreateTransactionUseCase.Command(
                request.description(),
                request.amount(),
                request.type(),
                request.category(),
                request.occurredOn() != null ? request.occurredOn() : LocalDate.now()));
        return TransactionResponse.from(transaction);
    }

    @GetMapping
    public List<TransactionResponse> list(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return listTransactionsUseCase.list(new TransactionFilter(type, category, from, to))
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @GetMapping("/summary")
    public TransactionSummaryResponse summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return TransactionSummaryResponse.from(
                getTransactionSummaryUseCase.summarize(new TransactionFilter(null, null, from, to)));
    }

    @GetMapping("/{id}")
    public TransactionResponse getById(@PathVariable UUID id) {
        return TransactionResponse.from(getTransactionUseCase.getById(id));
    }
}
