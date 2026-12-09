# Design

## Context

Ver `proposal.md` - Why. O modal atual de saldo contém o formulário (`openBalanceForm`) e o histórico em cards (`renderBalanceHistory`) no mesmo `Dialog`. `MonitoringView.balanceUpdates()` já entrega o histórico completo, incluindo o gasto reconhecido por atualização. A barra de ações do topo é criada em `despesas-acompanhamento`.

## Goals / Non-Goals

**Goals:**
- Separar o ajuste de saldo do histórico.
- Exibir o histórico em grid com ações de editar e remover.
- Manter os totais, os gráficos e a grid sincronizados após cada alteração.

**Non-Goals:**
- Alterar o cálculo do gasto livre ou as validações de data.
- Criar histórico de saldo de outros orçamentos.
- Refazer a tela de despesas (pertence ao change anterior).

## Decisions

- **Dois `Dialog`s independentes.** `openBalanceFormDialog(existing)` abre só data e saldo; `openBalanceHistoryDialog()` abre só a grid. O botão "Ajustar saldo" sempre abre o formulário; "Histórico de ajustes" sempre abre a grid. Alternativa considerada: abas dentro de um modal, rejeitada por manter o formulário competindo com a consulta.
- **Grid de histórico com quatro colunas.** Data, Saldo, Gasto reconhecido e Ações. A ordem é decrescente por data (a mesma leitura do `reversed()` atual), com desempate pela ordem de criação. Alternativa considerada: ordem crescente, rejeitada por esconder o ajuste mais recente.
- **Edição reaproveita o formulário.** A ação "Editar" da grid abre `openBalanceFormDialog(update)`. Depois de salvar ou remover, o estado é recarregado, a página é re-renderizada e a grid é reconstruída sem fechar o histórico.
- **Posição na barra de ações.** `[Histórico de ajustes]` (padrão/secondary) entra à esquerda de `[Listar despesas]`; `[Ajustar saldo]` (`LUMO_PRIMARY`) permanece à direita. A barra usa `JustifyContentMode.END`.
- **Data padrão centralizada.** Reutilizar `defaultBalanceDate(view)` tanto para o novo ajuste quanto para o formulário vazio; a edição usa a data da atualização existente.

## Risks / Trade-offs

- [Grid defasada após editar/remover] → Recarregar `flow.controller().open(...)`, reconstruir a grid e re-renderizar os totais antes de devolver o controle ao histórico.
- [Dois diálogos abertos] → Fechar o formulário devolve o foco ao histórico; o histórico só fecha por ação explícita.
- [Ordem do histórico] → Documentar a ordenação decrescente na coluna de data; se o usuário preferir cronológica, é uma troca local de comparador.

## Migration Plan

Sem migração. Apenas UI e CSS; rollback é reverter a view e os estilos.
