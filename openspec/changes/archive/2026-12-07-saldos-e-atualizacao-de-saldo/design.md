# Design

## Context

O acompanhamento atual (`BudgetMonitoringUseCase` e `BudgetMonitoringView`) calcula planejado, realizado e disponível por semana, mas o realizado da conta corrente é sempre zero. As despesas registradas pertencem apenas às categorias de poupança; a conta corrente é um valor planejado sem lançamentos. O orçamento tem salário de referência, mas não tem reserva nem saldos.

As specs principais de `budget-monitoring` e `weekly-budget-planning` já estão consolidadas. A nova capability `account-balances` define a reserva, os saldos e as atualizações de saldo. Ver `proposal.md` para a motivação.

Restrições que moldam o desenho:

- Clean Architecture: domínio, ports de entrada/saída, casos de uso, controllers/presenters e adaptadores JPA, com wiring explícito em `ApplicationConfiguration`.
- H2 em arquivo com Flyway e `ddl-auto=validate`; qualquer campo novo exige migração.
- Vaadin Flow no servidor; o campo monetário `BrMoneyField` não aceita valores negativos hoje.
- Não há testes automatizados; a verificação é manual.
- Gráficos, criação por contas e refino do planejamento ficam para mudanças futuras.

## Goals / Non-Goals

**Goals:**

- Adicionar reserva e os dois saldos com o menor conjunto de mudanças de modelo possível.
- Derivar o gasto livre de atualizações de saldo, sem criar lançamentos individuais.
- Manter a reconciliação `planejado = realizado + disponível` e `disponível = saldo poupança + saldo corrente`.
- Preservar as semanas independentes e as regras atuais de despesa.

**Non-Goals:**

- Gráficos e linha de tendência.
- Redesenhar a criação do orçamento ou transformar corrente/poupança em envelopes explícitos.
- Unificar categorias de conta corrente no planejamento (o acompanhamento já as trata como um envelope).
- Integração bancária, saldo negativo/cheque especial e conciliação automática.

## Decisions

### Envelopes derivados das categorias e reserva como campo

```
C = soma das categorias de conta corrente
X = soma das categorias de poupanca
R = reserva transferida (campo do orcamento)
S = salario de referencia

S = C + X + R + nao destinado
```

`C` e `X` continuam sendo consequência dos totais das categorias; a única informação nova no orçamento é `R`. Isso evita duas fontes de verdade entre "envelope digitado" e "soma das categorias" e permite que os orçamentos existentes continuem válidos com `R = 0`.

**Alternativa considerada:** guardar `currentAccountTarget` e `savingsTarget` como campos do orçamento. Rejeitada nesta mudança porque exigiria decidir agora como sincronizar envelope e categorias, assunto da mudança de criação/planejamento.

### Atualização de saldo como snapshot absoluto e datado

Novo record de domínio:

```java
AccountBalanceUpdate(UUID id, UUID budgetId, LocalDate effectiveOn,
                     BigDecimal balance, Instant createdAt)
```

Tabela `account_balance_update` com `budget_id`, `effective_on`, `balance` e `created_at`, índice por `(budget_id, effective_on)`. A atualização pertence a um único orçamento, só é aceita em `TRACKING` e com data em `[início, fim)`. O saldo é não negativo nesta versão, acompanhando a limitação do `BrMoneyField`; saldo negativo/cheque especial fica fora de escopo.

A atualização mais recente é a de maior `effective_on`; empate é resolvido por `created_at`. O saldo corrente inicial, quando não há atualização, é `C`.

**Alternativa considerada:** guardar um único saldo no orçamento. Rejeitada porque o histórico é necessário para reconhecer o gasto livre por semana e para os gráficos futuros.

### Gasto livre reconhecido na data da atualização, sem rateio

O caso de uso ordena as atualizações por data, agrupa por dia e usa a última atualização de cada dia. O delta do dia é:

```
primeiro dia:  delta = C - saldo do dia
demais dias:   delta = saldo observado anterior - saldo do dia
saldo corrente = saldo da ultima atualizacao (ou C)
```

Delta positivo é gasto livre; delta negativo é crédito líquido. Dias sem atualização não recebem gasto. As semanas somam os deltas cuja data cai no intervalo `[início, fim)`. Isso é uma escolha explícita: uma atualização depois de vários dias concentra o gasto naquele dia, e a tela deve deixar isso claro.

**Alternativa considerada:** ratear o delta entre os dias sem atualização. Rejeitada porque inventaria uma distribuição diária que o usuário não informou.

### Saldo da poupança derivado

```
saldo poupanca = X - despesas de poupanca
```

A reserva fica fora de `X`, então não é descontada de novo. O card mostra o saldo das categorias e a reserva como informação separada ("já transferida").

### Reconciliação do período

```
planejado = C + X
realizado = gasto livre reconhecido + despesas de poupanca
disponivel = planejado - realizado
           = saldo corrente + saldo poupanca
```

A reserva não entra em nenhum dos três; ela é um destino fora do acompanhamento. A soma dos deltas reconhecidos no período é `C - saldo corrente`, desde que a referência inicial seja `C` e as atualizações estejam dentro do período.

### Conta corrente como envelope único no acompanhamento

No acompanhamento, as categorias de conta corrente são somadas em um único envelope `C`. O bloco semanal mostra:

- planejado da semana;
- gasto livre reconhecido na semana;
- disponível da semana (`planejado - reconhecido`).

As linhas individuais de categoria de conta corrente, se existirem, continuam sem realizado individual. O planejamento ainda permite mais de uma; a mudança de criação/planejamento vai unificar. Dividir o gasto livre entre categorias seria arbitrário, porque o snapshot é da conta, não da categoria.

### Reserva no planejamento

