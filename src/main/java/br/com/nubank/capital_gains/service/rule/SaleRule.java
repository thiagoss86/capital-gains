package br.com.nubank.capital_gains.service.rule;

import br.com.nubank.capital_gains.service.context.SaleContext;

import java.math.BigDecimal;

public interface SaleRule {
    boolean appliesTo(SaleContext context);
    SaleResult execute(SaleContext context);

    record SaleResult(BigDecimal tax, BigDecimal accumulatedLoss) {}
}
