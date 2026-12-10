# Spec Delta

## MODIFIED Requirements

### Requirement: Manter gastos livres sem lançamentos individuais
O sistema MUST mostrar gastos livres como valor da conta corrente do orçamento, sem oferecer registro individual de despesas nesse valor.

#### Scenario: Consultar gastos livres
- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê o valor de gastos livres planejado e disponível, sem ação para lançar despesas individuais

### Requirement: Exibir o gasto livre reconhecido na semana
O bloco de conta corrente de cada semana SHALL exibir o total planejado da semana, o gasto livre reconhecido na semana e o disponível resultante, sendo o disponível igual ao planejado menos o gasto reconhecido. Quando a semana não tiver atualização de saldo, o gasto reconhecido SHALL aparecer como indisponível e o disponível SHALL permanecer igual ao planejado.

#### Scenario: Semana com atualização
- **GIVEN** uma semana contém uma atualização de saldo que reconheceu gasto livre
- **WHEN** a pessoa consulta a semana
- **THEN** o bloco de conta corrente mostra o gasto livre reconhecido e o disponível da semana reduzido por ele

#### Scenario: Semana sem atualização
- **GIVEN** uma semana não contém nenhuma atualização de saldo
- **WHEN** a pessoa consulta a semana
- **THEN** o gasto livre reconhecido aparece como indisponível e o disponível da conta corrente permanece igual ao planejado da semana

#### Scenario: Categoria de conta corrente
- **GIVEN** a semana tem o bloco de conta corrente derivado do campo do orçamento
- **WHEN** a pessoa consulta o bloco
- **THEN** o gasto livre reconhecido aparece no resumo do bloco, sem linha de categoria individual

#### Scenario: Total do período inclui o gasto reconhecido
- **WHEN** a pessoa consulta o total de realizado do período
- **THEN** ele inclui o gasto livre reconhecido nas atualizações de saldo

## REMOVED Requirements

### Requirement: Separar categorias por tipo de conta
**Reason**: Não há mais categorias de conta corrente; dentro de cada semana, a conta corrente aparece como um bloco único derivado do campo do orçamento, separado das categorias de poupança.
**Migration**: O bloco de conta corrente passa a ser derivado do campo do orçamento, sem lista de categorias.
