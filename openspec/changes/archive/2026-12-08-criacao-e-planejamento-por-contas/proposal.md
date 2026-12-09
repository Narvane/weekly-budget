# Proposal

## Why

O acompanhamento agora trabalha com conta corrente, poupança e reserva, mas a criação e o planejamento ainda tratam o salário como um valor único e a conta corrente como mais uma categoria. Isso esconde a divisão real do dinheiro e dificulta ver se as categorias de poupança cabem no que foi destinado a elas.

## What Changes

- Guardar no orçamento o valor da **conta corrente**; a **poupança** passa a ser derivada do salário menos a conta corrente.
- Na criação, permitir informar **conta corrente** e **reserva** além do salário, validando que a soma não ultrapassa o salário e que a reserva cabe na poupança. Os campos podem ficar em zero e ser ajustados no planejamento.
- No planejamento, substituir o resumo de salário e o card de reserva por uma **divisão do salário**: conta corrente, poupança, reserva e disponível para as categorias de poupança.
- Definir o total da **categoria única de conta corrente** pela divisão do salário; o card da conta corrente fica somente leitura no total e mantém o ajuste de pesos das semanas.
- Mostrar quanto da poupança já está **distribuído nas categorias** e quanto está **não distribuído**.
- Adicionar um **resumo das semanas** no planejamento, com total planejado, conta corrente e poupança por semana.
- Impedir a criação de uma segunda categoria padrão de conta corrente.
- Manter fora de escopo mudanças no acompanhamento, nos gráficos e na atualização de saldo.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `budget-lifecycle`: a criação passa a aceitar a divisão inicial entre conta corrente e reserva, com a poupança derivada e validada.
- `weekly-budget-planning`: o planejamento passa a editar a divisão do salário, tratar a conta corrente como categoria única e exibir o resumo semanal.

## Impact

- **Domínio**: `Budget` ganha `currentAccountAmount`; `Budget.create` e `withSplit` passam a receber conta corrente e reserva.
- **Persistência**: migração `V6` adiciona a coluna e preenche orçamentos existentes com a soma das categorias de conta corrente.
- **Criação**: `CreateBudgetCommand`, controller, caso de uso e diálogo de criação ganham os dois valores.
- **Planejamento**: input/output port, caso de uso e view ganham a divisão; o card da conta corrente deixa de editar o total; novo resumo semanal.
- **Categorias padrão**: validação de uma única categoria de conta corrente.
- **Sem mudanças** no acompanhamento, gráficos, atualização de saldo ou dependências.
