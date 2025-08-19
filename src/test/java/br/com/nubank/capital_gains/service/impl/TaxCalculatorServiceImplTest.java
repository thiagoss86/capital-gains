package br.com.nubank.capital_gains.service.impl;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.OperationTypes;
import br.com.nubank.capital_gains.model.TaxResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TaxCalculatorServiceImplTest {

    @InjectMocks
    private TaxCalculatorServiceImpl service;

    @Nested
    @DisplayName("Structured scenarios")
    class ScenarioTests {
        @ParameterizedTest(name = "{0}")
        @MethodSource("scenarioProvider")
        void testScenarios(String name, List<Operation> operations, List<BigDecimal> expectedTaxes) {
            List<TaxResult> results = service.calculateTaxes(operations);
            assertEquals(expectedTaxes.size(), results.size());
            for (int i = 0; i < expectedTaxes.size(); i++) {
                String message = String.format("Scenario %s at index %d", name, i);
                assertEquals(0, expectedTaxes.get(i).compareTo(results.get(i).tax()), message);
            }
        }

        static Stream<Arguments> scenarioProvider() {
            return Stream.of(
                Arguments.of(
                    "Single BUY",
                    List.of(new Operation(OperationTypes.BUY, bd("10"), bd("5"))),
                    List.of(bd("0"))
                ),
                Arguments.of(
                    "BUY then SELL profit rule",
                    List.of(
                        new Operation(OperationTypes.BUY, bd("10"), bd("100")),
                        new Operation(OperationTypes.SELL, bd("300"), bd("100"))
                    ),
                    List.of(bd("0"), bd("5800.00"))
                ),
                Arguments.of(
                    "BUY then SELL exempt rule",
                    List.of(
                        new Operation(OperationTypes.BUY, bd("10"), bd("5")),
                        new Operation(OperationTypes.SELL, bd("5"), bd("5"))
                    ),
                    List.of(bd("0"), bd("0"))
                ),
                Arguments.of(
                    "BUY then SELL loss rule",
                    List.of(
                        new Operation(OperationTypes.BUY, bd("100"), bd("500")),
                        new Operation(OperationTypes.SELL, bd("50"), bd("500"))
                    ),
                    List.of(bd("0"), bd("0"))
                ),
                Arguments.of(
                    "BUY then SELL net loss rule",
                    List.of(
                        new Operation(OperationTypes.BUY, bd("10"), bd("5")),
                        new Operation(OperationTypes.SELL, bd("5"), bd("5")),  // exempt => loss 25
                        new Operation(OperationTypes.SELL, bd("12"), bd("3"))  // net loss => 6 profit, 6-25 <=0
                    ),
                    List.of(bd("0"), bd("0"), bd("0"))
                )
            );
        }

        @Test
        @DisplayName("calculateTaxes should return empty list when no operations provided")
        void testEmptyOperations() {
            List<TaxResult> results = service.calculateTaxes(List.of());
            assertTrue(results.isEmpty());
        }

        @Test
        @DisplayName("calculateTaxes should throw NullPointerException for null operation type")
        void testUnknownOperationTypes() {
            List<Operation> invalidOps = List.of(new Operation(null, bd("1"), bd("1")));

            assertThrows(NullPointerException.class,
                    () -> service.calculateTaxes(invalidOps));
        }
    }

    @Nested
    @DisplayName("Business scenarios")
    class OtherTests {
        @Test @DisplayName("Caso #1 – BUY e dois SELL isentos ≤20k")
        void case1() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"),  bd("100")),
                    new Operation(OperationTypes.SELL, bd("15.00"),  bd("50")),
                    new Operation(OperationTypes.SELL, bd("15.00"),  bd("50"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(bd("0.00"), bd("0.00"), bd("0.00")), result);
        }

        @Test @DisplayName("Caso #2 – lucro depois BUY, depois prejuízo")
        void case2() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"),  bd("10000")),
                    new Operation(OperationTypes.SELL, bd("20.00"),  bd("5000")),
                    new Operation(OperationTypes.SELL, bd("5.00"),   bd("5000"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(bd("0.00"), bd("10000.00"), bd("0.00")), result);
        }

        @Test @DisplayName("Caso #1 + Caso #2 como duas simulações independentes")
        void case1And2Independent() {
            var input1 = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"),  bd("100")),
                    new Operation(OperationTypes.SELL, bd("15.00"),  bd("50")),
                    new Operation(OperationTypes.SELL, bd("15.00"),  bd("50"))
            );
            var input2 = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"),  bd("10000")),
                    new Operation(OperationTypes.SELL, bd("20.00"),  bd("5000")),
                    new Operation(OperationTypes.SELL, bd("5.00"),   bd("5000"))
            );
            var out1 = taxesOf(service.calculateTaxes(input1));
            var out2 = taxesOf(service.calculateTaxes(input2));
            assertEquals(List.of(bd("0.00"), bd("0.00"), bd("0.00")), out1);
            assertEquals(List.of(bd("0.00"), bd("10000.00"), bd("0.00")), out2);
        }

        @Test @DisplayName("Caso #3 – prejuízo seguido de lucro compensado")
        void case3() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"), bd("10000")),
                    new Operation(OperationTypes.SELL, bd("5.00"),  bd("5000")),
                    new Operation(OperationTypes.SELL, bd("20.00"), bd("3000"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(bd("0.00"), bd("0.00"), bd("1000.00")), result);
        }

        @Test @DisplayName("Caso #4 – média ponderada e venda sem lucro nem perda")
        void case4() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"), bd("10000")),
                    new Operation(OperationTypes.BUY,  bd("25.00"), bd("5000")),
                    new Operation(OperationTypes.SELL, bd("15.00"), bd("10000"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(bd("0.00"), bd("0.00"), bd("0.00")), result);
        }

        @Test @DisplayName("Caso #5 – média ponderada, venda isenta e depois lucro")
        void case5() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"), bd("10000")),
                    new Operation(OperationTypes.BUY,  bd("25.00"), bd("5000")),
                    new Operation(OperationTypes.SELL, bd("15.00"), bd("10000")),
                    new Operation(OperationTypes.SELL, bd("25.00"), bd("5000"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(bd("0.00"), bd("0.00"), bd("0.00"), bd("10000.00")), result);
        }

        @Test @DisplayName("Caso #6 – várias vendas, prejuízos e imposto final")
        void case6() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"), bd("10000")),
                    new Operation(OperationTypes.SELL, bd("2.00"),  bd("5000")),
                    new Operation(OperationTypes.SELL, bd("20.00"), bd("2000")),
                    new Operation(OperationTypes.SELL, bd("20.00"), bd("2000")),
                    new Operation(OperationTypes.SELL, bd("25.00"), bd("1000"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(bd("0.00"), bd("0.00"), bd("0.00"), bd("0.00"), bd("3000.00")), result);
        }

        @Test @DisplayName("Caso #7 – sequência complexa com reset de média e dois ciclos")
        void case7() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"),  bd("10000")),
                    new Operation(OperationTypes.SELL, bd("2.00"),   bd("5000")),
                    new Operation(OperationTypes.SELL, bd("20.00"),  bd("2000")),
                    new Operation(OperationTypes.SELL, bd("20.00"),  bd("2000")),
                    new Operation(OperationTypes.SELL, bd("25.00"),  bd("1000")),
                    new Operation(OperationTypes.BUY,  bd("20.00"),  bd("10000")),
                    new Operation(OperationTypes.SELL, bd("15.00"),  bd("5000")),
                    new Operation(OperationTypes.SELL, bd("30.00"),  bd("4350")),
                    new Operation(OperationTypes.SELL, bd("30.00"),  bd("650"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(
                    bd("0.00"), bd("0.00"), bd("0.00"), bd("0.00"),
                    bd("3000.00"), bd("0.00"), bd("0.00"), bd("3700.00"), bd("0.00")
            ), result);
        }

        @Test @DisplayName("Caso #8 – lucros altos sem prejuízo acumulado")
        void case8() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("10.00"),  bd("10000")),
                    new Operation(OperationTypes.SELL, bd("50.00"),  bd("10000")),
                    new Operation(OperationTypes.BUY,  bd("20.00"),  bd("10000")),
                    new Operation(OperationTypes.SELL, bd("50.00"),  bd("10000"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(bd("0.00"), bd("80000.00"), bd("0.00"), bd("60000.00")), result);
        }

        @Test @DisplayName("Caso #9 – mistura de grandes compras e vendas")
        void case9() {
            var ops = List.of(
                    new Operation(OperationTypes.BUY,  bd("5000.00"), bd("10")),
                    new Operation(OperationTypes.SELL, bd("4000.00"), bd("5")),
                    new Operation(OperationTypes.BUY,  bd("15000.00"),bd("5")),
                    new Operation(OperationTypes.BUY,  bd("4000.00"), bd("2")),
                    new Operation(OperationTypes.BUY,  bd("23000.00"),bd("2")),
                    new Operation(OperationTypes.SELL, bd("20000.00"),bd("1")),
                    new Operation(OperationTypes.SELL, bd("12000.00"),bd("10")),
                    new Operation(OperationTypes.SELL, bd("15000.00"),bd("3"))
            );
            var result = taxesOf(service.calculateTaxes(ops));
            assertEquals(List.of(
                    bd("0.00"), bd("0.00"), bd("0.00"), bd("0.00"),
                    bd("0.00"), bd("0.00"), bd("1000.00"), bd("2400.00")
            ), result);
        }
    }

    private static BigDecimal bd(String val) {
        return new BigDecimal(val);
    }

    private static List<BigDecimal> taxesOf(List<TaxResult> results) {
        return results.stream().map(TaxResult::tax).toList();
    }
}
