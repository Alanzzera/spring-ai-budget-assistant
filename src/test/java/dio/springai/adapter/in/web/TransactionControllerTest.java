package dio.springai.adapter.in.web;

import dio.springai.domain.model.Transaction;
import dio.springai.domain.model.TransactionType;
import dio.springai.domain.port.in.CreateTransactionUseCase;
import dio.springai.domain.port.in.GetTransactionSummaryUseCase;
import dio.springai.domain.port.in.GetTransactionUseCase;
import dio.springai.domain.port.in.ListTransactionsUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private CreateTransactionUseCase createTransactionUseCase;
        @MockitoBean
        private ListTransactionsUseCase listTransactionsUseCase;
        @MockitoBean
        private GetTransactionUseCase getTransactionUseCase;
        @MockitoBean
        private GetTransactionSummaryUseCase getTransactionSummaryUseCase;

        @Test
        void shouldCreateTransaction() throws Exception {
                Transaction transaction = Transaction.create(
                                "Groceries", new BigDecimal("150.00"), TransactionType.EXPENSE, "food",
                                LocalDate.now());
                when(createTransactionUseCase.create(any())).thenReturn(transaction);

                String requestBody = """
                                {"description":"Groceries","amount":150.00,"type":"EXPENSE","category":"food","occurredOn":"%s"}
                                """
                                .formatted(LocalDate.now());

                mockMvc.perform(post("/api/v1/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.description").value("Groceries"))
                                .andExpect(jsonPath("$.category").value("food"));
        }

        @Test
        void shouldRejectInvalidTransaction() throws Exception {
                String requestBody = """
                                {"description":"","amount":-10,"type":"EXPENSE","category":"food","occurredOn":"%s"}
                                """.formatted(LocalDate.now());

                mockMvc.perform(post("/api/v1/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isBadRequest());
        }
}
