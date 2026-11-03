package com.pulse.api.transaction.service;

import com.pulse.api.common.exception.DuplicateTransactionException;
import com.pulse.api.common.exception.TransactionNotFoundException;
import com.pulse.api.transaction.domain.TransactionType;
import com.pulse.api.transaction.entity.TransactionEntity;
import com.pulse.api.transaction.repository.TransactionRepository;
import com.pulse.api.transaction.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private UUID transactionId;

    @BeforeEach
    void setup() {
        transactionId = UUID.randomUUID();
    }

    @Test
    void getTransactionById_shouldReturnTransaction_whenTransactionExist() {

        TransactionEntity transaction = org.mockito.Mockito.mock(TransactionEntity.class);

        when(transactionRepository.findById(transactionId)).thenReturn(Optional.of(transaction));

        TransactionEntity result = transactionService.getTransactionById(transactionId);

        assertSame(transaction, result);

        verify(transactionRepository).findById(transactionId);
    }

    @Test
    void getTransactionById_shouldThrowException_whenTransactionDoesNotExist() {

        when(transactionRepository.findById(transactionId)).thenReturn(Optional.empty());

        TransactionNotFoundException transactionNotFoundException = assertThrows(TransactionNotFoundException.class, () -> transactionService.getTransactionById(transactionId));

        assertEquals("Transaction not found with id: " + transactionId, transactionNotFoundException.getMessage());

        verify(transactionRepository).findById(transactionId);
    }

    @Test
    void createTransaction_shouldSaveTransaction_whenInputIsValid() {
        UUID accountId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("2500.0000");

        when(transactionRepository.existsByTransactionReference("TXN-20001")).thenReturn(false);
        when(transactionRepository.save(any(TransactionEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionEntity result = transactionService.createTransaction(" TXN-20001 ", accountId, amount, " inr ", TransactionType.DEBIT);

        assertEquals("TXN-20001", result.getTransactionReference());
        assertEquals(accountId, result.getAccountId());
        assertEquals(amount, result.getAmount());
        assertEquals("INR", result.getCurrency());
        assertEquals(TransactionType.DEBIT, result.getTransactionType());

        verify(transactionRepository).existsByTransactionReference("TXN-20001");
        verify(transactionRepository).save(any(TransactionEntity.class));
    }

    @Test
    void createTransaction_shouldThrowException_whenReferenceAlreadyExists() {
        UUID accountId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("2500.0000");

        when(transactionRepository.existsByTransactionReference("TXN-20001")).thenReturn(true);

        assertThrows(DuplicateTransactionException.class, () -> transactionService.createTransaction(
                "TXN-20001",
                accountId,
                new BigDecimal("2500.00"),
                "INR",
                TransactionType.DEBIT
        ));

        verify(transactionRepository).existsByTransactionReference("TXN-20001");
        verify(transactionRepository, never()).save(any(TransactionEntity.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            " ",
            "US",
            "USDT",
            "12A"
    })
    void createTransaction_shouldRejectInvalidCurrency(String currency) {
        UUID accountId = UUID.randomUUID();

        when(transactionRepository.existsByTransactionReference("TXN-30001")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> transactionService.createTransaction("TXN-30001", accountId, new BigDecimal("1000.00"), currency, TransactionType.DEBIT));

        verify(transactionRepository, never()).save(any(TransactionEntity.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0",
            "-1",
            "-100.50"
    })
    void createTransaction_shouldRejectInvalidAmount(String amount) {
        UUID accountId = UUID.randomUUID();

        when(transactionRepository.existsByTransactionReference("TXN-30002")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> transactionService.createTransaction("TXN-30002", accountId, new BigDecimal(amount), "INR", TransactionType.DEBIT));

        verify(transactionRepository, never()).save(any(TransactionEntity.class));
    }

    @Test
    void getTransactionByReference_shouldReturnTransaction_whenReferenceExists() {
        String reference = "TXN-10001";
        TransactionEntity transaction = org.mockito.Mockito.mock(TransactionEntity.class);
        when(transactionRepository.findByTransactionReference(reference)).thenReturn(Optional.of(transaction));
        TransactionEntity result = transactionService.getTransactionByReference(reference);
        assertSame(transaction, result);
        verify(transactionRepository).findByTransactionReference(reference);
    }

    @Test
    void getTransactionByReference_shouldThrowException_whenReferenceDoesNotExist() {
        String reference = "TXN-99999";
        when(transactionRepository.findByTransactionReference(reference)).thenReturn(Optional.empty());
        TransactionNotFoundException exception = assertThrows(TransactionNotFoundException.class, () -> transactionService.getTransactionByReference(reference));
        assertEquals("Transaction not found with reference: " + reference, exception.getMessage());
        verify(transactionRepository).findByTransactionReference(reference);
    }

}
