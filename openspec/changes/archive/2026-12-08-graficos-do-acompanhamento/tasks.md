# Tasks

## 1. Cálculo das séries

- [x] 1.1 Adicionar o record `DailyPoint(LocalDate, BigDecimal, BigDecimal, BigDecimal)` ao `BudgetMonitoringOutputPort` e estender `WeekMonitoring` com `dailyPoints` e `trend`; verificar que `mvn -q -DskipTests compile` passa e que todas as construções de `WeekMonitoring` foram ajustadas.
- [x] 1.2 No `BudgetMonitoringUseCase`, montar os pontos diários de cada semana com o orçado dividido pelos dias, o gasto de poupança por data e o gasto livre reconhecido por data, deixando `spent` e `trend` nulos nos dias futuros; verificar que a soma do orçado diário é igual ao planejado da semana e que a soma do gasto diário é igual ao gasto da semana.
- [x] 1.3 Criar o cálculo de regressão linear para a tendência diária e semanal, retornando nulo com menos de dois pontos decorridos ou quando todo o gasto é zero; verificar com uma série simples que os valores da reta batem com a regressão esperada.

## 2. Componente de gráfico

- [x] 2.1 Criar `MonitoringChart` em `adapters.input.view.component` com gráfico de linha, cores do acompanhamento, legenda inferior, tooltip/eixo em BRL e omissão da série de tendência quando todos os valores são nulos; verificar que `mvn -q -DskipTests compile` passa.
- [x] 2.2 Garantir que o helper aceita arrays com valores nulos e mantém o orçado visível em todos os pontos; verificar que o gráfico renderiza sem erro no navegador.

## 3. Integração na tela

- [x] 3.1 Adicionar o gráfico geral em um card no topo, com as semanas no eixo X, orçado, gasto e tendência; verificar que semanas futuras mostram orçado sem gasto e que as semanas decorridas mostram as três séries quando há tendência.
- [x] 3.2 Adicionar o gráfico diário dentro de cada semana, com rótulos de dia e data, e o estado "Sem movimento nesta semana" quando não houver planejado, gasto nem gasto livre; verificar o isolamento de uma semana ao lançar despesa ou atualização em outra.
- [x] 3.3 Adicionar o CSS dos gráficos (`monitoring-chart`, `monitoring-chart-card`, `monitoring-chart-title`) e ajustar a responsividade; verificar que a tela de planejamento e as classes `.week-card`/`.week-grid` não mudam.
- [x] 3.4 Exibir a nota de que o gasto livre aparece na data da atualização e manter os tooltips em reais; verificar visualmente no acompanhamento com e sem atualizações de saldo.

## 4. Verificação

- [x] 4.1 Executar `mvn -q -DskipTests compile`, `mvn -DskipTests package` e abrir o JAR; verificar que as rotas de acompanhamento continuam acessíveis.
- [x] 4.2 Executar o checklist manual: semana com movimento, semana sem movimento, dias futuros, várias semanas, semana isolada, tendência presente/ausente, tooltip em BRL e série de gasto apenas com despesas de poupança quando não há atualização.
- [x] 4.3 Executar `openspec validate graficos-do-acompanhamento --strict` e `openspec validate --specs`; verificar que a mudança e as specs principais continuam válidas.

## Workflow follow-up

- Arquivar esta mudança depois da revisão e da verificação manual.
- Conferir a spec principal de `budget-monitoring` depois do arquivamento.
