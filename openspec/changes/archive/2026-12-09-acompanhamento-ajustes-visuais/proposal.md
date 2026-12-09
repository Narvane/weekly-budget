# Proposal

## Why

O resumo da conta corrente vaza horizontalmente do card da semana, os cards de totais do topo não mantêm a mesma altura e dois botões da etapa de planejamento usam ícones que sugerem a ação errada. São ajustes de apresentação que atrapalham a leitura e a confiança na tela, sem mudar nenhuma regra de negócio.

## What Changes

- Conter o overflow do resumo da conta corrente e das métricas da semana dentro do card da semana, inclusive em janelas estreitas.
- Alinhar os cards de totais do topo do acompanhamento, deixando rótulo, valor e dica com a mesma hierarquia e altura.
- Trocar o ícone de "Voltar para orçamentos" de check para seta de voltar.
- Trocar o ícone de "Consolidar distribuição" de cadeado para check.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

Nenhuma. A mudança é exclusivamente de apresentação: não altera regras, fluxos, dados ou comportamento observável além do layout e dos ícones.

## Impact

- **Interface**: `BudgetMonitoringView`, `BudgetPlanningView` e `src/main/frontend/styles/narvane.css`.
- **Sem backend, sem migração e sem dependência nova.**
- O ajuste de CSS deve ser verificado em larguras normal e reduzida para garantir que a página continue sem rolagem horizontal.
