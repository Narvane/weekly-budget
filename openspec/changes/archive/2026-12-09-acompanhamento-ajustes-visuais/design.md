# Design

## Context

Ver `proposal.md` - Why. O card da semana (`.monitoring-week`) é um layout vertical com padding; dentro dele, `.monitoring-week-metrics` e `.monitoring-account-summary` usam `width: 100%` somado a padding e borda sem `box-sizing: border-box`. O resumo da conta corrente ainda fica aninhado em `.monitoring-block`, o que torna o estouro mais visível no fim do card. Os cards de totais são `VerticalLayout` com a classe `.metric-card`, e o card de saldo corrente contém um botão extra que altera a altura interna.

## Goals / Non-Goals

**Goals:**
- Conter todo o conteúdo dentro do card da semana em qualquer largura suportada.
- Fazer os cards de totais manterem altura e hierarquia visual consistentes.
- Corrigir os dois ícones enganosos do planejamento.

**Non-Goals:**
- Remover o botão de saldo do card (isso pertence a `despesas-acompanhamento`).
- Alterar cálculo, dados ou qualquer fluxo de negócio.

## Decisions

- **`box-sizing: border-box` e `min-width: 0` nos blocos internos da semana.** Aplicar em `.monitoring-week-metrics`, `.monitoring-account-summary` e no contêiner `.monitoring-block`, em vez de reduzir padding ou esconder overflow. Assim o padding passa a fazer parte da largura e o conteúdo pode encolher sem cortar informação. Alternativa considerada: `overflow: hidden` no card, rejeitada por esconder conteúdo em vez de corrigir o dimensionamento.
- **Alinhamento por stretch do grid, sem altura fixa.** Manter `.summary-grid` com `align-items: stretch` e garantir que `.metric-card` ocupe a altura da linha. Não usar altura fixa, para não cortar valores longos nem quebrar em telas estreitas. O card de saldo corrente continua com o botão até o próximo change; o grid apenas iguala a altura dos vizinhos.
- **Ícones pelos nomes semânticos do `VaadinIcon`.** `ARROW_LEFT` para voltar (o mesmo já usado no botão "Orçamentos" do topo) e `CHECK` para consolidar. Alternativa de remover o botão duplicado de voltar foi descartada para não ampliar o escopo.

## Risks / Trade-offs

- [Regra de mídia existente para telas estreitas] → Verificar 360 px, 768 px e a largura máxima de 1240 px depois do ajuste, confirmando que não há rolagem horizontal.
- [Conteúdo interno com valores longos] → Testar com valores monetários grandes; o `min-width: 0` permite encolher, e o `overflow-wrap` já existente nos cards evita corte.
- [Alinhamento depender do botão no card de saldo] → O grid iguala alturas independentemente do botão; a remoção posterior não deve quebrar o alinhamento.

## Migration Plan

Sem migração. Alteração apenas de CSS e de ícones; rollback é reverter os arquivos.
