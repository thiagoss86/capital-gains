package br.com.nubank.capital_gains.service.rule.impl;

import br.com.nubank.capital_gains.service.context.SaleContext;
import br.com.nubank.capital_gains.service.rule.SaleRule;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Rule that applies when the sale results in a profit after accounting for accumulated losses.
 * It calculates the tax based on the profit minus any accumulated losses.
 */
public class ProfitRule implements SaleRule {
    @Override
    public boolean appliesTo(SaleContext context) {
        BigDecimal profit = context.getOperation().unitCost()
                .subtract(context.getAverageCost())
                .multiply(context.getOperation().quantity());
        return profit.signum() > 0
                && profit.subtract(context.getAccumulatedLoss()).signum() > 0;
    }

    @Override
    public SaleResult execute(SaleContext context) {
        BigDecimal net = context.getOperation().unitCost()
                .subtract(context.getAverageCost())
                .multiply(context.getOperation().quantity())
                .subtract(context.getAccumulatedLoss());
        BigDecimal tax = net.multiply(context.getRate()).setScale(2, RoundingMode.HALF_UP);
        return new SaleResult(tax, BigDecimal.ZERO);
    }
}
