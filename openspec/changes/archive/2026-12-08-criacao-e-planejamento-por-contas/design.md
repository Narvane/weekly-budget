# Design

## Context

O orçamento já guarda `salaryReference` e `reserveAmount`; a conta corrente é uma categoria com `AccountType.CURRENT_ACCOUNT`, e a poupança é a soma das categorias `SAVINGS`. O acompanhamento usa esses valores para calcular os saldos e os gráficos, mas a criação só pergunta o salário e o planejamento trata a conta corrente como mais uma categoria editável.

Ver `proposal.md` para a motivação. As specs principais de `budget-lifecycle` e `weekly-budget-planning` já existem.

Restrições:

- O template padrão tem uma única categoria de conta corrente ("Gastos livres").
- A distribuição semanal é por categoria e preserva o total ao ajustar pesos.
- O planejamento é congelado depois da consolidação.
- A migração precisa preservar orçamentos existentes.
- Não há testes automatizados.

## Goals / Non-Goals

**Goals:**

- Guardar a conta corrente como envelope explícito e derivar a poupança do salário.
- Validar conta corrente e reserva na criação e no planejamento.
- Fazer o total da categoria de conta corrente seguir a divisão.
- Mostrar a poupança distribuída e a não distribuída.
- Exibir um resumo semanal no planejamento.
- Manter o acompanhamento e os gráficos funcionando sem mudanças.

**Non-Goals:**

- Alterar o cálculo de saldos, o reconhecimento de gasto livre ou os gráficos.
- Criar transferências, lançamentos ou conciliação entre contas.
- Redesenhar a tela de categorias padrão além da validação de conta corrente única.
- Fundir automaticamente categorias antigas de conta corrente.

## Decisions

### Conta corrente armazenada, poupança derivada

`Budget` ganha `currentAccountAmount`:

```text
C = currentAccountAmount
P = salaryReference - C
R = reserveAmount
disponivel para categorias de poupanca = P - R
```

Validações no domínio:

- `C >= 0` e `C <= S`.
- `R >= 0` e `R <= S - C`.
- Escala de duas casas.

A poupança não é armazenada para não criar uma terceira fonte de verdade. O valor é sempre derivado do salário e da conta corrente. `reserveAmount` continua sendo o valor transferido para fora.

### Criação com divisão opcional

A criação passa a aceitar conta corrente e reserva, mas os campos podem ficar vazios e assumem zero. O salário continua obrigatório. A divisão pode ser ajustada depois no planejamento.

O diálogo mostra os campos "Conta corrente" e "Reserva transferida", com uma prévia de "Poupança" e "Disponível para categorias" calculada a partir dos valores digitados. Se a combinação for inválida, a prévia indica o problema e o servidor rejeita ao salvar.

**Alternativa considerada:** manter a criação apenas com salário e dividir somente no planejamento. Rejeitada porque o pedido inclui a divisão no momento da criação; a criação opcional mantém o fluxo leve para quem quiser dividir depois.

### Categoria de conta corrente dirigida pela divisão

Ao salvar a divisão, o caso de uso:

1. Valida e salva `Budget.withSplit(C, R)`.
2. Localiza as categorias de conta corrente.
3. Se houver exatamente uma, atualiza o total dela para `C` e redistribui as semanas com os pesos existentes.
4. Se houver mais de uma, a primeira recebe `C` e as demais ficam zeradas; a tela continua mostrando a conta corrente como uma única soma.
5. Se não houver nenhuma, informa que é preciso existir uma categoria de conta corrente e não altera a divisão.

**Alternativa considerada:** criar uma categoria automaticamente quando não houver. Rejeitada para não inventar categoria nem nome sem ação explícita da pessoa.

### Conta corrente única na interface

A view separa o planejamento em:

- card de divisão do salário;
- card único de conta corrente, com o total somente leitura e os ajustes de peso das semanas;
- seção de categorias de poupança, com os cards editáveis atuais.

O total da categoria de conta corrente deixa de ser editável no card; a edição acontece na divisão. O nome e a distribuição semanal continuam visíveis.

### Categorias padrão com uma conta corrente

