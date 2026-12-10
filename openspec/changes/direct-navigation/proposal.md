# Proposal

## Why

A tela `BudgetResumeView` (rota `budget/:budgetId`) é uma etapa intermediária desnecessária: ao abrir um orçamento, o usuário cai numa tela de resumo e precisa clicar "Continuar" para chegar ao planejamento ou acompanhamento. Ele quer abrir direto na tela da etapa atual.

## What Changes

- Remover a tela de resumo (`BudgetResumeView`) e sua rota `budget/:budgetId`.
- "Abrir orçamento" na lista passa a navegar **direto** para a tela da etapa: planejamento (rascunho/planejamento) ou acompanhamento (consolidado).
- A tela de planejamento passa a iniciar automaticamente o planejamento (`beginPlanning`) ao abrir um orçamento ainda em `CREATED`.

## Capabilities

### New Capabilities

<!-- Nenhuma -->

### Modified Capabilities

- `budget-lifecycle`: abrir um orçamento passa a levar direto à etapa, sem tela intermediária de resumo.

## Impact

- `HomeView` (navegação do botão "Abrir orçamento").
- `BudgetResumeView` (removida).
- `BudgetPlanningView` (transição automática `CREATED → PLANNING` no `beforeEnter`).
- Roteamento em `budget/:budgetId`.
