# Design

## Context

`BudgetPlanningUseCase.changeWeekBoundaryMode` hoje reconstrói as semanas e devolve os pesos para 100%, mas não reseta os valores das categorias e a tela não reflete a mudança de forma confiável.

## Goals / Non-Goals

**Goals:**
- Reset completo e determinístico ao trocar o modo.
- Confirmação sempre, por ser destrutivo.
- Atualização imediata da tela.

**Non-Goals:**
- Redesenhar a tela de planejamento (pertence a `planning-realtime`).

## Decisions

- **Semântica do reset:** "estado inicial" = reaplicar a inicialização do planejamento (valores padrão das categorias redistribuídos por dias, pesos 100%), equivalente a abrir o orçamento pela primeira vez. Alternativa considerada: zerar todos os valores — rejeitada por não corresponder a "abrir pela primeira vez", que preenche com os padrões.
- **Confirmação sempre:** hoje a confirmação só aparece quando há pesos != 100%. Passa a ser obrigatória, pois o reset agora também apaga valores.
- **Aplicação atômica:** a mudança de modo + reset acontece em uma única operação no use case, para evitar estado intermediário inconsistente.

## Risks / Trade-offs

- [Reset apagar trabalho não salvo] → mitigado pela confirmação explícita que informa a perda de valores.
- [Interpretação de "estado inicial" divergir do desejado] → se o usuário preferir zerar (em vez de reaplicar padrões), é um ajuste pontual no use case, sem mudar a spec de comportamento.

## Migration Plan

Nenhuma migração de dados.
