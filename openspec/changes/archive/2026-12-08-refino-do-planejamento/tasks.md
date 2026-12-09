# Tasks

## 1. Semana atual e ritmo

- [x] 1.1 Injetar `Clock` no `BudgetPlanningView`, calcular a data atual e destacar a semana correspondente no resumo semanal e nos cards de semana das categorias com badge e classe própria; verificar que uma semana fora do período não recebe destaque.
- [x] 1.2 Adicionar a sugestão diária ao card do resumo semanal como total planejado dividido pelos dias da semana; verificar que ela muda ao alterar total ou peso e que uma semana zerada mostra zero.

## 2. Aviso e ações

- [x] 2.1 Calcular e guardar o valor não distribuído no `renderState`, exibir aviso amarelo quando faltar distribuir e vermelho quando as categorias passarem do disponível; verificar os três estados (positivo, negativo e zero).
- [x] 2.2 Incluir o aviso de poupança não distribuída na confirmação de consolidação sem bloquear o botão de consolidar; verificar que o diálogo mostra o texto quando há diferença.
- [x] 2.3 Adicionar a barra de ações no topo, manter a do fim, renomear "Salvar e sair" para "Voltar para orçamentos" e incluir a nota de salvamento automático; verificar as duas posições e a navegação.

## 3. Estilo e verificação

- [x] 3.1 Adicionar o CSS de `.planning-current-week`, `.planning-warning`, `.planning-warning-danger` e `.planning-action-bar`, sem alterar `.week-card`/`.week-grid`; verificar visualmente em largura normal e reduzida.
- [x] 3.2 Executar `mvn -q -DskipTests compile`, `mvn -DskipTests package` e abrir o JAR; verificar planejamento, acompanhamento e gráficos sem erro.
- [x] 3.3 Executar o checklist manual: semana atual, semana fora do período, sugestão diária, aviso positivo/negativo/zero, aviso na consolidação, ações no topo/fim e salvamento automático.
- [x] 3.4 Executar `openspec validate refino-do-planejamento --strict` e `openspec validate --specs`; verificar que a mudança e as specs principais continuam válidas.

## Workflow follow-up

- Arquivar esta mudança depois da revisão e da verificação manual.
- Conferir a spec principal de `weekly-budget-planning` depois do arquivamento.
