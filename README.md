# Capital Gains Calculator

## Visão Geral e Decisões Técnicas
Este projeto implementa um serviço de cálculo de impostos sobre operações de compra e venda de ativos, permitindo:
- Cálculo de custo médio de aquisição (método *Average Cost*).
- Tratamento de diferentes cenários de venda (iscenção, prejuízo, prejuízo líquido e lucro tributável).
- Entrada de dados em JSON via CLI, com saída também em JSON.

Arquitetura:
- **Spring Boot**: injeção de dependências e execução via `CommandLineRunner`.
- **Camada de Contexto (SaleContext)**: implementa o padrão *Strategy* para aplicar regras de tributação de forma extensível.
- **Regras de Venda (SaleRule)**: cada regra (`ExemptRule`, `LossRule`, `NetLossRule`, `ProfitRule`) encapsula lógica de tributação, facilitando manutenção e inclusão de novas regras.
- **Service Layer**: `TaxCalculatorServiceImpl` processa sequência de operações (compras e vendas), atualiza custo médio e aplica as regras.
- **Runner CLI**: `ClientRunner` lê JSON de `stdin` até linha em branco, desserializa com Jackson e chama o serviço.

## Bibliotecas e Frameworks
- **Spring Boot**: facilita configuração, injeção de dependências e execução de aplicações Java standalone.
- **Jackson**: serialização e desserialização de JSON (entrada e saída de dados estruturados).
- **Lombok**: redução de *boilerplate* em `SaleContext` e outros registros.
- **JUnit 5**: framework de testes unitários.
- **Mockito**: criação de *mocks* e *spies* para isolar componentes em testes.

## Como Compilar e Executar
Pré-requisitos:
- Java 17 ou superior.
- Maven 3.8.x ou superior.

1. Abra um terminal na raiz do projeto.
2. Para compilar:
   ```bash
   mvn clean compile
   ```
3. Para gerar o jar executável (opcional):
   ```bash
   mvn clean package
   ```
4. Para executar como CLI interativamente (inserindo JSON no terminal):
   a) Gere o jar executável:
   ```bash
   mvn clean package
   ```
   b) Execute o jar sem redirecionamento:
   ```bash
   java -jar target/capital-gains-0.0.1-SNAPSHOT.jar
   ```
   c) No prompt, cole o JSON completo em uma linha ou em múltiplas linhas.
   d) Pressione ENTER em uma linha vazia para sinalizar o fim da entrada.
   Exemplo interativo:
   ```text
   > java -jar target/capital-gains-0.0.1-SNAPSHOT.jar
   [{"operation":"BUY","unit-cost":10,"quantity":5}]
   <pressione ENTER>
   # Saída:
   [{"tax":0}]
   ```

## Como Executar os Testes
Para rodar toda a suíte de testes:
```bash
mvn test
```

## Notas Adicionais
- O projeto utiliza inicialização preguiçosa no teste de contexto para acelerar execução, mas o `README` simplifica e não inclui a carga completa do Spring durante testes.
- Novas regras de tributação podem ser adicionadas implementando `SaleRule` e registrando em `SaleContext`.
- O cálculo de custo médio utiliza precisão de 6 casas decimais, conforme especificado, e arredondamento `HALF_UP`.
- Tratamento de erros: entradas JSON inválidas lançam exceção, retornando stacktrace no console para depuração.
