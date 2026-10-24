package com.esprit.tn.bankassistant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BankTools {

    private static final Logger log = LoggerFactory.getLogger(BankTools.class);

    private final BankService bankService;

    public BankTools(BankService bankService) {
        this.bankService = bankService;
    }

    @Tool(description = "Retourne le solde actuel du compte du client.")
    public double getSolde(@ToolParam(description = "Identifiant du client, par exemple C001") String clientId) {
        long start = System.nanoTime();
        try {
            return bankService.getSolde(clientId);
        }
        finally {
            log.info("Tool getSolde appelé avec clientId={} en {} ms",
                    clientId, elapsedMillis(start));
        }
    }

    @Tool(description = "Retourne les virements en attente du client.")
    public List<BankService.Virement> getVirementsEnAttente(
            @ToolParam(description = "Identifiant du client, par exemple C001") String clientId) {
        long start = System.nanoTime();
        try {
            return bankService.getVirementsEnAttente(clientId);
        }
        finally {
            log.info("Tool getVirementsEnAttente appelé avec clientId={} en {} ms",
                    clientId, elapsedMillis(start));
        }
    }

    @Tool(description = "Retourne les dernières transactions du client.")
    public List<BankService.Transaction> getDernieresTransactions(
            @ToolParam(description = "Identifiant du client, par exemple C001") String clientId) {
        long start = System.nanoTime();
        try {
            return bankService.getDernieresTransactions(clientId);
        }
        finally {
            log.info("Tool getDernieresTransactions appelé avec clientId={} en {} ms",
                    clientId, elapsedMillis(start));
        }
    }

    private long elapsedMillis(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }
}
