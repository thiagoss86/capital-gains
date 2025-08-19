package br.com.nubank.capital_gains.service.rule.impl;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.OperationTypes;
import br.com.nubank.capital_gains.service.context.SaleContext;
import br.com.nubank.capital_gains.service.rule.SaleRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ExemptRuleTest {

    private final ExemptRule rule = new ExemptRule();
    private static final BigDecimal THRESHOLD = new BigDecimal("20");
    private static final BigDecimal RATE = new BigDecimal("0.20");

    @Test
    @DisplayName("appliesTo returns true when total <= threshold")
    void appliesToTrueWhenTotalBelowOrEqualThreshold() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("5"), new BigDecimal("4"));
        SaleContext context = new SaleContext(op, BigDecimal.ZERO, BigDecimal.ZERO, THRESHOLD, RATE);
        assertTrue(rule.appliesTo(context));
    }

    @Test
    @DisplayName("appliesTo returns false when total > threshold")
    void appliesToFalseWhenTotalAboveThreshold() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("11"), new BigDecimal("2"));
        SaleContext context = new SaleContext(op, BigDecimal.ZERO, BigDecimal.ZERO, THRESHOLD, RATE);
        assertFalse(rule.appliesTo(context));
    }

    @Test
    @DisplayName("execute returns zero tax and updated loss when profit negative")
    void executeReturnsUpdatedLossWhenProfitNegative() {
        BigDecimal avgCost = new BigDecimal("10");
        BigDecimal initLoss = new BigDecimal("3");
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("5"), new BigDecimal("2"));
        SaleContext context = new SaleContext(op, avgCost, initLoss, THRESHOLD, RATE);
        SaleRule.SaleResult result = rule.execute(context);
        assertEquals(BigDecimal.ZERO, result.tax());
        assertEquals(new BigDecimal("13"), result.accumulatedLoss());
    }

    @Test
    @DisplayName("execute returns zero tax and same loss when profit non-negative")
    void executeReturnsSameLossWhenProfitPositive() {
        BigDecimal avgCost = new BigDecimal("5");
        BigDecimal initLoss = new BigDecimal("7");
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("10"), new BigDecimal("1"));
        SaleContext context = new SaleContext(op, avgCost, initLoss, THRESHOLD, RATE);
        SaleRule.SaleResult result = rule.execute(context);
        assertEquals(BigDecimal.ZERO, result.tax());
        assertEquals(initLoss, result.accumulatedLoss());
    }
}
