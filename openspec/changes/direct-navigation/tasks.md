# Tasks

## 1. Navegação

- [x] 1.1 Alterar o botão "Abrir orçamento" em `HomeView` para navegar direto a `planning` ou `tracking` conforme o estágio, e verificar que abrir um rascunho cai no planejamento e um consolidado no acompanhamento
- [x] 1.2 Mover a transição `beginPlanning` para o `beforeEnter` de `BudgetPlanningView`, verificando que um orçamento `CREATED` é aberto já em planejamento

## 2. Remoção da tela intermediária

- [x] 2.1 Remover `BudgetResumeView` e a rota `budget/:budgetId`, e verificar que a navegação pela lista funciona sem a tela de resumo (grep por `BudgetResumeView` e por `budget/" + budgetId` deve retornar vazio)