`CategoryTemplateUseCase.save` passa a rejeitar uma segunda categoria padrão `CURRENT_ACCOUNT`. O template existente continua válido. Orçamentos antigos com mais de uma categoria de conta corrente continuam carregando; a divisão mantém a primeira e zera as demais.

### Poupança distribuída e não distribuída

A view calcula:

```text
disponivel = P - R
distribuido = soma das categorias de poupança
naoDistribuido = disponivel - distribuido
```

O card mostra os três valores e destaca o não distribuído. O sistema não bloqueia a consolidação por diferença; a pessoa pode ajustar os totais das categorias. O acompanhamento continua usando a soma das categorias, então o valor não distribuído não entra no saldo da poupança até ser alocado.

### Resumo semanal

A view agrega os `WeekPlan` de todas as categorias por semana:

```text
total da semana = soma dos planejados
conta corrente = soma das categorias CURRENT_ACCOUNT
poupanca = total - conta corrente
```

O resumo aparece em um grid de cards antes dos cards de categoria e é recalculado a cada render. A agregação fica na view porque é uma leitura direta do `PlanningView`, sem regra de negócio nova.

### Persistência

Migração `V6__add_current_account_amount.sql`:

```sql
ALTER TABLE budget ADD COLUMN current_account_amount DECIMAL(14, 2) NOT NULL DEFAULT 0;
UPDATE budget b SET current_account_amount = COALESCE((
    SELECT SUM(c.planned_total) FROM budget_category c
    WHERE c.budget_id = b.id AND c.account_type = 'CURRENT_ACCOUNT'
), 0);
ALTER TABLE budget ADD CONSTRAINT ck_budget_current_account_non_negative
    CHECK (current_account_amount >= 0);
```

A validação `C + R <= S` fica no domínio para não derrubar a migração em dados antigos. `BudgetJpaEntity` e o adapter mapeiam a coluna.

### Contratos alterados

- `CreateBudgetInputPort.CreateBudgetCommand` e `CreateBudgetController.create` ganham `currentAccountAmount` e `reserveAmount`.
- `Budget.create` e `Budget.withSplit` recebem os dois valores; `withStage`/`withWeekBoundaryMode` preservam.
- `BudgetPlanningInputPort` ganha `updateSplit(budgetId, currentAccountAmount, reserveAmount)`.
- `BudgetPlanningOutputPort.PlanningView` ganha `currentAccountAmount`.
- `HomeView` e `BudgetPlanningView` ganham os campos e a prévia/resumo.

## Risks / Trade-offs

- [Orçamentos antigos com mais de uma categoria de conta corrente] -> a divisão mantém a primeira e zera as demais; a validação de template evita novos casos.
- [Poupança não distribuída não aparece no saldo do acompanhamento] -> o planejamento destaca o valor não distribuído; a pessoa pode alocar antes de consolidar.
- [Migração preenche C pela soma das categorias, mas C+R pode passar do salário em dados antigos] -> a validação de domínio só atua ao salvar; a tela mostra o erro e a pessoa ajusta. Os dados atuais estão dentro do limite.
- [Divisão opcional na criação pode ser esquecida] -> o planejamento mostra a divisão e o não distribuído em destaque.
- [Resumo semanal calculado na view] -> agregação simples e limitada ao número de semanas/categorias.
- [Sem testes automatizados] -> checklist manual de criação, edição da divisão, validação, arredondamento e resumo.

## Migration Plan

1. Adicionar `currentAccountAmount` ao domínio, `Budget.create`/`withSplit`, JPA e migração `V6`; verificar que um orçamento antigo carrega com o valor preenchido.
2. Atualizar criação (command, controller, caso de uso, diálogo) e validar os limites.
3. Atualizar planejamento (input/output, caso de uso, view) com o card de divisão, conta corrente única e resumo semanal.
4. Validar a regra de categoria padrão única.
5. Executar `mvn -DskipTests package`, abrir a aplicação e percorrer o checklist manual.

Rollback: reverter os arquivos e remover a migração `V6` em ambiente local; não há integração externa.

## Open Questions

Nenhuma. A conta corrente é o único valor novo armazenado, a poupança é derivada e a diferença de poupança não distribuída é apenas informativa.
