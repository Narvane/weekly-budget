# Design

## Context

O planejamento já exibe a divisão do salário, o resumo semanal e os cards por categoria. A view é montada em `BudgetPlanningView` e recalcula tudo em `renderState`. As alterações são persistidas a cada ação (salvar divisão, salvar categoria, ajustar peso); não existe um "salvar" manual.

Ver `proposal.md` para a motivação. A spec principal de `weekly-budget-planning` já existe.

Restrições:

- Não há mudança de domínio, persistência ou cálculo.
- O planejamento já é congelado após a consolidação.
- A tela precisa continuar funcionando em largura reduzida.
- Não há testes automatizados.

## Goals / Non-Goals

**Goals:**

- Destacar a semana atual com o mesmo vocabulário visual do acompanhamento.
- Mostrar o ritmo diário planejado no resumo semanal.
- Tornar o aviso de poupança não distribuída visível e presente na consolidação.
- Deixar as ações principais acessíveis e o salvamento automático explícito.

**Non-Goals:**

- Alterar a divisão, os totais, os pesos ou a consolidação.
- Adicionar gráficos ao planejamento.
- Mudar a tela de acompanhamento ou o CSS compartilhado de `.week-card`/`.week-grid`.

## Decisions

### Semana atual via Clock

`BudgetPlanningView` recebe `Clock` no construtor (o bean já existe em `ApplicationConfiguration`). A data é calculada uma vez por render:

```java
LocalDate today = LocalDate.now(clock);
boolean current = !today.isBefore(start) && today.isBefore(endExclusive);
```

Quando verdadeiro, o card da semana e o card do resumo semanal recebem a classe `planning-current-week` e um `Badge("Semana atual", CALENDAR)` ao lado do título. Nenhuma semana é destacada se a data estiver fora do período.

### Sugestão diária no resumo

Cada `WeekSummary` já tem o total planejado e as datas. A sugestão diária é:

```text
total / quantidade de dias da semana
```

O valor é arredondado a centavos e exibido como uma linha adicional no card do resumo. A sugestão é do plano completo, não do disponível restante; o planejamento não tem gasto realizado.

### Aviso de poupança

`renderState` já calcula `unallocated = disponível - distribuído`. A view guarda o último valor em `lastUnallocated` e atualiza um `Paragraph` de aviso:

- `unallocated > 0`: "Ainda há R$ X não distribuído na poupança."
- `unallocated < 0`: "As categorias passam do disponível em R$ X."
- `unallocated == 0`: aviso oculto.

A confirmação de consolidação lê `lastUnallocated` e, se diferente de zero, adiciona o mesmo aviso ao diálogo antes da mensagem de congelamento. O aviso é informativo; o botão de consolidar continua habilitado.

### Ações no topo e no fim

O método `actions()` já monta a linha de ações. Ele passa a ser chamado duas vezes: logo abaixo do cabeçalho e no fim da página. O botão "Salvar e sair" é renomeado para "Voltar para orçamentos", porque as alterações são automáticas. Uma nota `soft-note` informa: "As alterações são salvas automaticamente ao ajustar a divisão, as categorias e os pesos."

A duplicação de ações é intencional: o topo evita rolagem e o fim atende quem terminou a revisão das categorias.

### CSS

Classes novas, sem alterar `.week-card`/`.week-grid`:

- `.planning-current-week`: borda e fundo de destaque, no mesmo tom do acompanhamento.
- `.planning-warning`: aviso amarelo para valor não distribuído.
- `.planning-warning-danger`: aviso vermelho para categorias acima do disponível.
- `.planning-action-bar`: largura total e alinhamento das ações no topo.

## Risks / Trade-offs

- [Semana atual fora do período] -> nenhum destaque, comportamento esperado.
- [Aviso não bloqueia a consolidação] -> a pessoa pode consolidar com poupança não distribuída; o aviso aparece no diálogo e no card.
- [Ações duplicadas] -> o topo e o fim usam os mesmos handlers; não há estado duplicado.
- [CSS compartilhado] -> as classes novas são específicas do planejamento e não alteram o acompanhamento.
- [Sem testes automatizados] -> checklist manual de semana atual, sugestão, aviso, diálogo e ações.

## Migration Plan

1. Injetar `Clock` na view e adicionar o destaque da semana atual.
2. Adicionar a sugestão diária ao resumo.
3. Adicionar o aviso e a mensagem na consolidação.
4. Adicionar a barra de ações no topo, renomear o botão e incluir a nota de salvamento.
5. Ajustar o CSS e validar no navegador.

Rollback: reverter a view e o CSS; sem migração de banco.

## Open Questions

Nenhuma. O refino é visual e de leitura, sem mudança de regra de negócio.
