# Proposal

## Why

No acompanhamento, para registrar uma despesa numa categoria é preciso usar o botão no rodapé da semana e depois escolher a categoria no modal. Registrar direto na linha da categoria é mais rápido.

## What Changes

- Adicionar um botão discreto "+" (sólido, verde) na linha de cada categoria de poupança, que abre o modal de despesa já com a categoria selecionada.
- Dar mais destaque visual às informações principais dos totalizadores do acompanhamento, reduzindo o peso das secundárias.

## Capabilities

### New Capabilities

<!-- Nenhuma -->

### Modified Capabilities

- `budget-monitoring`: ação de registrar despesa diretamente na linha da categoria.

## Impact

- `BudgetMonitoringView` (`categoryRow`, `openExpenseDialog`, `weekSection`).
- `src/main/frontend/styles/narvane.css` (botão na linha e hierarquia dos totalizadores).
