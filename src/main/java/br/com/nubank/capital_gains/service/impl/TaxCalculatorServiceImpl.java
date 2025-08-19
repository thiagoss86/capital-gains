package br.com.nubank.capital_gains.service.impl;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.TaxResult;
import br.com.nubank.capital_gains.service.TaxCalculatorService;
import br.com.nubank.capital_gains.service.context.SaleContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service implementation for calculating taxes based on a list of financial operations.
 * It handles both buy and sell operations, updating the average cost and calculating taxes accordingly.
 */
@Service
public class TaxCalculatorServiceImpl implements TaxCalculatorService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.20");
    private static final BigDecimal TAX_FREE_THRESHOLD = new BigDecimal("20000");

    @Override
    public List<TaxResult> calculateTaxes(List<Operation> operations) {
        List<TaxResult> results = new ArrayList<>();
        BigDecimal averageCost = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal accumulatedLoss = BigDecimal.ZERO;

        for (Operation op : operations) {
            BigDecimal tax;
            switch (op.operation()) {
                case BUY -> {
                    totalQuantity = totalQuantity.add(op.quantity());
                    averageCost = updateAverageCost(
                            averageCost,
                            totalQuantity.subtract(op.quantity()),
                            op.quantity(),
                            op.unitCost());
                    tax = BigDecimal.ZERO;
                }
                case SELL -> {
                    var context = new SaleContext(op, averageCost, accumulatedLoss, TAX_FREE_THRESHOLD, TAX_RATE);
                    var saleResult = context.process();
                    tax = saleResult.tax();
                    accumulatedLoss = saleResult.accumulatedLoss();
                    totalQuantity = totalQuantity.subtract(op.quantity());
                    if (totalQuantity.signum() == 0) averageCost = BigDecimal.ZERO;
                }
                default -> throw new IllegalArgumentException("Unknown operation type: " + op.operation());
            }
            tax = tax.setScale(2, RoundingMode.HALF_UP);
            results.add(new TaxResult(tax));
        }

        return results;
    }

    private BigDecimal updateAverageCost(
            BigDecimal averageCost,
            BigDecimal quantityBefore,
            BigDecimal boughQuantity,
            BigDecimal unitCost) {

        BigDecimal newQuantity = quantityBefore.add(boughQuantity);

        if (newQuantity.signum() == 0) return BigDecimal.ZERO;

        return quantityBefore.multiply(averageCost)
                .add(boughQuantity.multiply(unitCost))
                .divide(newQuantity, 6, RoundingMode.HALF_UP);
    }
}
