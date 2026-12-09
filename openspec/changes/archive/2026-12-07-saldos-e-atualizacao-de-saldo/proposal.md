# Proposal

## Why

O acompanhamento atual mostra o gasto livre como zero e não conhece o saldo real da conta corrente nem o da poupança. Com isso, o "disponível" do período não representa o dinheiro que existe, e o gasto livre fica invisível. Atualizar o saldo da conta é mais leve do que lançar cada compra e já entrega a informação necessária para acompanhar o período.

## What Changes

- Adicionar ao orçamento a **reserva transferida**: um valor que sai da poupança para outros fundos, não vira categoria e reduz o salário disponível para planejamento.
- Adicionar **atualizações de saldo da conta corrente**: snapshots absolutos e datados, com histórico, edição e remoção.
- Derivar o **gasto livre** da diferença entre o saldo observado anterior e o novo, reconhecendo o valor na data da atualização, sem rateio entre dias não observados.
- Exibir no topo do acompanhamento o **saldo da poupança**, o **saldo da conta corrente**, a **reserva** e a reconciliação com planejado, realizado e disponível.
- Tratar a conta corrente como um **único envelope** no acompanhamento semanal, mostrando o gasto livre reconhecido na semana.
- Permitir informar a **reserva** na etapa de planejamento, antes da consolidação.
- Manter fora desta mudança os gráficos, a criação por contas e o refino geral do planejamento.

## Capabilities

### New Capabilities

- `account-balances`: reserva do período, saldo da poupança, saldo da conta corrente, atualizações de saldo e reconhecimento do gasto livre.

### Modified Capabilities

- `budget-monitoring`: o acompanhamento passa a exibir os dois saldos, a reserva e o gasto livre reconhecido por semana.
- `weekly-budget-planning`: o planejamento passa a permitir informar a reserva transferida antes da consolidação.

## Impact

- **Domínio**: `Budget` ganha `reserveAmount`; novo record `AccountBalanceUpdate`.
- **Persistência**: nova migração `V5` com a coluna de reserva e a tabela de atualizações de saldo; novos adaptadores JPA.
- **Aplicação**: novo port/store de atualizações de saldo, novo caso de uso de atualização, extensão do caso de uso de acompanhamento e do planejamento.
- **Interface**: cards de saldo e reserva no acompanhamento, diálogo de atualização de saldo, resumo de conta corrente por semana e campo de reserva no planejamento; CSS novo com prefixo próprio.
- **Dados existentes**: orçamentos antigos recebem reserva zero e nenhuma atualização; o saldo corrente inicial é o total planejado da conta corrente.
- **Fora de escopo**: gráficos, criação do orçamento por contas, mudança da regra de despesas de poupança, API externa.
