package br.com.nubank.capital_gains.service.context;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.OperationTypes;
import br.com.nubank.capital_gains.service.rule.SaleRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SaleContextTest {
    private static final BigDecimal THRESHOLD = new BigDecimal("20");
    private static final BigDecimal RATE = new BigDecimal("0.20");

    @Test
    @DisplayName("process applies ExemptRule when total <= threshold")
    void testProcessExemptRule() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("5"), new BigDecimal("4"));
        SaleContext context = new SaleContext(op, new BigDecimal("10"), BigDecimal.ZERO, THRESHOLD, RATE);
        SaleRule.SaleResult result = context.process();
        assertEquals(BigDecimal.ZERO, result.tax());
        assertEquals(new BigDecimal("20"), result.accumulatedLoss());
    }

    @Test
    @DisplayName("process applies LossRule when profit <=0 and total > threshold")
    void testProcessLossRule() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("9"), new BigDecimal("3"));
        SaleContext context = new SaleContext(op, new BigDecimal("10"), BigDecimal.ZERO, THRESHOLD, RATE);
        SaleRule.SaleResult result = context.process();
        assertEquals(BigDecimal.ZERO, result.tax());
        assertEquals(new BigDecimal("3"), result.accumulatedLoss());
    }

    @Test
    @DisplayName("process applies NetLossRule when profit positive but net <=0")
    void testProcessNetLossRule() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("12"), new BigDecimal("2"));
        SaleContext context = new SaleContext(op, new BigDecimal("10"), new BigDecimal("5"), THRESHOLD, RATE);
        SaleRule.SaleResult result = context.process();
        assertEquals(BigDecimal.ZERO, result.tax());
        assertEquals(new BigDecimal("1"), result.accumulatedLoss());
    }

    @Test
    @DisplayName("process applies ProfitRule when net profit positive")
    void testProcessProfitRule() {
        Operation op = new Operation(OperationTypes.SELL, new BigDecimal("15"), new BigDecimal("2"));
        SaleContext context = new SaleContext(op, new BigDecimal("10"), new BigDecimal("5"), THRESHOLD, RATE);
        SaleRule.SaleResult result = context.process();
        assertEquals(new BigDecimal("1.00"), result.tax());
        assertEquals(BigDecimal.ZERO, result.accumulatedLoss());
    }

    @Test
    @DisplayName("process throws IllegalArgumentException when operation type is null")
    void testProcessNullOperation() {
        Operation op = new Operation(null, BigDecimal.ONE, BigDecimal.ONE);
        SaleContext context = new SaleContext(op, BigDecimal.ZERO, BigDecimal.ZERO, THRESHOLD, RATE);
        assertThrows(IllegalArgumentException.class, context::process);
    }
}
