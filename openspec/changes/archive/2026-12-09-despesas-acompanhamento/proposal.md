# Proposal

## Why

O modal único de despesas mistura cadastro, listagem e filtro por semana em uma pilha de cards, o que deixa a operação pesada e esconde a visão geral do orçamento. Separar o lançamento da consulta deixa cada tarefa clara e permite listar as despesas em grid, com ações por linha.

## What Changes

- Separar o cadastro/edição de despesa da listagem, com dois botões e dois modais independentes.
- No card de cada semana, exibir `[Listar despesas]` (outline) e `[Adicionar despesa]` (solid verde), alinhados à direita.
- Listagem da semana em `Grid` com as colunas Data, Categoria, Descrição, Valor e Ações (editar/remover), já filtrada pela semana e sem filtro adicional.
- Listagem geral do orçamento em `Grid`, com coluna Semana e as mesmas ações, acessível por um botão no topo.
- Criar uma barra de ações abaixo dos totalizadores com `[Listar despesas]` (outline) e `[Ajustar saldo]` (solid verde), removendo o botão de atualização de dentro do card de saldo corrente.
- Manter os totais e a lista atualizados após salvar, editar ou remover uma despesa sem fechar o modal de listagem.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `budget-monitoring`: o requisito de modal único com filtro semanal passa a separar cadastro e listagem; a listagem por semana e a listagem geral passam a usar grid com coluna de ações, e a tela ganha uma barra de ações do acompanhamento.

## Impact

- **Interface**: `BudgetMonitoringView`, `src/main/frontend/styles/narvane.css` e o componente de grid de despesas.
- **Sem backend e sem migração**: `MonitoringView.expenses()` já entrega todas as despesas do orçamento aberto.
- **Dependência**: usa o componente `Grid` do Vaadin, já disponível e estilizado no projeto.
- Executar depois de `acompanhamento-ajustes-visuais` para evitar conflito no mesmo arquivo de view.
