# Tasks

## 1. Domínio, persistência e criação

- [x] 1.1 Adicionar `currentAccountAmount` ao record `Budget`, com validação de conta corrente e reserva dentro do salário, e criar `withSplit`; verificar que `mvn -q -DskipTests compile` passa e que os valores são preservados em `withStage` e `withWeekBoundaryMode`.
- [x] 1.2 Criar a migração `V6__add_current_account_amount.sql` com a coluna, o preenchimento a partir das categorias de conta corrente e a constraint de não negativo; atualizar `BudgetJpaEntity` e o adaptador; verificar que um orçamento antigo carrega com a conta corrente preenchida.
- [x] 1.3 Atualizar `CreateBudgetCommand`, `CreateBudgetController` e `CreateBudgetUseCase` para receber conta corrente e reserva; verificar que `mvn -q -DskipTests compile` passa.
- [x] 1.4 Adicionar os campos de conta corrente e reserva ao diálogo de criação, com prévia de poupança/disponível e validação de valores opcionais; verificar criação com divisão, sem divisão e com valores inválidos.

## 2. Planejamento por contas

- [x] 2.1 Adicionar `updateSplit` ao `BudgetPlanningInputPort` e ao `BudgetPlanningUseCase`, validando conta corrente e reserva, atualizando o total da categoria de conta corrente e redistribuindo suas semanas; verificar uma categoria, mais de uma e nenhuma.
- [x] 2.2 Adicionar `currentAccountAmount` ao `BudgetPlanningOutputPort.PlanningView` e montar o card de divisão do salário com conta corrente, poupança, reserva, disponível, distribuído e não distribuído; verificar que salvar atualiza os valores e que os erros mantêm a divisão anterior.
- [x] 2.3 Tornar o total da categoria de conta corrente somente leitura, separar a conta corrente das categorias de poupança e manter o ajuste de pesos das semanas; verificar que os pesos continuam recalculando as parcelas.
- [x] 2.4 Adicionar o resumo semanal com total, conta corrente e poupança por semana; verificar que ele muda ao alterar total de categoria e peso de semana.
- [x] 2.5 Adicionar o CSS do card de divisão e do resumo semanal, sem alterar `.week-card`/`.week-grid`; verificar visualmente em largura normal e reduzida.

## 3. Categoria padrão única

- [x] 3.1 Validar no `CategoryTemplateUseCase` que só existe uma categoria padrão de conta corrente; verificar que adicionar a segunda mostra erro e que a primeira continua editável.

## 4. Verificação

- [x] 4.1 Executar `mvn -q -DskipTests compile`, `mvn -DskipTests package` e abrir o JAR; verificar que criação, planejamento e acompanhamento continuam acessíveis.
- [x] 4.2 Executar o checklist manual: criação com e sem divisão, conta corrente maior que salário, reserva maior que poupança, edição da divisão, conta corrente única, resumo semanal, pesos e consolidação.
- [x] 4.3 Executar `openspec validate criacao-e-planejamento-por-contas --strict` e `openspec validate --specs`; verificar que a mudança e as specs principais continuam válidas.

## Workflow follow-up

- Arquivar esta mudança depois da revisão e da verificação manual.
- Conferir as specs principais de `budget-lifecycle` e `weekly-budget-planning` depois do arquivamento.
