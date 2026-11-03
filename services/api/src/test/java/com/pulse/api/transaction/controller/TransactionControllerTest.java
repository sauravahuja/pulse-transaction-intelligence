
package com.pulse.api.transaction.controller;

import com.pulse.api.transaction.domain.TransactionStatus;
import com.pulse.api.transaction.domain.TransactionType;
import com.pulse.api.transaction.entity.TransactionEntity;
import com.pulse.api.transaction.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @Test
    void getAllTransactions_shouldReturnPaginatedResponse() throws Exception {
        UUID accountId = UUID.randomUUID();
        TransactionEntity transaction = new TransactionEntity("TXN-10001", accountId, new BigDecimal("2500.00"), "INR", TransactionType.DEBIT);
        Page<TransactionEntity> transactionPage = new PageImpl<>(List.of(transaction), PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);

        when(transactionService.getAllTransactions(isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(transactionPage);

        mockMvc.perform(get("/api/v1/transactions").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].transactionReference").value("TXN-10001"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }


    @Test
    void getAllTransactions_shouldLimitMaximumPageSize() throws Exception {
        Page<TransactionEntity> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 100), 0);

        when(transactionService.getAllTransactions(isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/transactions").param("page", "0").param("size", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void getAllTransactions_shouldReturnEmptyPageWhenNoTransactionsExist() throws Exception {

        Page<TransactionEntity> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);

        when(transactionService.getAllTransactions(isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }


    @Test
    void getAllTransactions_shouldPassAccountIdToService() throws Exception {

        UUID accountId = UUID.randomUUID();

        Page<TransactionEntity> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);

        when(transactionService.getAllTransactions(eq(accountId), isNull(), isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/transactions").param("accountId", accountId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

        verify(transactionService).getAllTransactions(eq(accountId), isNull(), isNull(), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void getAllTransactions_shouldPassStatusToService() throws Exception {

        TransactionStatus status = TransactionStatus.FLAGGED;

        Page<TransactionEntity> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);

        when(transactionService.getAllTransactions(isNull(), eq(status), isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/transactions").param("status", status.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

        verify(transactionService).getAllTransactions(isNull(), eq(status), isNull(), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void getAllTransactions_shouldPassTransactionTypeToService() throws Exception {

        TransactionType transactionType = TransactionType.DEBIT;

        Page<TransactionEntity> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);

        when(transactionService.getAllTransactions(isNull(), isNull(), eq(transactionType), isNull(), isNull(), any(Pageable.class))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/transactions").param("type", transactionType.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

        verify(transactionService).getAllTransactions(isNull(), isNull(), eq(transactionType), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void getAllTransactions_shouldPassFromTimeToService() throws Exception {

        Instant time = Instant.now();

        Page<TransactionEntity> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);

        when(transactionService.getAllTransactions(isNull(), isNull(), isNull(), eq(time), isNull(), any(Pageable.class))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/transactions").param("from", String.valueOf(time)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

        verify(transactionService).getAllTransactions(isNull(), isNull(), isNull(), eq(time), isNull(), any(Pageable.class));
    }

}
