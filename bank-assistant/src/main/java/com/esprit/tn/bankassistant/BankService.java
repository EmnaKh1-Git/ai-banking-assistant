package com.esprit.tn.bankassistant;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BankService {

    public record Virement(String id, String beneficiaire, double montant, String date) {}

    public record Transaction(String id, String libelle, double montant, String date) {}

    private final Map<String, Double> soldes = Map.of(
            "C001", 12500.0,
            "C002", 800.0
    );

    private final Map<String, List<Virement>> virementsEnAttente = Map.of(
            "C001", List.of(
                    new Virement("V1", "Fournisseur Alpha", 4000.0, "2026-10-25"),
                    new Virement("V2", "Loyer bureau", 2500.0, "2026-10-28")
            ),
            "C002", List.of(
                    new Virement("V3", "Fournisseur Beta", 1500.0, "2026-10-26")
            )
    );

    private final Map<String, List<Transaction>> dernieresTransactions = Map.of(
            "C001", List.of(
                    new Transaction("T1", "Virement reçu - Client Delta", 3200.0, "2026-10-22"),
                    new Transaction("T2", "Paiement carte - Fournitures", -185.50, "2026-10-21")
            ),
            "C002", List.of(
                    new Transaction("T3", "Prélèvement - Télécom", -89.99, "2026-10-23"),
                    new Transaction("T4", "Virement reçu - Client Gamma", 950.0, "2026-10-20")
            )
    );

    public boolean clientExists(String clientId) {
        return clientId != null && soldes.containsKey(clientId.trim().toUpperCase());
    }

    public void requireKnownClient(String clientId) {
        if (!clientExists(clientId)) {
            throw new UnknownClientException(clientId == null ? "" : clientId);
        }
    }

    public double getSolde(String clientId) {
        requireKnownClient(clientId);
        return soldes.get(normalizeClientId(clientId));
    }

    public List<Virement> getVirementsEnAttente(String clientId) {
        requireKnownClient(clientId);
        return virementsEnAttente.get(normalizeClientId(clientId));
    }

    public List<Transaction> getDernieresTransactions(String clientId) {
        requireKnownClient(clientId);
        return dernieresTransactions.get(normalizeClientId(clientId));
    }

    private String normalizeClientId(String clientId) {
        return clientId.trim().toUpperCase();
    }
}
