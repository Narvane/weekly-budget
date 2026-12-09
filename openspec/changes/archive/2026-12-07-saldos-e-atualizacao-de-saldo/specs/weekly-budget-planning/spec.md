# Spec Delta

## ADDED Requirements

### Requirement: Informar a reserva transferida
O sistema SHALL permitir informar, antes da consolidação, um valor de reserva transferida para fora do orçamento. A reserva SHALL reduzir o salário disponível para planejamento e MUST NOT criar categoria nem alterar a distribuição semanal.

#### Scenario: Informar a reserva
- **GIVEN** um orçamento em planejamento
- **WHEN** a pessoa informa um valor de reserva
- **THEN** o valor é salvo e exibido junto ao salário e ao total planejado

#### Scenario: Salário e diferença com reserva
- **GIVEN** o salário de referência é R$ 5.000,00, as categorias somam R$ 4.000,00 e a reserva é R$ 500,00
- **WHEN** a pessoa consulta o resumo do planejamento
- **THEN** o saldo não destinado é R$ 500,00 e a reserva aparece separada do total planejado

#### Scenario: Reserva não vira categoria
- **GIVEN** a pessoa informa uma reserva
- **WHEN** consulta as categorias e as semanas do orçamento
- **THEN** a reserva não aparece como categoria nem recebe distribuição semanal

#### Scenario: Reserva negativa
- **WHEN** a pessoa tenta salvar uma reserva negativa
- **THEN** o sistema informa o erro e não altera a reserva

#### Scenario: Reserva maior que o salário
- **WHEN** a pessoa tenta salvar uma reserva maior que o salário de referência
- **THEN** o sistema informa o erro e não altera a reserva

#### Scenario: Reserva após a consolidação
- **GIVEN** o orçamento já está em acompanhamento
- **WHEN** a pessoa tenta alterar a reserva
- **THEN** o sistema mantém a reserva consolidada inalterada
