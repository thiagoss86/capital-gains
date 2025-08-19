package br.com.nubank.capital_gains.service.rule.impl;

import br.com.nubank.capital_gains.service.context.SaleContext;
import br.com.nubank.capital_gains.service.rule.SaleRule;

import java.math.BigDecimal;

/**
 * Rule that applies when there is a net loss after considering accumulated losses.
 * In this case, the taxable profit is zero, and the remaining loss is updated.
 */
public class NetLossRule implements SaleRule {
    @Override
    public boolean appliesTo(SaleContext context) {
        BigDecimal profit = context.getOperation().unitCost()
                .subtract(context.getAverageCost())
                .multiply(context.getOperation().quantity());
        return profit.signum() > 0
                && profit.subtract(context.getAccumulatedLoss()).signum() <= 0;
    }

    @Override
    public SaleResult execute(SaleContext context) {
        BigDecimal net = context.getOperation().unitCost()
                .subtract(context.getAverageCost())
                .multiply(context.getOperation().quantity())
                .subtract(context.getAccumulatedLoss());
        return new SaleResult(BigDecimal.ZERO, net.abs());
    }
}
