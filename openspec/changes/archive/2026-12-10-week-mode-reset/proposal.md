# Proposal

## Why

O modo de divisão das semanas (curta/longa) não está funcionando de forma confiável: ao trocar, o planejamento não reflete em tempo real e valores preenchidos no modo anterior podem ficar inconsistentes.

## What Changes

- Ao mudar o modo de divisão das semanas, **resetar todo o planejamento** — pesos voltam a 100% e valores das categorias voltam ao estado inicial (como abrir o orçamento pela primeira vez).
- Exigir **confirmação** sempre, já que a operação é destrutiva.
- Refletir o novo modo e o reset **imediatamente**, sem recarregar a página.

## Capabilities

### New Capabilities

<!-- Nenhuma -->

### Modified Capabilities

- `weekly-budget-planning`: mudança do modo de divisão das semanas passa a resetar todo o planejamento, sempre com confirmação.

## Impact

- `BudgetPlanningView` (controle de modo e confirmação).
- `BudgetPlanningUseCase` / domínio (`WeekBoundaryMode`, reconstrução de semanas).
