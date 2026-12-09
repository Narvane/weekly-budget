# Tasks

## 1. Domínio e migração

- [x] 1.1 Adicionar `reserveAmount` ao record `Budget`, com validação de valor não negativo e escala de duas casas, preservando o valor em `withStage` e `withWeekBoundaryMode` e criando `withReserve`; verificar que `mvn -q -DskipTests compile` passa e que todos os construtores de `Budget` foram atualizados.
- [x] 1.2 Criar o record `AccountBalanceUpdate` com identificador, orçamento, data, saldo não negativo e instante de criação; verificar que `mvn -q -DskipTests compile` passa e que valores negativos são rejeitados.
- [x] 1.3 Criar a migração `V5__add_reserve_and_balance_updates.sql` com a coluna `reserve_amount`, a tabela `account_balance_update` e os índices/constraints; verificar iniciando a aplicação e confirmando que a migração é aplicada sem erro.

## 2. Persistência

- [x] 2.1 Criar `AccountBalanceUpdateJpaEntity`, o repositório JPA e o adaptador que implementa `AccountBalanceStore` (`findByBudgetId`, `findById`, `save`, `delete`); verificar que a aplicação inicia com o contexto Spring completo.
- [x] 2.2 Atualizar `BudgetJpaEntity` e `BudgetPersistenceAdapter` para mapear `reserveAmount`; verificar que um orçamento antigo carrega com reserva zero e que salvar e reler preserva o valor.

## 3. Fluxo de atualização de saldo

- [x] 3.1 Criar `BalanceUpdateInputPort`, `BalanceUpdateOutputPort` e `BalanceUpdateUseCase` com as validações de orçamento em acompanhamento, data dentro do período, saldo não negativo e atualização pertencente ao orçamento; verificar que `mvn -q -DskipTests compile` passa.
- [x] 3.2 Criar `BalanceUpdateController`, `BalanceUpdatePresenter` e `BalanceUpdateFlow`; verificar que o padrão de estado `(budgetId, updateId, message, error)` reproduz o comportamento do fluxo de despesas.
- [x] 3.3 Registrar o novo store, caso de uso, controller, presenter e flow em `ApplicationConfiguration`; verificar que a aplicação inicia sem erro de injeção de dependência.

## 4. Cálculo no acompanhamento

- [x] 4.1 Estender `BudgetMonitoringOutputPort` com `reserveAmount`, `savingsBalance`, `currentBalance`, `lastBalanceUpdateDate`, `balanceUpdates`, `recognizedFreeSpending` por semana e o record `BalanceUpdateItem`; verificar que `mvn -q -DskipTests compile` passa e que todas as construções dos records foram ajustadas.
- [x] 4.2 Injetar `AccountBalanceStore` no `BudgetMonitoringUseCase` e calcular o saldo da poupança, o saldo corrente, a data da última atualização e o gasto livre reconhecido por dia e por semana, usando `C` como referência inicial e a última atualização de cada dia; verificar que a soma dos deltas do período é igual a `C - saldo corrente`.
- [x] 4.3 Ajustar o realizado e o disponível do período para incluir o gasto livre reconhecido e preservar a reconciliação `planejado = realizado + disponível` e `disponível = saldo poupança + saldo corrente`; verificar com um orçamento de exemplo que os três totais fecham.
- [x] 4.4 Calcular o disponível semanal da conta corrente como planejado da semana menos o gasto livre reconhecido naquela semana, mantendo as linhas individuais de categoria de conta corrente sem realizado; verificar que uma semana sem atualização mantém o disponível igual ao planejado.

## 5. Interface do acompanhamento

- [x] 5.1 Adicionar ao topo do acompanhamento os cards de Saldo poupança, Saldo corrente e Reserva, com a data da última atualização e o estado de saldo inicial; verificar visualmente com um orçamento sem atualizações e com outro com atualizações.
- [x] 5.2 Implementar o diálogo de atualização de saldo com data, saldo, histórico, edição e remoção, reutilizando `BalanceUpdateFlow` e recarregando o acompanhamento após sucesso; verificar que registrar, editar e remover atualiza os cards e o gasto livre.
- [x] 5.3 Adicionar o resumo de conta corrente dentro de cada semana (planejado, gasto livre reconhecido e disponível) e ajustar o CSS com classes próprias, sem alterar `.week-card` e `.week-grid`; verificar uma semana com atualização, uma sem atualização e uma encerrada.
- [x] 5.4 Exibir a mensagem de validação no diálogo quando a data estiver fora do período ou o saldo for inválido, mantendo os dados atuais; verificar que nenhuma atualização é gravada nesses casos.

## 6. Reserva no planejamento

- [x] 6.1 Adicionar `reserveAmount` ao `BudgetPlanningOutputPort.PlanningView` e `updateReserve` ao `BudgetPlanningInputPort` e ao `BudgetPlanningUseCase`, validando `0 <= reserva <= salário` e exigindo orçamento editável; verificar que `mvn -q -DskipTests compile` passa.
- [x] 6.2 Adicionar o campo de reserva e o botão de salvar ao resumo do `BudgetPlanningView`, com a diferença do salário calculada como `salário - total planejado - reserva`; verificar que a reserva é salva, que o saldo não destinado muda e que nenhuma categoria ou semana é criada.
- [x] 6.3 Verificar os casos de reserva negativa e reserva maior que o salário, confirmando que a mensagem aparece e o valor anterior é mantido; verificar também que a reserva não pode ser alterada depois da consolidação.

## 7. Verificação integrada

- [x] 7.1 Executar `mvn -q -DskipTests compile` e `mvn -DskipTests package`; verificar que o JAR inicia e que as rotas de orçamento, planejamento e acompanhamento continuam acessíveis.
- [x] 7.2 Executar o checklist manual da spec: sem atualização, uma atualização, várias semanas, duas atualizações no mesmo dia, delta negativo, edição e remoção, reserva zero e reserva positiva, e reconciliação dos totais.
- [x] 7.3 Executar `openspec validate saldos-e-atualizacao-de-saldo --strict` e `openspec validate --specs`; verificar que a mudança e as specs principais continuam válidas.

## Workflow follow-up

- Arquivar esta mudança depois da revisão e da verificação manual.
- Conferir as specs principais de `account-balances`, `budget-monitoring` e `weekly-budget-planning` depois do arquivamento.
