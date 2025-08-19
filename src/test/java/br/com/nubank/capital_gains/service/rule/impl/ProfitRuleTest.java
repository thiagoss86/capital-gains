package br.com.nubank.capital_gains.service.rule.impl;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.OperationTypes;
import br.com.nubank.capital_gains.service.context.SaleContext;
import br.com.nubank.capital_gains.service.rule.SaleRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProfitRuleTest {

    private final ProfitRule rule = new ProfitRule();
    private static final BigDecimal THRESHOLD = BigDecimal.ZERO;
    private static final BigDecimal RATE = new BigDecimal("0.20");

    @Test
    @DisplayName("appliesTo returns false when profit non-positive")
    void appliesToFalseWhenProfitNonPositive() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("5"), new BigDecimal("1"));
        SaleContext context = new SaleContext(op, new BigDecimal("5"), BigDecimal.ZERO, THRESHOLD, RATE);
        assertFalse(rule.appliesTo(context));
    }

    @Test
    @DisplayName("appliesTo returns false when net profit non-positive after accumulated losses")
    void appliesToFalseWhenNetNonPositive() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("15"), new BigDecimal("2"));
        SaleContext context = new SaleContext(op, new BigDecimal("10"), new BigDecimal("10"), THRESHOLD, RATE);
        assertFalse(rule.appliesTo(context));
    }

    @Test
    @DisplayName("appliesTo returns true when net profit positive")
    void appliesToTrueWhenNetPositive() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("20"), new BigDecimal("1"));
        SaleContext context = new SaleContext(op, new BigDecimal("10"), new BigDecimal("5"), THRESHOLD, RATE);
        assertTrue(rule.appliesTo(context));
    }

    @Test
    @DisplayName("execute returns correct tax and zero accumulated loss")
    void executeCalculatesTaxAndResetsLoss() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("50"), new BigDecimal("2"));
        SaleContext context = new SaleContext(op, new BigDecimal("30"), new BigDecimal("10"), THRESHOLD, RATE);
        SaleRule.SaleResult result = rule.execute(context);
        assertEquals(new BigDecimal("6.00"), result.tax());
        assertEquals(BigDecimal.ZERO, result.accumulatedLoss());
    }
}
