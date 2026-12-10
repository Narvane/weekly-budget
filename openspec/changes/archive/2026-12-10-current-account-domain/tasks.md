# Tasks

## 1. Domínio

- [x] 1.1 Remover `accountType` de `BudgetCategory` e ajustar `AccountType`/referências, e verificar com compilação e testes de domínio que não há mais categoria de conta corrente

## 2. Migração

- [x] 2.1 Criar migração Flyway V7 removendo categorias de conta corrente e a coluna `account_type`, e verificar que a aplicação sobe e lê `current_account_amount` corretamente

## 3. Fluxo de criação

- [x] 3.1 Ajustar `CreateBudgetUseCase` para não criar categoria de conta corrente e verificar que um novo orçamento nasce com o campo de conta corrente e somente categorias de poupança

## 4. Planejamento

- [x] 4.1 Ajustar `BudgetPlanningView` para que a conta corrente seja apenas o campo da divisão do salário (sem card de categoria), e verificar que a tela não lista "conta corrente" como categoria

## 5. Acompanhamento

- [x] 5.1 Ajustar `BudgetMonitoringUseCase`/`BudgetMonitoringView` para que o bloco de conta corrente derive do campo do orçamento (planejado conforme os pesos semanais), e verificar que o bloco mostra planejado, reconhecido e disponível reconciliados

## 6. Categorias padrão

- [x] 6.1 Remover a categoria padrão "gastos livres" e o seletor de tipo em `CategorySettingsView`, e verificar que os templates passam a ser somente de poupança
