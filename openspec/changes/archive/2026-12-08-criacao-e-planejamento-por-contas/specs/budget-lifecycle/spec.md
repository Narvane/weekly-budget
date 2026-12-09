# Spec Delta

## ADDED Requirements

### Requirement: Informar a divisão inicial do salário
O sistema SHALL permitir informar, na criação, o valor da conta corrente e o da reserva, derivando a poupança do salário menos a conta corrente. O sistema MUST validar que conta corrente e reserva não ultrapassam o salário e que a reserva não ultrapassa a poupança.

#### Scenario: Divisão válida
- **GIVEN** o salário é R$ 5.000,00, a conta corrente é R$ 1.500,00 e a reserva é R$ 500,00
- **WHEN** a pessoa salva o orçamento
- **THEN** o orçamento guarda conta corrente de R$ 1.500,00, reserva de R$ 500,00 e poupança de R$ 3.500,00

#### Scenario: Conta corrente maior que o salário
- **WHEN** a pessoa informa uma conta corrente maior que o salário
- **THEN** o sistema informa o erro e não salva o orçamento

#### Scenario: Reserva maior que a poupança
- **GIVEN** o salário é R$ 5.000,00 e a conta corrente é R$ 4.000,00
- **WHEN** a pessoa informa uma reserva maior que R$ 1.000,00
- **THEN** o sistema informa o erro e não salva o orçamento

#### Scenario: Divisão opcional
- **GIVEN** a pessoa deixa conta corrente e reserva vazias
- **WHEN** salva o orçamento
- **THEN** os dois valores ficam em zero e a poupança inicial é igual ao salário
