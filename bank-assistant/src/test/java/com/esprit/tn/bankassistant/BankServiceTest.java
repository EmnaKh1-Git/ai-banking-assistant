package com.esprit.tn.bankassistant;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankServiceTest {

    private final BankService bankService = new BankService();

    @Test
    void returnsTheBalanceForKnownClient() {
        assertEquals(12500.0, bankService.getSolde("C001"));
    }

    @Test
    void returnsPendingTransfersForKnownClient() {
        List<BankService.Virement> transfers = bankService.getVirementsEnAttente("C002");

        assertEquals(1, transfers.size());
        assertEquals("Fournisseur Beta", transfers.get(0).beneficiaire());
    }

    @Test
    void returnsLatestTransactionsForKnownClient() {
        List<BankService.Transaction> transactions = bankService.getDernieresTransactions("C001");

        assertEquals(2, transactions.size());
        assertEquals("Virement reçu - Client Delta", transactions.get(0).libelle());
    }

    @Test
    void rejectsUnknownClient() {
        assertThrows(UnknownClientException.class, () -> bankService.getSolde("C999"));
    }

    @Test
    void normalizesClientIdSpacingAndCase() {
        assertEquals(12500.0, bankService.getSolde("  c001 "));
    }
}
