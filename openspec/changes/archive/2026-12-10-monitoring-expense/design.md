# Design

## Context

`BudgetMonitoringView.categoryRow` renderiza as células da linha de categoria; o botão "Adicionar despesa" hoje fica no rodapé da semana e abre o modal sem categoria selecionada (`openExpenseDialog(week, null, null)`).

## Goals / Non-Goals

**Goals:**
- Registrar despesa em um clique a partir da linha da categoria.
- Melhorar a hierarquia visual dos totalizadores do acompanhamento.

**Non-Goals:**
- Alterar o modal de despesa em si (validação, campos).

## Decisions

- **Botão na linha:** adicionar um botão pequeno, sólido e verde na célula de nome da categoria de poupança, que chama `openExpenseDialog` passando a categoria pré-selecionada. `openExpenseDialog` ganha um parâmetro opcional de categoria inicial.
- **Categorias de poupança apenas:** o botão não aparece na linha de conta corrente (que, após o change de domínio, é um bloco, não uma linha).
- **Totalizadores:** aplicar hierarquia visual via CSS — os totais principais (disponível, realizado) ganham destaque (tamanho/cor), e os secundários (reserva, planejado) ficam mais discretos. Reusar as classes de `metric-card` existentes.

## Risks / Trade-offs

- [Linha ficar carregada com o novo botão] → botão discreto (ícone) com `aria-label` descritivo.
- [Acionamento em telas pequenas] → manter o botão acessível e com área de toque adequada.

## Migration Plan

Nenhuma migração de dados.
