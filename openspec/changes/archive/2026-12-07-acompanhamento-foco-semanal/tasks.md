# Tasks

## 1. Modelo de apresentação por semana

- [x] 1.1 Atualizar os records de `BudgetMonitoringOutputPort` para `MonitoringView` com `List<WeekMonitoring>` e `List<ExpenseItem>`, `WeekMonitoring` com totais e blocos, `CategoryLine` e `ExpenseItem` com categoria; ajustar `BudgetMonitoringPresenter` e verificar que `mvn -q -DskipTests compile` passa.
- [x] 1.2 Reescrever `BudgetMonitoringUseCase` para percorrer as semanas e montar as linhas de poupança e conta corrente, calculando planejado, realizado, disponível e sugestão por linha e o agregado da semana; verificar pela tela que a soma das linhas de uma semana bate com o total exibido no cabeçalho.
- [x] 1.3 Manter as despesas em lista plana no `MonitoringView`, com `categoryId` e `categoryName`; verificar que todas as despesas do orçamento aparecem uma única vez na lista.

## 2. Tela semana a semana

- [x] 2.1 Reescrever `renderState` e o render das semanas em `BudgetMonitoringView`: semanas em ordem cronológica, todas abertas, com destaque para a semana atual; verificar com um orçamento consolidado que a ordem e o destaque aparecem corretamente.
- [x] 2.2 Implementar o cabeçalho da semana com disponível, dias restantes e sugestão diária agregada, e os blocos Poupança e Conta corrente com as linhas de categoria; verificar que a linha de conta corrente mostra `--` em realizado e que semanas encerradas mostram `--` nas sugestões.
- [x] 2.3 Adicionar o CSS do acompanhamento com classes prefixadas (`monitoring-*`), incluindo o empilhamento em telas estreitas; verificar que a tela de planejamento continua visualmente igual e que o acompanhamento funciona em largura reduzida.
- [x] 2.4 Remover da view os totais por categoria do período e as barras de progresso por categoria, mantendo apenas os totais gerais no topo; verificar que nenhuma linha de categoria exibe acumulado do período nem percentual utilizado.

## 3. Modal de despesas

- [x] 3.1 Criar o modal único de despesas com listagem de todas as despesas do orçamento e filtro por semana, iniciando na semana de origem e oferecendo "Todas"; verificar que abrir a partir de semanas diferentes mostra o mesmo conjunto de itens.
- [x] 3.2 Implementar o registro dentro do modal com seleção de categoria de poupança, data, valor e descrição, pré-preenchendo a data com hoje ou com o primeiro dia da semana aberta; verificar que a despesa passa a compor a semana correta.
- [x] 3.3 Implementar edição e remoção dentro do modal; verificar que alterar data ou valor recalcula a semana de origem e a semana da nova data.
- [x] 3.4 Remover os botões e as listas de despesa dos antigos cartões de categoria, junto com imports e CSS sem uso; verificar que a tela não oferece mais lançamento de despesa fora do modal e que `mvn -q -DskipTests compile` continua passando.

## 4. Integração e verificação

- [x] 4.1 Empacotar e executar a aplicação (`mvn -DskipTests package` e o JAR); verificar navegação da tela inicial até o acompanhamento de um orçamento consolidado.
- [x] 4.2 Executar o checklist manual da spec: todas as semanas abertas em ordem, destaque da semana atual, blocos separados, sugestão por categoria e agregada, `--` em semana encerrada e em conta corrente, modal filtrando/registrando/editando/removendo e totais gerais no topo.
- [x] 4.3 Verificar orçamento sem despesas e orçamento de uma única semana; confirmar que a tela renderiza sem erro e sem sugestões inválidas.
- [x] 4.4 Revisar o diff para confirmar que domínio, persistência e migrações não foram alterados.

## Workflow follow-up

- Arquivar ou sincronizar a mudança `orcamento-v2-vaadin` antes de arquivar esta, para consolidar a capability `budget-monitoring` sem duplicar requisitos.
- Arquivar esta mudança depois da revisão e verificar a spec principal gerada.
