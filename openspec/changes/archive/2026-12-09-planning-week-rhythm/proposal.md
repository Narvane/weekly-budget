# Proposal

## Why

Ajustar o peso de uma semana com `+`/`−` recria hoje a tela inteira: a página pula, o foco do teclado se perde, textos ainda não salvos são descartados e cliques rápidos são engolidos. Ao mesmo tempo, o planejamento não mostra se a semana está apertada, equilibrada ou folgada — nem dentro de uma categoria, nem no mês como um todo. O resultado é uma tela difícil de operar e um ritmo semanal que só aparece nos números.

## What Changes

- **Ajuste de peso sem re-render total:** atualizar somente os valores da categoria clicada e do resumo semanal, preservando posição de rolagem, foco do teclado, textos digitados e cliques rápidos.
- **Ritmo por categoria:** classificar cada semana comparando seu valor diário com a média diária da própria categoria, em cinco níveis (muito apertada, apertada, equilibrada, folgada, muito folgada), com cor, seta, rótulo e legenda.
- **Ritmo do mês no topo:** somar todas as categorias semana a semana (semana 1 de todas, semana 2 de todas, etc.) e classificar o total planejado de cada semana contra a média diária do período.
- **Mapa do mês:** faixa compacta com as semanas e suas cores para leitura rápida de equilíbrio ou altos e baixos.
- **Controle de peso como stepper:** `[−] Peso N% [+]`, com `−` desabilitado no mínimo e tooltip de ±10%.
- **Semana atual:** destaque por anel/badge neutro, reservando o preenchimento para a intensidade do ritmo.
- **Usabilidade da tela:** corrigir o alinhamento do heading de poupança, usar grade 2×2 em larguras médias, avisar antes de trocar o modo de borda das semanas (que hoje zera os pesos) e alinhar a mensagem de salvamento automático com o comportamento real.
- **Acessibilidade:** a cor nunca comunica sozinha; cada card tem seta e rótulo, e a mudança de valor é anunciada por `aria-live`.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `weekly-budget-planning`: acrescenta a representação visual do ritmo semanal por categoria e no agregado do mês, muda o ajuste de peso para atualização in-place com preservação de foco/rolagem e ajusta o resumo semanal e a mensagem de salvamento.

## Impact

- `src/main/java/br/com/narvane/adapters/input/view/BudgetPlanningView.java` — atualização in-place, stepper, mapa do mês, acessibilidade e ajustes de layout.
- `src/main/frontend/styles/narvane.css` — tokens de ritmo, estados da semana atual, grade responsiva e heading.
- `openspec/specs/weekly-budget-planning/spec.md` — requisito de ritmo e ajustes no resumo/comportamento de ajuste.
- Sem alteração de modelo de dados, persistência ou API: os cálculos de distribuição existentes continuam sendo a fonte da verdade.
