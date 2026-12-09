# Proposal

## Why

O modal de saldo mistura o formulário de ajuste com o histórico em cards, repetindo o problema já resolvido para as despesas. Separar o ajuste do histórico permite consultar, editar e remover atualizações em uma grid com ações, sem competir com o formulário.

## What Changes

- Separar `[Ajustar saldo]` do `[Histórico de ajustes]`, com modais independentes.
- `[Ajustar saldo]` (solid verde) abre somente o formulário de data e saldo, tanto para uma nova atualização quanto para editar uma existente.
- `[Histórico de ajustes]` (outline) abre a listagem em `Grid` com Data, Saldo, Gasto reconhecido e Ações (editar/remover).
- Posicionar `[Histórico de ajustes]` à esquerda de `[Listar despesas]` na barra de ações do topo.
- Manter os totais, os gráficos e a própria grid atualizados após salvar, editar ou remover uma atualização.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `budget-monitoring`: o requisito de atualização de saldo pelo acompanhamento passa a separar o formulário de ajuste do histórico em grid.
- `account-balances`: o requisito de consultar o histórico passa a definir a listagem em grid com data, saldo, gasto reconhecido e ações.

## Impact

- **Interface**: `BudgetMonitoringView` e `src/main/frontend/styles/narvane.css`.
- **Sem backend e sem migração**: `MonitoringView.balanceUpdates()` já entrega o histórico completo.
- **Dependência**: usa a barra de ações criada em `despesas-acompanhamento`; executar depois dela.
