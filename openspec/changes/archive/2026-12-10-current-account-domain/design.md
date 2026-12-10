# Design

## Context

`Budget` já tem o campo `currentAccountAmount` (migração V6), preenchido a partir da categoria de conta corrente. `BudgetCategory` ainda carrega `accountType` (`CURRENT_ACCOUNT`/`SAVINGS`), e a conta corrente existe duplicada: como categoria e como campo. A tela de categorias padrão (`CategorySettingsView`) oferece seletor de tipo e uma categoria padrão "gastos livres".

## Goals / Non-Goals

**Goals:**
- Eliminar a duplicação: conta corrente vira apenas campo do orçamento.
- Simplificar planejamento, acompanhamento e categorias padrão.

**Non-Goals:**
- Alterar a forma como o gasto livre é calculado (continua por diferença entre atualizações de saldo).
- Redesenhar visualmente as telas (pertence a `planning-realtime` e `monitoring-expense`).

## Decisions

- **Modelo de dados:** remover `accountType` de `BudgetCategory` (todas as categorias são de poupança). A conta corrente vira um campo do orçamento que mantém suas próprias alocações semanais (com peso), agora atreladas ao orçamento e não a uma categoria.
- **Distribuição semanal da conta corrente:** o valor `currentAccountAmount` continua distribuído pelas semanas com controle de peso (mesmo mecanismo de hoje), sem ser uma categoria. O card de conta corrente no planejamento mantém o controle de peso `+/−`.
- **Categorias padrão:** remover a categoria padrão "gastos livres" e o seletor de tipo; os templates passam a ser somente de poupança.
- **Migração V7:** excluir as linhas de `budget_category` com `account_type = 'CURRENT_ACCOUNT'`, remover a coluna `account_type`, manter `current_account_amount` e preservar as alocações semanais da conta corrente (reatreladas ao orçamento).

## Risks / Trade-offs

- [Perda de dados de categoria de conta corrente] → o valor agregado já está em `current_account_amount` (V6); a migração só remove a representação redundante.
- [Semana atual/ritmo dependiam da categoria de conta corrente] → o agregado semanal passa a somar o valor distribuído do campo, mantendo o comportamento visual.

## Migration Plan

Flyway V7: remover categorias de conta corrente e a coluna `account_type`; o campo `current_account_amount` permanece como fonte da verdade. Sem rollback automático além do padrão Flyway.
