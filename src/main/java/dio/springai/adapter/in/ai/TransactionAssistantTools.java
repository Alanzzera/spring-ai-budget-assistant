package dio.springai.adapter.in.ai;

import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionFilter;
import dio.springai.domain.model.TransactionSummary;
import dio.springai.domain.model.TransactionType;
import dio.springai.domain.port.in.CreateTransactionUseCase;
import dio.springai.domain.port.in.GetTransactionSummaryUseCase;
import dio.springai.domain.port.in.ListTransactionsUseCase;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Component
public class TransactionAssistantTools {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final GetTransactionSummaryUseCase getTransactionSummaryUseCase;

    public TransactionAssistantTools(CreateTransactionUseCase createTransactionUseCase,
            ListTransactionsUseCase listTransactionsUseCase,
            GetTransactionSummaryUseCase getTransactionSummaryUseCase) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.listTransactionsUseCase = listTransactionsUseCase;
        this.getTransactionSummaryUseCase = getTransactionSummaryUseCase;
    }

    @Tool(description = "Registra uma nova receita ou despesa no orçamento do usuário")
    public String registerTransaction(
            @ToolParam(description = "Descrição curta da transação, ex: 'mercado' ou 'salário'") String description,
            @ToolParam(description = "Valor positivo da transação em reais (BRL)") double amount,
            @ToolParam(description = "INCOME para dinheiro recebido ou EXPENSE para dinheiro gasto") String type,
            @ToolParam(description = "Categoria da transação, ex: 'alimentação', 'salário', 'transporte'") String category,
            @ToolParam(description = "Data em que a transação ocorreu, formato ISO-8601 (yyyy-MM-dd). Omita para usar hoje", required = false) String occurredOn) {
        try {
            TransactionType transactionType = TransactionType.valueOf(type.trim().toUpperCase());
            LocalDate date = parseDateOrToday(occurredOn);

            Transaction transaction = createTransactionUseCase.create(new CreateTransactionUseCase.Command(
                    description, BigDecimal.valueOf(amount), transactionType, category, date));

            return "Transação registrada: %s de %.2f na categoria '%s' em %s".formatted(
                    transactionType, transaction.amount(), transaction.category(), transaction.occurredOn());
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return "Não foi possível registrar a transação: " + e.getMessage();
        }
    }

    @Tool(description = "Lista as transações, opcionalmente filtradas por tipo, categoria e período")
    public List<TransactionView> listTransactions(
            @ToolParam(description = "Filtra por INCOME (receita) ou EXPENSE (despesa)", required = false) String type,
            @ToolParam(description = "Filtra por categoria", required = false) String category,
            @ToolParam(description = "Data inicial (inclusive), formato ISO-8601", required = false) String from,
            @ToolParam(description = "Data final (inclusive), formato ISO-8601", required = false) String to) {

        TransactionFilter filter = new TransactionFilter(parseType(type), blankToNull(category),
                parseDate(from), parseDate(to));

        return listTransactionsUseCase.list(filter).stream()
                .map(TransactionView::from)
                .toList();
    }

    @Tool(description = "Retorna um resumo financeiro com total de receitas, total de despesas, saldo "
            + "e totais por categoria, opcionalmente filtrado por período")
    public TransactionSummary getFinancialSummary(
            @ToolParam(description = "Data inicial (inclusive), formato ISO-8601", required = false) String from,
            @ToolParam(description = "Data final (inclusive), formato ISO-8601", required = false) String to) {

        TransactionFilter filter = new TransactionFilter(null, null, parseDate(from), parseDate(to));
        return getTransactionSummaryUseCase.summarize(filter);
    }

    private LocalDate parseDateOrToday(String date) {
        return (date == null || date.isBlank()) ? LocalDate.now() : LocalDate.parse(date.trim());
    }

    private TransactionType parseType(String type) {
        return (type == null || type.isBlank()) ? null : TransactionType.valueOf(type.trim().toUpperCase());
    }

    private LocalDate parseDate(String date) {
        return (date == null || date.isBlank()) ? null : LocalDate.parse(date.trim());
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    public record TransactionView(String description, double amount, String type, String category,
            String occurredOn) {

        static TransactionView from(Transaction transaction) {
            return new TransactionView(
                    transaction.description(),
                    transaction.amount().doubleValue(),
                    transaction.type().name(),
                    transaction.category(),
                    transaction.occurredOn().toString());
        }
    }
}
