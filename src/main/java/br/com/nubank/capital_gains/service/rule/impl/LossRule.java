package br.com.nubank.capital_gains.service.rule.impl;

import br.com.nubank.capital_gains.service.context.SaleContext;
import br.com.nubank.capital_gains.service.rule.SaleRule;

import java.math.BigDecimal;

/**
 * Rule that applies when a sale results in a loss and exceeds a certain threshold.
 * In this case, no tax is applied, but the loss can be used to offset future gains.
 */
public class LossRule implements SaleRule {
    @Override
    public boolean appliesTo(SaleContext context) {
        BigDecimal profit = context.getOperation().unitCost()
                .subtract(context.getAverageCost())
                .multiply(context.getOperation().quantity());
        return profit.signum() <= 0
                && context.getOperation().unitCost()
                .multiply(context.getOperation().quantity())
                .compareTo(context.getThreshold()) > 0;
    }

    @Override
    public SaleResult execute(SaleContext context) {
        BigDecimal profit = context.getOperation().unitCost()
                .subtract(context.getAverageCost())
                .multiply(context.getOperation().quantity());
        BigDecimal lossToAdd = profit.abs();
        return new SaleResult(BigDecimal.ZERO, context.getAccumulatedLoss().add(lossToAdd));
    }
}
