# Design

## Context

O acompanhamento já entrega, por semana, planejado, gasto, disponível, sugestão diária e o gasto livre reconhecido. O `MonitoringView` também carrega a lista de despesas com data e a lista de atualizações de saldo com o gasto reconhecido por atualização. Falta transformar isso em séries diárias e semanais para os gráficos.

O ApexCharts já está no projeto e a rota `/charts/sample` valida o componente de linha. Ver `proposal.md` para a motivação.

Restrições:

- A view atual concentra a renderização; os cálculos de acompanhamento ficam no `BudgetMonitoringUseCase`.
- As semanas são independentes; o gráfico geral é a única agregação.
- O gasto livre é reconhecido na data da atualização, sem rateio.
- Não há testes automatizados; a verificação é manual no navegador.

## Goals / Non-Goals

**Goals:**

- Calcular as séries diárias e a tendência no caso de uso, deixando a view apenas montar o gráfico.
- Mostrar orçado, gasto e tendência por dia em cada semana e por semana no topo.
- Preservar o isolamento das semanas e a reconciliação existente.
- Reutilizar o ApexCharts sem adicionar dependência.

**Non-Goals:**

- Filtrar por categoria ou tipo de conta.
- Comparar orçamentos ou exportar o gráfico.
- Prever gasto futuro; a tendência é descritiva e usa apenas pontos decorridos.
- Alterar saldos, despesas, reserva ou criação do orçamento.

## Decisions

### Pontos diários no output port

`WeekMonitoring` ganha:

```java
record DailyPoint(LocalDate date, BigDecimal planned,
                  BigDecimal spent, BigDecimal trend)

record WeekMonitoring(..., BigDecimal recognizedFreeSpending,
                      List<DailyPoint> dailyPoints, BigDecimal trend,
                      List<CategoryLine> savings, List<CategoryLine> currentAccount)
```

`spent` e `trend` são nulos em dias futuros. O `trend` de `WeekMonitoring` é a tendência do gráfico geral.

### Orçado diário e gasto diário

Para cada semana, o caso de uso percorre os dias de `[início, fim)`:

- `orçado do dia = planejado da semana / quantidade de dias`, com o resíduo de arredondamento no último dia para a soma fechar.
- `gasto do dia = despesas de poupança da data + gasto livre reconhecido na data`.
- As despesas são somadas por data a partir da lista de despesas do orçamento.
- O gasto livre por data vem do mapa já calculado em `computeBalances`, que usa a última atualização de cada dia e a referência inicial da conta corrente.

Dias futuros (`date > asOfDate`) mantêm o orçado e recebem `spent = null` e `trend = null`. Isso evita mostrar zero como se fosse gasto observado.

### Tendência

Regressão linear simples sobre os valores de gasto dos pontos decorridos:

```
x = 0..n-1
slope = (n*Σxy - Σx*Σy) / (n*Σx² - (Σx)²)
intercept = (Σy - slope*Σx) / n
tendência(x) = intercept + slope*x
```

A tendência é omitida quando há menos de dois pontos decorridos ou quando todos os gastos são zero. Os valores são arredondados a centavos.

No gráfico da semana, a tendência usa os dias decorridos daquela semana. No gráfico geral, usa as semanas já iniciadas (`startDate <= asOfDate`), incluindo a semana atual parcial. Semanas futuras ficam sem gasto e sem tendência.

**Alternativa considerada:** calcular a tendência na view. Rejeitada para manter a regra de negócio no caso de uso e permitir verificação independente da renderização.

### Isolamento das semanas

O gráfico de cada semana usa somente as alocações, despesas e atualizações cujas datas caem naquela semana. O gráfico geral soma o planejado e o gasto de cada semana, sem transportar saldo ou tendência de uma semana para outra.

### Componente de gráfico

Novo helper `MonitoringChart` em `adapters.input.view.component`:

```java
static ApexCharts line(String[] categories, Double[] planned,
                       Double[] spent, Double[] trend, String yTitle, double height)
```

Ele configura:

- `Type.LINE`, toolbar oculta, `Curve.STRAIGHT` e `stroke.widthArray(2.5, 2.5, 1.5)`.
- Cores `#16796f` (orçado), `#b96b32` (gasto) e `#7b8a83` (tendência).
- Tooltip compartilhado, tema claro e formatter de moeda BRL.
- Eixo Y com labels compactos em BRL e título "Valor (R$)".
- Legenda inferior central e `dataLabels` desabilitado.
- Série de tendência omitida quando todos os valores são nulos.

A view monta os arrays a partir de `DailyPoint`/`WeekMonitoring`; o helper não conhece o domínio.

### Onde os gráficos aparecem

- **Geral:** card no topo, depois dos cards de saldo e antes da nota/semana. Altura de 320 px, com título "Orçamento previsto vs. gasto" e uma linha explicando que o gasto livre aparece na data da atualização.
- **Semana:** dentro do card da semana, depois das métricas e antes dos blocos de categorias. Altura de 220 px. Uma semana sem planejado, sem gasto e sem gasto livre reconhecido mostra "Sem movimento nesta semana" em vez de um gráfico vazio.
- **CSS:** classes `monitoring-chart`, `monitoring-chart-card` e `monitoring-chart-title`; sem alterar `.week-card`/`.week-grid`.

### Rótulos

- Semana: dia da semana abreviado + data, por exemplo `seg 07/12`.
- Geral: `Semana 1`, `Semana 2`, etc.
- Em períodos com muitos dias, os rótulos do eixo X podem ser rotacionados em -35 graus.

## Risks / Trade-offs

- [Atualizações esparsas geram picos no gráfico diário] -> a tela mantém a nota de que o gasto livre aparece na data da atualização; não há rateio.
- [Tendência com poucos dados pode enganar] -> só aparece com dois pontos decorridos e algum gasto, e não é projetada para o futuro.
- [Muitos gráficos em períodos longos] -> o gráfico semanal só é criado quando a semana tem movimento; períodos típicos têm poucas semanas.
- [Séries com valores nulos no ApexCharts] -> validar no navegador que a linha de gasto termina no dia atual e a de orçado continua.
- [Formatter de moeda em JavaScript] -> validar tooltip e eixo no navegador; o helper centraliza o ajuste.
- [Sem testes automatizados] -> checklist manual cobrindo semanas isoladas, dias futuros, tendência presente/ausente, série sem atualização e tooltip em BRL.

## Migration Plan

1. Estender `BudgetMonitoringOutputPort` e o caso de uso com pontos diários e tendências; verificar compilação.
2. Criar o helper `MonitoringChart` e validar o gráfico isoladamente na tela de acompanhamento.
3. Adicionar o gráfico geral e os gráficos semanais à view, com CSS.
4. Executar `mvn -DskipTests package`, abrir o acompanhamento e percorrer o checklist manual.

Rollback: reverter os arquivos alterados; não há migração de banco nem dado persistido novo.

## Open Questions

Nenhuma. A tendência é descritiva, o gasto livre continua na data da atualização e o gráfico geral agrega por semana sem transporte entre semanas.
