package br.com.nubank.capital_gains.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record TaxResult(
        @JsonProperty("tax") BigDecimal tax
) {
}
