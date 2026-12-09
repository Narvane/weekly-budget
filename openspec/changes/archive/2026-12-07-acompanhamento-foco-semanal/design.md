# Design

## Context

Ver `proposal.md` para a motivação. O estado atual do acompanhamento é enraizado na categoria: `BudgetMonitoringUseCase` produz `CategoryMonitoring`, e cada categoria carrega uma lista de `WeekMonitoring`. As despesas ficam aninhadas na categoria e a view monta um cartão por categoria.

Restrições que moldam o desenho:

- As categorias vêm ordenadas por nome pelo adaptador de persistência; `BudgetCategory` não tem posição.
- O cálculo de planejado, realizado, disponível e sugestão diária já existe e não muda.
- `.week-card` e `.week-grid` são compartilhadas com a tela de planejamento.
- Não há testes automatizados em `src/test`; a verificação é manual na aplicação.
- A capability `budget-monitoring` ainda existe apenas como delta da mudança não arquivada `orcamento-v2-vaadin`.

## Goals / Non-Goals

**Goals:**

- Alinhar o modelo de apresentação com a tela: semana como raiz, categorias como linhas.
- Calcular os totais semanais uma única vez no caso de uso, deixando a view só para renderização.
- Isolar o CSS novo para não alterar a tela de planejamento.
- Manter o modal de despesas simples, reaproveitando o fluxo de despesa existente.

**Non-Goals:**

- Implementar a futura função de ajuste de saldo da conta corrente.
- Alterar regras de validação de despesa, distribuição semanal ou pesos.
- Adicionar gráficos, novas dependências ou mudanças de persistência.

## Decisions

### Modelo de saída enraizado na semana

Substituir os records de apresentação por uma estrutura semana -> linhas de categoria:

```java
MonitoringView(UUID budgetId, String budgetName, LocalDate startDate, LocalDate endDateExclusive,
               LocalDate asOfDate, BigDecimal salaryReference,
               List<WeekMonitoring> weeks, List<ExpenseItem> expenses)

WeekMonitoring(int position, LocalDate startDate, LocalDate endDateExclusive, int remainingDays,
               BigDecimal planned, BigDecimal spent, BigDecimal available, BigDecimal dailySuggestion,
               List<CategoryLine> savings, List<CategoryLine> currentAccount)

CategoryLine(UUID id, String name, BigDecimal planned, BigDecimal spent,
             BigDecimal available, BigDecimal dailySuggestion)

ExpenseItem(UUID id, UUID categoryId, String categoryName, LocalDate spentOn,
            BigDecimal amount, String description)
```

O caso de uso percorre as semanas uma vez, filtra alocações e despesas e soma os totais da semana. A view apenas renderiza.

**Alternativa considerada:** manter o modelo por categoria e reagrupar na view. Rejeitada porque repetiria somas na camada de UI e deixaria os totais semanais implícitos.

### Sugestão diária por categoria com agregado auxiliar

A sugestão de cada linha continua sendo `disponível da categoria na semana / dias restantes`. O agregado do cabeçalho é a soma das sugestões das linhas, o que equivale a `disponível da semana / dias restantes`. Quando `remainingDays == 0`, a view exibe `--`; não há divisão por zero.

### Despesas em lista plana com categoria

`ExpenseItem` passa a carregar `categoryId` e `categoryName` para o modal exibir a categoria sem precisar cruzar listas. O modal consome `view.expenses()`, que já contém todas as despesas do orçamento.

Registrar, editar e remover reaproveitam `ExpenseFlow` e o formulário atual (data, valor, descrição). Após sucesso, o acompanhamento é reaberto e renderizado, como hoje. A data continua sendo validada pelo domínio contra o período do orçamento.

### Modal único com filtro por semana

O modal é um só, aberto por um botão "Despesas" em cada semana. Ele inicia filtrado na semana de origem e oferece a opção "Todas"; os itens são os mesmos em qualquer origem, só o filtro inicial muda. O filtro usa os intervalos `[início, fim)` das semanas já presentes na view.

Ao adicionar, a categoria lista apenas categorias de poupança; a data é pré-preenchida com hoje quando hoje pertence à semana aberta, senão com o primeiro dia da semana. A semana da despesa é derivada da data nos cálculos.

### Layout e CSS isolados

- Totais gerais do período permanecem no topo, sem totais por categoria nem barra de progresso por categoria.
- Semanas em ordem cronológica, todas abertas; a semana atual recebe destaque.
- Cabeçalho da semana: disponível, dias restantes e sugestão diária agregada.
- Blocos `Poupança` e `Conta corrente`; a linha de conta corrente mostra `--` em Realizado.
- Criar classes com prefixo próprio do acompanhamento (por exemplo `.monitoring-week`, `.monitoring-block`, `.monitoring-row`). Não reutilizar `.week-card` nem `.week-grid`, que pertencem ao planejamento. Remover `.monitoring-week-grid` se ficar sem uso.
- Em telas estreitas, as linhas viram blocos empilhados com rótulo por valor.

### Ordem das categorias

Semanas pela posição. Dentro de cada bloco, manter a ordem devolvida por `BudgetCategoryStore.findByBudgetId` (hoje alfabética), sem reordenar na view.

## Risks / Trade-offs

- [Conta corrente não rastreada infla o disponível da semana] -> manter o bloco separado e exibir `--` em Realizado; o ajuste de saldo fica para uma mudança futura.
- [Todas as semanas abertas deixam a página longa] -> linhas compactas por categoria; a decisão de não recolher foi explícita.
- [CSS compartilhado vazar para o planejamento] -> prefixo de classe próprio e verificação manual das duas telas.
- [Consultas de alocação por categoria continuam sendo N por orçamento] -> mesmo custo de hoje e irrelevante para uso local.
- [Capability ainda não sincronizada] -> arquivar ou sincronizar `orcamento-v2-vaadin` antes de arquivar esta mudança, para a spec principal existir sem duplicar requisitos.
- [Sem testes automatizados] -> checklist de verificação manual nas tasks cobrindo semanas, blocos, sugestões e modal.

## Migration Plan

1. Alterar o modelo de saída e o caso de uso mantendo os cálculos atuais.
2. Reescrever a view e adicionar o CSS com prefixo próprio.
3. Executar a aplicação com um orçamento em acompanhamento e validar: semanas em ordem, destaque da atual, blocos, sugestões, semana encerrada com `--`, modal filtrando, registrando, editando e removendo.
4. Rollback: reverter os arquivos citados; não há migração de dados nem impacto no banco.

## Open Questions

Nenhuma. O ajuste de saldo da conta corrente é explicitamente uma mudança futura.
