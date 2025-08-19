package br.com.nubank.capital_gains.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum OperationTypes {
    BUY("buy"),
    SELL("sell");

    @Getter
    private final String type;

    @JsonCreator
    public static OperationTypes fromString(String type) {
        for (OperationTypes operationType : OperationTypes.values()) {
            if (operationType.type.equalsIgnoreCase(type)) {
                return operationType;
            }
        }
        throw new IllegalArgumentException("Unknown operation type: " + type);
    }
}
