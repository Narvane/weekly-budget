# Design

## Context

`HomeView` navega para `budget/:id` (→ `BudgetResumeView`), que é quem chama `beginPlanning` quando o estágio é `CREATED` e então redireciona. A etapa (`BudgetStage`) já está disponível em `BudgetListItem.stage()`.

## Goals / Non-Goals

**Goals:**
- Eliminar a tela intermediária de resumo.
- Manter a transição `CREATED → PLANNING` sem tela dedicada.

**Non-Goals:**
- Alterar o fluxo de três etapas em si (criação → planejamento → acompanhamento).

## Decisions

- **Navegação direta:** `HomeView` lê o estágio do item e navega para `budget/:id/planning` (se `CREATED` ou `PLANNING`) ou `budget/:id/tracking` (se `TRACKING`).
- **Transição automática:** o `beforeEnter` de `BudgetPlanningView` chama `beginPlanning` quando o orçamento está `CREATED` (mesma lógica que hoje vive no botão "Continuar" da tela removida). Se `beginPlanning` falhar, mostra toast de erro e retorna à lista.
- **Rota antiga:** remover `BudgetResumeView` e a rota `budget/:budgetId`. Alternativa considerada: manter a rota como redirect — rejeitada por manter código morto.

## Risks / Trade-offs

- [Link externo para `budget/:id` quebra] → rota removida; qualquer acesso direto vira 404 e a navegação passa a ser sempre pela lista.
- [Falha no `beginPlanning` no `beforeEnter`] → tratar erro e encaminhar de volta à lista, sem deixar a tela em estado inconsistente.

## Migration Plan

Nenhuma migração de dados.
