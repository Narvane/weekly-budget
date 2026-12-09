# Design

## Context

Ver `proposal.md` - Why. O projeto segue ports and adapters: `BudgetStore` é a porta de saída, `BudgetPersistenceAdapter` usa `BudgetJpaRepository`, e os fluxos de tela são montados em `ApplicationConfiguration` como beans `prototype`. As tabelas filhas (`budget_category`, `budget_week`, `weekly_allocation`, `expense`, `account_balance_update`) já declaram `ON DELETE CASCADE` nas migrações `V2` e `V5`. Não existe operação de exclusão em nenhuma camada.

## Goals / Non-Goals

**Goals:**
- Excluir um orçamento e todos os dados vinculados por cascata.
- Confirmar a ação e atualizar a lista após o sucesso.
- Manter o padrão arquitetural dos demais casos de uso.

**Non-Goals:**
- Soft delete, lixeira ou restauração.
- Excluir orçamento a partir da tela de detalhes ou do acompanhamento (a entrada fica na lista da Home).
- Alterar as migrações ou o esquema do banco.

## Decisions

- **Novo caso de uso dedicado.** `DeleteBudgetUseCase` implementa `DeleteBudgetInputPort` e recebe `BudgetStore` + `DeleteBudgetOutputPort`. Alternativa considerada: adicionar `delete` ao `OpenBudgetUseCase`, rejeitada por misturar consulta e exclusão e por dificultar o teste isolado.
- **Cascata delegada ao banco.** `BudgetStore.delete(UUID id)` chama `repository.deleteById(id)`; o adapter não apaga filhos manualmente. As constraints `ON DELETE CASCADE` já são a fonte de verdade, e duplicar a exclusão na aplicação criaria dois caminhos para manter. Alternativa considerada: apagar filhos explicitamente nos stores, rejeitada por acoplamento e risco de esquecer uma tabela.
- **Ação na Home em um grupo de ações.** O botão "Abrir orçamento" e o novo botão de excluir ficam dentro de um `HorizontalLayout` que ocupa a última célula do grid `.budget-card`, preservando as colunas atuais. O excluir é um botão de ícone (`TRASH`) com `LUMO_TERTIARY` + `LUMO_ERROR` e rótulo acessível.
- **Confirmação destrutiva explícita.** O diálogo mostra o nome do orçamento, avisa que categorias, semanas, despesas e ajustes de saldo serão removidos e usa um botão de confirmar com `LUMO_PRIMARY` + `LUMO_ERROR`. Alternativa considerada: excluir direto pelo ícone, rejeitada por ser irreversível.
- **Resultado pelo presenter.** O presenter expõe sucesso ou erro; a view mostra a notificação, chama `refreshBudgets()` e fecha o diálogo somente no sucesso. O caso de uso valida a existência antes de excluir e devolve a mensagem "Orçamento não encontrado." quando necessário.

## Risks / Trade-offs

- [Exclusão acidental] → Confirmação com nome e aviso de cascata; botão de confirmar com estilo de erro.
- [Cascata depender do banco] → As migrações já estão aplicadas; validar em teste de integração ou manual que um orçamento com despesas e saldo some por completo.
- [Lista desatualizada] → `refreshBudgets()` depois do sucesso, no mesmo padrão da criação.
- [Apagar orçamento em acompanhamento] → Permitido por decisão de escopo, mas o aviso deixa claro que o histórico será perdido.

## Migration Plan

Sem migração. O esquema já suporta a cascata. Rollback é remover a ação da UI e o caso de uso; nenhum dado existente é alterado até a primeira exclusão.
