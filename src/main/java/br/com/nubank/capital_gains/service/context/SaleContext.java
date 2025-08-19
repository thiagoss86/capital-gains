package br.com.nubank.capital_gains.service.context;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.service.rule.SaleRule;
import br.com.nubank.capital_gains.service.rule.impl.ExemptRule;
import br.com.nubank.capital_gains.service.rule.impl.LossRule;
import br.com.nubank.capital_gains.service.rule.impl.NetLossRule;
import br.com.nubank.capital_gains.service.rule.impl.ProfitRule;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Context class for processing sale operations and calculating capital gains.
 */
@RequiredArgsConstructor
public class SaleContext {

    @Getter
    private final Operation operation;
    @Getter
    private final BigDecimal averageCost;
    @Getter
    private final BigDecimal accumulatedLoss;
    @Getter
    private final BigDecimal threshold;
    @Getter
    private final BigDecimal rate;

    private static final List<SaleRule> RULES = List.of(
            new ExemptRule(),
            new LossRule(),
            new NetLossRule(),
            new ProfitRule()
    );

    public SaleRule.SaleResult process() {
        for (SaleRule rule : RULES) {
            if (rule.appliesTo(this)) {
                return rule.execute(this);
            }
        }
        return new SaleRule.SaleResult(BigDecimal.ZERO, accumulatedLoss);
    }
}
