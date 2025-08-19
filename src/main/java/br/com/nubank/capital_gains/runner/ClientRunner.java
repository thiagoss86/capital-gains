package br.com.nubank.capital_gains.runner;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.TaxResult;
import br.com.nubank.capital_gains.service.TaxCalculatorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ClientRunner implements CommandLineRunner {

    private final ObjectMapper mapper;
    private final TaxCalculatorService service;

    /**
     * Reads JSON input from standard input, processes it to calculate taxes, and outputs the results in JSON format.
     * The input is expected to be a JSON array of Operation objects. The output is a JSON array of TaxResult objects.
     * Input reading continues until an empty line is encountered.
     */
    @Override
    public void run(String... args) throws Exception {
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) break;

                sb.append(line.trim());
                if(line.trim().endsWith("]")) {
                    String json = sb.toString();
                    List<Operation> operations = mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, Operation.class));
                    List<TaxResult> results = service.calculateTaxes(operations);
                    System.out.println(mapper.writeValueAsString(results));
                    sb.setLength(0);
                }
            }

        }
    }
}
