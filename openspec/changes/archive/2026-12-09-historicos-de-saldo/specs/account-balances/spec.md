# Spec Delta

## MODIFIED Requirements

### Requirement: Registrar atualizações de saldo da conta corrente
O sistema SHALL permitir registrar, consultar, corrigir e remover atualizações de saldo da conta corrente. Cada atualização SHALL ter data e saldo absoluto, pertencer a um único orçamento em acompanhamento, estar dentro do período do orçamento e não pode estar no futuro.

#### Scenario: Registrar uma atualização
- **GIVEN** um orçamento consolidado dentro do período
- **WHEN** a pessoa informa a data e o saldo atual da conta corrente
- **THEN** a atualização é salva e os saldos e o gasto livre são recalculados

#### Scenario: Data fora do período
- **GIVEN** o orçamento cobre `[data inicial, data final)`
- **WHEN** a pessoa tenta registrar uma atualização com data fora desse intervalo
- **THEN** o sistema informa o erro e não salva a atualização

#### Scenario: Data futura
- **GIVEN** a data atual é 08/12/2026
- **WHEN** a pessoa tenta registrar uma atualização com data posterior
- **THEN** o sistema informa o erro e não salva a atualização

#### Scenario: Orçamento fora do acompanhamento
- **GIVEN** um orçamento ainda está em planejamento
- **WHEN** a pessoa tenta registrar uma atualização de saldo
- **THEN** o sistema não permite a operação

#### Scenario: Corrigir ou remover uma atualização
- **GIVEN** uma atualização de saldo foi registrada
- **WHEN** a pessoa altera a data ou o saldo, ou remove a atualização
- **THEN** o sistema recalcula o gasto livre das atualizações seguintes e os totais exibidos

#### Scenario: Consultar o histórico
- **GIVEN** o orçamento tem mais de uma atualização de saldo
- **WHEN** a pessoa abre o histórico
- **THEN** vê as atualizações em uma grid, em ordem de data, com o saldo, o gasto reconhecido e ações para editar ou remover cada uma
