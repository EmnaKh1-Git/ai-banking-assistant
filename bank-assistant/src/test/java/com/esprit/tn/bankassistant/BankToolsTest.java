package com.esprit.tn.bankassistant;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BankToolsTest {

    private final BankService bankService = mock(BankService.class);
    private final BankTools bankTools = new BankTools(bankService);

    @Test
    void delegatesBalanceLookupToBankService() {
        when(bankService.getSolde("C001")).thenReturn(12500.0);

        assertEquals(12500.0, bankTools.getSolde("C001"));
        verify(bankService).getSolde("C001");
    }

    @Test
    void delegatesPendingTransfersLookupToBankService() {
        List<BankService.Virement> transfers = List.of(
                new BankService.Virement("V1", "Fournisseur Alpha", 4000.0, "2026-10-25")
        );
        when(bankService.getVirementsEnAttente("C001")).thenReturn(transfers);

        assertEquals(transfers, bankTools.getVirementsEnAttente("C001"));
        verify(bankService).getVirementsEnAttente("C001");
    }

    @Test
    void delegatesLatestTransactionsLookupToBankService() {
        List<BankService.Transaction> transactions = List.of(
                new BankService.Transaction("T1", "Paiement carte", -20.0, "2026-10-24")
        );
        when(bankService.getDernieresTransactions("C001")).thenReturn(transactions);

        assertEquals(transactions, bankTools.getDernieresTransactions("C001"));
        verify(bankService).getDernieresTransactions("C001");
    }
}
