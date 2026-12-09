# Proposal

## Why

O planejamento já mostra a divisão do salário e o resumo semanal, mas ainda não destaca a semana atual, não mostra o ritmo diário e deixa o aviso de poupança não distribuída escondido em um card. As ações principais ficam só no fim da página, e o botão "Salvar e sair" sugere um salvamento manual que não existe: as alterações já são persistidas a cada ajuste.

## What Changes

- Destacar a **semana atual** no resumo semanal e nos cards de semana das categorias.
- Adicionar a **sugestão diária** de cada semana ao resumo semanal (total planejado dividido pelos dias).
- Exibir um **aviso destacado** quando a poupança distribuída for diferente do disponível, incluindo o aviso na confirmação de consolidação.
- Levar as ações principais para o **topo** da página, mantendo também no fim, e renomear "Salvar e sair" para "Voltar para orçamentos".
- Informar que as alterações são **salvas automaticamente**.
- Ajustar o CSS desses estados e da barra de ações.
- Não alterar domínio, persistência, cálculo de saldos, acompanhamento ou gráficos.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `weekly-budget-planning`: o planejamento passa a destacar a semana atual, mostrar sugestão diária, avisar sobre poupança não distribuída e manter as ações principais acessíveis.

## Impact

- **Interface**: `BudgetPlanningView` ganha o relógio para identificar a semana atual, o aviso de poupança, a sugestão diária, a barra de ações no topo e o texto de salvamento automático.
- **CSS**: classes para semana atual, aviso e barra de ações.
- **Sem migração, sem dependência nova e sem mudança de regra de negócio.**
