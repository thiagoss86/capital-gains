package br.com.nubank.capital_gains.service;

import br.com.nubank.capital_gains.model.Operation;
import br.com.nubank.capital_gains.model.TaxResult;

import java.util.List;

public interface TaxCalculatorService {

    List<TaxResult> calculateTaxes(List<Operation> operations);
}
