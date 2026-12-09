# Proposal

## Why

Hoje não existe forma de remover um orçamento: a lista só cresce e não há como descartar rascunhos, períodos de teste ou orçamentos encerrados. O banco já remove categorias, semanas, despesas e atualizações de saldo em cascata, mas falta a operação na aplicação e a ação na tela.

## What Changes

- Adicionar a operação de excluir orçamento em todas as camadas, com verificação de existência.
- Expor uma ação de excluir em cada card da lista de orçamentos, com confirmação que mostra o nome do orçamento e avisa que os dados vinculados serão removidos.
- Atualizar a lista e mostrar uma notificação após a exclusão.
- Permitir a exclusão em qualquer etapa do orçamento, sempre mediante confirmação.
- Adicionar teste unitário do caso de uso para sucesso e orçamento não encontrado.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `budget-lifecycle`: passa a cobrir a exclusão de um orçamento e dos dados vinculados, com confirmação e atualização da lista.

## Impact

- **Backend**: `BudgetStore`, `BudgetPersistenceAdapter`, novo `DeleteBudgetInputPort`, `DeleteBudgetUseCase`, output port/presenter, controller, flow e bean em `ApplicationConfiguration`.
- **Interface**: `HomeView` e CSS do card de orçamento.
- **Banco**: sem migração; as tabelas filhas já usam `ON DELETE CASCADE`.
- **Independente** dos ajustes do acompanhamento; pode ser implementado em paralelo.
