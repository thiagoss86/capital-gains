package br.com.nubank.capital_gains.service.rule.impl;

import br.com.nubank.capital_gains.service.context.SaleContext;
import br.com.nubank.capital_gains.service.rule.SaleRule;

import java.math.BigDecimal;

/**
 * Rule that exempts the sale from capital gains tax if the total sale amount is below or equal to a certain threshold.
 */
public class ExemptRule implements SaleRule {

    @Override
    public boolean appliesTo(SaleContext context) {
        BigDecimal total = context.getOperation().unitCost().multiply(context.getOperation().quantity());
        return total.compareTo(context.getThreshold()) <= 0;
    }

    @Override
    public SaleResult execute(SaleContext context) {
        BigDecimal profit = context.getOperation().unitCost()
                .subtract(context.getAverageCost())
                .multiply(context.getOperation().quantity());
        BigDecimal loss = profit.signum() < 0
                ? context.getAccumulatedLoss().add(profit.abs())
                : context.getAccumulatedLoss();
        return new SaleResult(BigDecimal.ZERO, loss);
    }
}
