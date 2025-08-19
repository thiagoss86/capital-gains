package br.com.nubank.capital_gains.runner;

import br.com.nubank.capital_gains.model.TaxResult;
import br.com.nubank.capital_gains.service.TaxCalculatorService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientRunnerTest {

    @Spy
    private ObjectMapper mapper = new ObjectMapper();

    @Mock
    private TaxCalculatorService service;

    @InjectMocks
    private ClientRunner runner;

    @Test
    @DisplayName("run should process single-line JSON and output result")
    void testRunSingleLine() throws Exception {
        String jsonInput = "[{\"operation\":\"BUY\",\"unit-cost\":10,\"quantity\":5}]";
        String input = jsonInput + System.lineSeparator() + System.lineSeparator();
        TaxResult result = new TaxResult(BigDecimal.ZERO);
        when(service.calculateTaxes(anyList())).thenReturn(List.of(result));

        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        try (ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
             ByteArrayOutputStream out = new ByteArrayOutputStream();
             PrintStream ps = new PrintStream(out)) {
            System.setIn(in);
            System.setOut(ps);

            runner.run();

            String expected = mapper.writeValueAsString(List.of(result)) + System.lineSeparator();
            assertEquals(expected, out.toString());
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("run should process multi-line JSON and output result")
    void testRunMultiLine() throws Exception {
        String part1 = "[";
        String part2 = "{\"operation\":\"SELL\",\"unit-cost\":20,\"quantity\":2}";
        String part3 = "]";
        String input = part1 + System.lineSeparator() + part2 + System.lineSeparator() + part3 + System.lineSeparator() + System.lineSeparator();
        TaxResult result = new TaxResult(new BigDecimal("5.00"));
        when(service.calculateTaxes(anyList())).thenReturn(List.of(result));

        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        try (ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
             ByteArrayOutputStream out = new ByteArrayOutputStream();
             PrintStream ps = new PrintStream(out)) {
            System.setIn(in);
            System.setOut(ps);

            runner.run();

            String expected = mapper.writeValueAsString(List.of(result)) + System.lineSeparator();
            assertEquals(expected, out.toString());
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("run should throw exception when JSON mapping fails")
    void testRunMappingException() throws Exception {
        String input = "[invalid]" + System.lineSeparator() + System.lineSeparator();
        // configure mapper to throw
        doThrow(JsonProcessingException.class).when(mapper).readValue(anyString(), any(JavaType.class));

        InputStream originalIn = System.in;
        try (ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes())) {
            System.setIn(in);
            assertThrows(Exception.class, () -> runner.run());
        } finally {
            System.setIn(originalIn);
        }
    }
}
