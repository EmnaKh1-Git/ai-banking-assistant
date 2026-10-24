package com.esprit.tn.bankassistant;

public class UnknownClientException extends RuntimeException {

    public UnknownClientException(String clientId) {
        super("ClientId inconnu : " + clientId);
    }
}