`Budget` ganha `reserveAmount` com padrão zero. O caso de uso de planejamento ganha `updateReserve(budgetId, amount)`, que:

- exige orçamento editável (`requirePlanEditable`);
- exige `0 <= amount <= salaryReference`;
- salva e reapresenta o planejamento.

O resumo do planejamento passa a mostrar salário, reserva, total planejado e a diferença `S - totalPlanejado - reserva`. A reserva não cria categoria nem altera alocações. Como a página de planejamento não abre depois da consolidação (`beginPlanning` rejeita `TRACKING`), a reserva fica congelada sem lógica extra.

**Alternativa considerada:** colocar a reserva na criação do orçamento. Adiada para a mudança de criação por contas, que vai reorganizar o formulário.

### Contratos de aplicação

Novo fluxo, seguindo o padrão de despesas:

- `AccountBalanceUpdate` (domínio)
- `AccountBalanceStore` (output): `findByBudgetId`, `findById`, `save`, `delete`
- `BalanceUpdateInputPort`: `update(budgetId, updateId, effectiveOn, balance)`, `delete(budgetId, updateId)`
- `BalanceUpdateOutputPort` e `BalanceUpdatePresenter` com estado `(budgetId, updateId, message, error)`
- `BalanceUpdateUseCase`, `BalanceUpdateController`, `BalanceUpdateFlow`
- Wiring em `ApplicationConfiguration`

O `BudgetMonitoringUseCase` passa a receber `AccountBalanceStore` e calcula:

```java
record BalanceUpdateItem(UUID id, LocalDate effectiveOn, BigDecimal balance,
                         BigDecimal recognizedSpending)

record MonitoringView(..., BigDecimal reserveAmount, BigDecimal savingsBalance,
                      BigDecimal currentBalance, LocalDate lastBalanceUpdateDate,
                      List<BalanceUpdateItem> balanceUpdates, ...)

record WeekMonitoring(..., BigDecimal recognizedFreeSpending, ...)
```

`BudgetPlanningOutputPort.PlanningView` ganha `reserveAmount`; `BudgetPlanningInputPort` ganha `updateReserve`.

### Interface

- **Acompanhamento**: o grid de totais ganha cards de Saldo poupança, Saldo corrente e Reserva, além dos atuais. O card de saldo corrente tem a ação "Atualizar saldo" e mostra a data usada; sem atualização, indica "saldo inicial planejado".
- **Diálogo de atualização**: data, saldo, histórico em ordem decrescente, editar e remover. Após sucesso, reabre o acompanhamento e renderiza de novo, como o modal de despesas.
- **Semana**: o bloco de conta corrente ganha um resumo com planejado, gasto livre reconhecido e disponível. Sem atualização na semana, o reconhecido aparece como indisponível.
- **Planejamento**: o card de resumo ganha o campo de reserva e o botão de salvar; a diferença do salário passa a considerar a reserva.
- **CSS**: classes novas com prefixo `balance-*`/`monitoring-account-*`; `.week-card` e `.week-grid` do planejamento não são alteradas.

### Migração

`V5__add_reserve_and_balance_updates.sql`:

```sql
ALTER TABLE budget ADD COLUMN reserve_amount DECIMAL(14, 2) NOT NULL DEFAULT 0;
ALTER TABLE budget ADD CONSTRAINT ck_budget_reserve_non_negative CHECK (reserve_amount >= 0);

CREATE TABLE account_balance_update (
    id UUID PRIMARY KEY,
    budget_id UUID NOT NULL REFERENCES budget(id) ON DELETE CASCADE,
    effective_on DATE NOT NULL,
    balance DECIMAL(14, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_balance_update_non_negative CHECK (balance >= 0)
);
CREATE INDEX idx_balance_update_budget_date ON account_balance_update(budget_id, effective_on);
```

Orçamentos existentes recebem reserva zero e nenhuma atualização; o saldo corrente passa a ser o total planejado de conta corrente.

## Risks / Trade-offs

- [Atualizações esparsas concentram o gasto em um dia] -> a tela indica a data da atualização e a spec proíbe rateio; os gráficos futuros devem repetir essa nota.
- [Mais de uma categoria de conta corrente] -> o acompanhamento soma tudo em um envelope; o planejamento continua exibindo as categorias individuais até a mudança de criação.
- [Saldo negativo/cheque especial não suportado] -> o campo e o domínio exigem saldo não negativo; se a conta ficar negativa, a funcionalidade precisará de ajuste futuro.
- [Editar/remover atualização muda o passado] -> o histórico é derivado e recalculado na leitura; não há trilha de auditoria.
- [Reconciliação depende de a referência inicial ser `C`] -> se o saldo real no início do período for diferente, a pessoa deve registrar uma atualização no primeiro dia.
- [Sem testes automatizados] -> checklist manual cobrindo sem atualização, uma atualização, várias semanas, delta negativo, edição/remoção, reserva zero e reserva positiva.

## Migration Plan

1. Aplicar a migração `V5` e ajustar `Budget`, `BudgetJpaEntity` e o adaptador de persistência.
2. Criar o record, a tabela/adaptador, o store e o fluxo de atualização de saldo.
3. Estender o caso de uso e o output port do acompanhamento; ajustar a view e o CSS.
4. Adicionar `reserveAmount` ao planejamento, ao input/output port e à view.
5. Compilar, empacotar e validar manualmente os cenários da spec.

Rollback: reverter os arquivos e remover a migração `V5` em ambiente local; não há integração externa nem dado derivado persistido além das atualizações.

## Open Questions

Nenhuma. A atribuição do gasto livre à data da atualização, a conta corrente como envelope único no acompanhamento e a reserva como campo do orçamento foram decididas.
