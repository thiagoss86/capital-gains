package br.com.nubank.capital_gains.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record Operation(
        @JsonProperty("operation") OperationTypes operation,
        @JsonProperty("unit-cost") BigDecimal unitCost,
        @JsonProperty("quantity") BigDecimal quantity
) {}
