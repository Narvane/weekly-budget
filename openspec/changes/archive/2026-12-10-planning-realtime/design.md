# Design

## Context

`BudgetPlanningView` hoje re-renderiza a tela inteira via `renderState()` a cada alteração (o que causa os "recarregamentos" e instabilidade) e usa salvamento por botão ("Salvar categoria", "Salvar divisão"). Os pesos das semanas já são salvos automaticamente.

## Goals / Non-Goals

**Goals:**
- Interação fluida, sem re-render completo, com recálculo em tempo real.
- Um único ponto de persistência ("Salvar planejamento").
- Layout mais compacto/inline.
- Remoção de categoria no planejamento.

**Non-Goals:**
- Alterar as regras de cálculo (pesos, ritmo, distribuição) — apenas a forma de editar e persistir.

## Decisions

- **Modelo de estado em rascunho:** a view mantém um estado local (divisão + categorias + pesos) e, em `onChange`/`blur`, recalcula apenas os componentes derivados (resumos, saldo a distribuir, mapa do mês) via referências já mantidas no código (como os `*Refs` atuais), em vez de `renderState()`.
- **Salvamento em lote:** adicionar operação no use case que persiste divisão, categorias e pesos de uma vez, chamada pelo botão único "Salvar planejamento". Alternativa considerada: manter salvamentos parciais — rejeitada pelo pedido explícito de um único botão.
- **Remoção de categoria:** ação de remover (com confirmação) disponível apenas antes da consolidação, deletando a `BudgetCategory` do orçamento e recalculando os totais.
- **Design visual:** aplicar a skill `vaadin-frontend-design` e compactar os cards (títulos em linha, campos lado a lado, menos espaçamento vertical), reutilizando classes existentes do tema.

## Risks / Trade-offs

- [Estado em rascunho divergir do servidor] → persistência única no "Salvar planejamento" e re-leitura do estado em caso de erro.
- [Recálculo em tempo real custoso] → recalcular apenas os componentes derivados (não re-render tudo).
- [Remoção acidental de categoria] → confirmação explícita antes de remover.

## Migration Plan

Nenhuma migração de dados.
