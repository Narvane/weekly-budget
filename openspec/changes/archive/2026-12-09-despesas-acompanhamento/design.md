# Design

## Context

Ver `proposal.md` - Why. Hoje `BudgetMonitoringView` concentra um único modal de despesas com formulário, filtro e lista em cards. `MonitoringView.expenses()` já entrega todas as despesas do orçamento aberto, então a listagem geral não exige backend novo. O projeto já tem `Grid` estilizado em `narvane.css` e usa Vaadin 25 com Aura.

## Goals / Non-Goals

**Goals:**
- Separar cadastro/edição de despesa da consulta.
- Entregar listagem semanal e listagem geral em grid, com ações por linha.
- Deixar a barra de ações do acompanhamento coerente, com o botão de saldo fora do card.

**Non-Goals:**
- Criar listagem de despesas de outros orçamentos.
- Alterar regras de data, valor ou vínculo da despesa.
- Separar o histórico de saldo (fica para `historicos-de-saldo`).

## Decisions

- **Um construtor de grid reutilizável, com opção de coluna de semana.** A listagem semanal filtra por `fallsIn(expense, week)` e não mostra a coluna Semana; a geral usa todas as despesas e mostra a semana calculada pela data. Isso evita duas implementações divergentes. Alternativa considerada: dois grids separados, rejeitada por duplicar colunas, ordenação e ações.
- **Ações por `ComponentRenderer`, com botões de ícone e rótulos acessíveis.** Editar e remover ficam na última coluna; os botões usam `LUMO_TERTIARY` e o remover recebe `LUMO_ERROR`. Alternativa considerada: edição inline na grid, rejeitada por exigir `Binder` e tratamento de validação dentro da grid.
- **Cadastro e listagem em `Dialog`s independentes.** O cadastro é aberto pelo botão "Adicionar despesa" do card ou pela ação "Editar" da grid. Depois de salvar, a grid é reconstruída a partir de um novo `flow.controller().open(...)`, sem fechar a listagem; a tela por trás também é re-renderizada. Alternativa considerada: fechar a listagem a cada edição, rejeitada por perder o contexto.
- **Botões conforme a semântica do Aura.** "Adicionar despesa" e "Ajustar saldo" usam `LUMO_PRIMARY`; "Listar despesas" usa o botão padrão (secondary/outline), pois o Aura não tem uma variante `SECONDARY` explícita. Os pares ficam em `HorizontalLayout` com `JustifyContentMode.END`, na ordem `[Listar] [Adicionar]` e `[Listar] [Ajustar]`.
- **Grid com ordenação por data decrescente.** A listagem prioriza o lançamento mais recente; a semanal mantém o mesmo critério dentro da semana. Alternativa considerada: ordem cronológica crescente, rejeitada por exigir rolagem para chegar ao lançamento novo.
- **Barra de ações abaixo dos totalizadores.** A barra entra entre `totals` e o gráfico geral. Neste change ela tem `[Listar despesas]` e `[Ajustar saldo]`; "Ajustar saldo" abre o modal de saldo atual, que será separado no change seguinte.

## Risks / Trade-offs

- [Estado defasado após editar/remover] → Sempre refazer `flow.controller().open(budgetId, now)` antes de reconstruir a grid e os totais; nunca reutilizar o `MonitoringView` antigo.
- [Diálogo sobre diálogo] → O Vaadin suporta múltiplos `Dialog`s; fechar o formulário deve devolver o foco à listagem, e a listagem só fecha por ação explícita.
- [Grid em telas estreitas] → Definir altura máxima com rolagem interna e largura `min(1040px, calc(100vw - 32px))`; testar a coluna de ações em 360 px.
- [Perda do filtro por semana] → Aceita pelo usuário; a listagem semanal cobre o caso e a geral mostra a coluna Semana.

## Migration Plan

Sem migração. Apenas UI e CSS; rollback é reverter a view e os estilos.
