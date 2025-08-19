package br.com.nubank.capital_gains.service.rule.impl;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.OperationTypes;
import br.com.nubank.capital_gains.service.context.SaleContext;
import br.com.nubank.capital_gains.service.rule.SaleRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class LossRuleTest {

    private final LossRule rule = new LossRule();
    private static final BigDecimal THRESHOLD = new BigDecimal("20");
    private static final BigDecimal RATE = BigDecimal.ZERO;

    @Test
    @DisplayName("appliesTo returns true when loss and total > threshold")
    void appliesToTrueWhenLossAndTotalAboveThreshold() {
        BigDecimal avgCost = new BigDecimal("10");
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("5"), new BigDecimal("5"));
        SaleContext context = new SaleContext(op, avgCost, BigDecimal.ZERO, THRESHOLD, RATE);
        assertTrue(rule.appliesTo(context));
    }

    @Test
    @DisplayName("appliesTo returns false when profit positive")
    void appliesToFalseWhenProfitPositive() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("30"), new BigDecimal("1"));
        SaleContext context = new SaleContext(op, new BigDecimal("10"), BigDecimal.ZERO, THRESHOLD, RATE);
        assertFalse(rule.appliesTo(context));
    }

    @Test
    @DisplayName("appliesTo returns false when total <= threshold")
    void appliesToFalseWhenTotalBelowOrEqualThreshold() {
        BigDecimal avgCost = new BigDecimal("10");
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("10"), new BigDecimal("2"));
        SaleContext context = new SaleContext(op, avgCost, BigDecimal.ZERO, THRESHOLD, RATE);
        assertFalse(rule.appliesTo(context));
    }

    @Test
    @DisplayName("execute returns zero tax and profit as loss")
    void executeReturnsZeroTaxAndLoss() {
        BigDecimal avgCost = new BigDecimal("10");
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("5"), new BigDecimal("5"));
        SaleContext context = new SaleContext(op, avgCost, BigDecimal.ZERO, THRESHOLD, RATE);
        SaleRule.SaleResult result = rule.execute(context);
        assertEquals(BigDecimal.ZERO, result.tax());
        assertEquals(new BigDecimal("25"), result.accumulatedLoss());
    }
}
