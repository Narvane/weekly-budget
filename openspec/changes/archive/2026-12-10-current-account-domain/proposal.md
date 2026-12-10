# Proposal

## Why

Não faz mais sentido "gastos livres" (conta corrente) ser uma categoria do orçamento. O orçamento já guarda o valor de conta corrente como campo próprio (`currentAccountAmount`), então a categoria de conta corrente é uma duplicação que complica planejamento, acompanhamento e a tela de categorias padrão.

## What Changes

- **BREAKING**: remover a distinção por tipo de conta das categorias. Toda categoria passa a ser de poupança; a conta corrente deixa de existir como categoria e passa a ser apenas um valor do orçamento.
- Remover a categoria de conta corrente do fluxo de criação, do planejamento (lista de categorias) e do acompanhamento (linha de categoria), **preservando a distribuição semanal da conta corrente com controle de peso**.
- Remover a categoria padrão "gastos livres" e o seletor de tipo de conta da tela de categorias padrão.
- Migrar dados existentes: remover as linhas de categoria de conta corrente e a coluna de tipo de conta, preservando `current_account_amount`.

## Capabilities

### New Capabilities

<!-- Nenhuma -->

### Modified Capabilities

- `weekly-budget-planning`: categorias deixam de ter tipo de conta; a divisão do salário usa o campo de conta corrente do orçamento.
- `budget-monitoring`: a conta corrente deixa de ser uma lista de categorias e vira um bloco único derivado do campo do orçamento.
- `account-balances`: o saldo inicial da conta corrente passa a ser o campo do orçamento.

## Impact

- Domínio: `BudgetCategory` (remove `accountType`), `AccountType` (enum removido ou reduzido).
- `CreateBudgetUseCase` (não cria mais categoria de conta corrente).
- `BudgetPlanningView` (card "Conta corrente" deixa de ser categoria).
- `BudgetMonitoringUseCase`/`BudgetMonitoringView` (bloco de conta corrente a partir do campo).
- `CategorySettingsView`/`CategoryTemplateUseCase` (remove tipo e "gastos livres").
- Migração Flyway V7.
