package br.com.nubank.capital_gains.service.rule.impl;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.OperationTypes;
import br.com.nubank.capital_gains.service.context.SaleContext;
import br.com.nubank.capital_gains.service.rule.SaleRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class NetLossRuleTest {

    private final NetLossRule rule = new NetLossRule();
    private static final BigDecimal THRESHOLD = BigDecimal.ZERO;
    private static final BigDecimal RATE = BigDecimal.ZERO;

    @Test
    @DisplayName("appliesTo returns true when net loss after accumulated losses")
    void appliesToTrueWhenNetLoss() {
        BigDecimal avgCost = new BigDecimal("10");
        BigDecimal accumulatedLoss = new BigDecimal("20");
        // profit = (20 - 10) * 2 = 20, profit - accumulatedLoss = 0
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("20"), new BigDecimal("2"));
        SaleContext context = new SaleContext(op, avgCost, accumulatedLoss, THRESHOLD, RATE);
        assertTrue(rule.appliesTo(context));
    }

    @Test
    @DisplayName("appliesTo returns false when net profit positive")
    void appliesToFalseWhenNetProfit() {
        BigDecimal avgCost = new BigDecimal("10");
        BigDecimal accumulatedLoss = new BigDecimal("5");
        // profit = (20 - 10) * 1 = 10, profit - accumulatedLoss = 5 > 0
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("20"), new BigDecimal("1"));
        SaleContext context = new SaleContext(op, avgCost, accumulatedLoss, THRESHOLD, RATE);
        assertFalse(rule.appliesTo(context));
    }

    @Test
    @DisplayName("appliesTo returns false when profit negative or zero")
    void appliesToFalseWhenProfitNonPositive() {
        BigDecimal avgCost = new BigDecimal("10");
        Operation op1 = new Operation(OperationTypes.SELL, new BigDecimal("5"), new BigDecimal("2")); // profit negative
        SaleContext context1 = new SaleContext(op1, avgCost, BigDecimal.ZERO, THRESHOLD, RATE);
        assertFalse(rule.appliesTo(context1));

        Operation op2 = new Operation(OperationTypes.SELL, new BigDecimal("10"), new BigDecimal("0")); // zero quantity
        SaleContext context2 = new SaleContext(op2, avgCost, BigDecimal.ZERO, THRESHOLD, RATE);
        assertFalse(rule.appliesTo(context2));
    }

    @Test
    @DisplayName("execute returns zero tax and absolute net loss as accumulated loss")
    void executeReturnsZeroTaxAndAccumulatedLoss() {
        BigDecimal avgCost = new BigDecimal("10");
        BigDecimal accumulatedLoss = new BigDecimal("5");
        // profit = (12 - 10) * 1 = 2; net = 2 - 5 = -3; abs = 3
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("12"), new BigDecimal("1"));
        SaleContext context = new SaleContext(op, avgCost, accumulatedLoss, THRESHOLD, RATE);
        SaleRule.SaleResult result = rule.execute(context);
        assertEquals(BigDecimal.ZERO, result.tax());
        assertEquals(new BigDecimal("3"), result.accumulatedLoss());
    }
}
