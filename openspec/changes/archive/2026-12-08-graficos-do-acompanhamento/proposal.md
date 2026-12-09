# Proposal

## Why

O acompanhamento mostra os totais da semana e a sugestão diária, mas não deixa ver o ritmo real: se o gasto está acima ou abaixo do plano ao longo dos dias e se a tendência está subindo. Os dados necessários já existem desde a mudança de saldos: despesas de poupança por data e gasto livre reconhecido na data de cada atualização de saldo.

## What Changes

- Adicionar um **gráfico da semana** dentro de cada semana: eixo dos dias, linha do orçado por dia, linha do gasto por dia e linha de tendência.
- Adicionar um **gráfico geral no topo**: eixo das semanas do período, orçado por semana, gasto por semana e linha de tendência.
- Calcular as séries diárias no caso de uso, somando as despesas de poupança da data e o gasto livre reconhecido naquela data; sem ratear gasto entre dias sem atualização.
- Manter as semanas isoladas: o gráfico de uma semana usa somente os dados dela. O gráfico geral é a única agregação, por semana.
- Exibir gasto e tendência somente até o dia atual; o orçado continua visível para os dias e semanas futuros.
- Usar tooltip e eixo em BRL, legenda e as cores do gráfico de exemplo, com nota de que o gasto livre aparece na data da atualização.
- Não alterar persistência, domínio de despesas, saldos ou regras de negócio.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `budget-monitoring`: o acompanhamento passa a exibir o gráfico diário de cada semana e o gráfico geral por semana, com orçado, gasto e tendência.

## Impact

- **Aplicação**: `BudgetMonitoringOutputPort` ganha os pontos diários e a tendência semanal; `BudgetMonitoringUseCase` calcula as séries e a regressão linear.
- **Interface**: novo componente de gráfico reutilizável, gráfico geral no topo, gráfico dentro de cada semana e CSS do acompanhamento.
- **Dependências**: ApexCharts já está no projeto; nenhuma dependência nova.
- **Persistência**: sem migração e sem tabela nova.
- **Fora de escopo**: filtros por categoria/conta, comparação entre orçamentos, exportação de imagem e alteração da criação/planejamento.
