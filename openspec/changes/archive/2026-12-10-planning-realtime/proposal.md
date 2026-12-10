# Proposal

## Why

A tela de planejamento está instável (recarregamentos a cada alteração) e desconfortável: cards grandes ocupam muito espaço vertical, cada categoria tem botão "Salvar categoria", a divisão tem "Salvar divisão", e não há como remover uma categoria do planejamento.

## What Changes

- Refazer a base interna da tela para um modelo de **tempo real**: os totais, resumos semanais e saldo a distribuir são recalculados em `onChange`/`blur`, sem recarregar a página.
- Remover os botões de salvamento individual ("Salvar categoria", "Salvar divisão") e passar a um **único botão "Salvar planejamento"**.
- Tornar o layout mais **inline e compacto**, reduzindo o espaço vertical.
- Permitir **remover uma categoria** do planejamento.
- Aplicar as skills de front-end design do Vaadin na reestilização.

## Capabilities

### New Capabilities

<!-- Nenhuma -->

### Modified Capabilities

- `weekly-budget-planning`: salvamento em um único passo, atualização em tempo real e remoção de categoria no planejamento.

## Impact

- `BudgetPlanningView` (refatoração), `BudgetPlanningFlow`/`BudgetPlanningUseCase` (salvamento em lote e remoção).
- `src/main/frontend/styles/narvane.css` (layout inline/compacto).
