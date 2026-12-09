# Spec Delta

## REMOVED Requirements

### Requirement: Gerenciar despesas em modal com filtro semanal
**Reason**: O cadastro e a consulta de despesas passam a ter modais próprios, e a listagem passa a ser feita em grid por semana ou para todo o orçamento, sem filtro dentro do modal.

**Migration**: Use o modal de cadastro para registrar ou corrigir uma despesa e os modais de listagem para consultar, editar ou remover despesas da semana ou do orçamento inteiro.

## ADDED Requirements

### Requirement: Registrar e corrigir despesas em modal próprio
O sistema SHALL oferecer um modal próprio para registrar e corrigir despesas, separado das listagens. A data informada SHALL determinar a semana usada nos cálculos, sem exigir vínculo explícito com a semana.

#### Scenario: Registrar despesa pela data
- **GIVEN** o modal de cadastro de despesa está aberto
- **WHEN** a pessoa informa categoria, data, valor e descrição opcional
- **THEN** a despesa passa a compor o realizado e o disponível da semana em que a data cai

#### Scenario: Editar despesa afeta a semana da data
- **GIVEN** uma despesa registrada em uma semana
- **WHEN** a pessoa altera a data ou o valor em uma listagem
- **THEN** os valores da semana de origem e da semana da nova data são recalculados

#### Scenario: Cancelar o cadastro
- **GIVEN** o modal de cadastro está aberto com dados preenchidos
- **WHEN** a pessoa cancela
- **THEN** nenhuma despesa é criada ou alterada

### Requirement: Listar despesas de uma semana em grid
O sistema SHALL listar, em grid, apenas as despesas da semana selecionada, com data, categoria, descrição, valor e ações para editar ou remover, sem filtro adicional de semana.

#### Scenario: Abrir a listagem a partir da semana
- **GIVEN** uma semana com despesas registradas
- **WHEN** a pessoa aciona a listagem daquela semana
- **THEN** a grid mostra somente as despesas da semana, com as ações de editar e remover em cada linha

#### Scenario: Semana sem despesas
- **GIVEN** uma semana sem despesas registradas
- **WHEN** a pessoa aciona a listagem daquela semana
- **THEN** a grid informa que não há despesas naquela semana

#### Scenario: Editar ou remover pela listagem semanal
- **GIVEN** a listagem de uma semana está aberta
- **WHEN** a pessoa edita ou remove uma despesa pela coluna de ações
- **THEN** a grid e os totais da semana são atualizados sem fechar a listagem

### Requirement: Listar todas as despesas do orçamento em grid
O sistema SHALL oferecer uma listagem geral com todas as despesas do orçamento aberto, identificando a semana de cada uma e oferecendo as mesmas ações da listagem semanal.

#### Scenario: Abrir a listagem geral
- **GIVEN** o orçamento tem despesas em mais de uma semana
- **WHEN** a pessoa aciona a listagem geral do acompanhamento
- **THEN** a grid mostra todas as despesas do orçamento, com a semana de cada uma e as ações de editar e remover

#### Scenario: Orçamento sem despesas
- **GIVEN** o orçamento não tem despesas registradas
- **WHEN** a pessoa aciona a listagem geral
- **THEN** a grid informa que não há despesas registradas

#### Scenario: Editar ou remover pela listagem geral
- **GIVEN** a listagem geral está aberta
- **WHEN** a pessoa edita ou remove uma despesa pela coluna de ações
- **THEN** a grid e os totais do acompanhamento são atualizados sem fechar a listagem
