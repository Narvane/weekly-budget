# Spec Delta

## ADDED Requirements

### Requirement: Exibir gráfico diário em cada semana
O acompanhamento SHALL exibir em cada semana um gráfico com os dias da semana no eixo horizontal, a série de orçado por dia, a série de gasto por dia e a linha de tendência. O orçado diário SHALL ser o planejado da semana dividido pelos seus dias. O gasto diário SHALL somar as despesas de poupança da data e o gasto livre reconhecido naquela data, sem rateio.

#### Scenario: Semana com movimento
- **GIVEN** uma semana com planejado e despesas
- **WHEN** a pessoa abre a semana
- **THEN** o gráfico mostra as linhas de orçado e gasto para os dias decorridos e a tendência

#### Scenario: Dias futuros
- **GIVEN** a semana ainda não terminou
- **WHEN** a pessoa consulta o gráfico
- **THEN** o orçado aparece para todos os dias, mas gasto e tendência só aparecem até o dia atual

#### Scenario: Semana isolada
- **GIVEN** outra semana recebeu despesas ou atualizações
- **WHEN** a pessoa consulta o gráfico desta semana
- **THEN** os valores desta semana não mudam por causa dos dados da outra

#### Scenario: Semana sem movimento
- **GIVEN** uma semana sem planejado e sem gasto
- **WHEN** a pessoa consulta a semana
- **THEN** o sistema indica que não há movimento em vez de exibir um gráfico vazio

### Requirement: Exibir gráfico geral por semana
O acompanhamento SHALL exibir no topo um gráfico com as semanas do período no eixo horizontal, a série de orçado por semana, a série de gasto por semana e a linha de tendência. O gasto da semana SHALL ser a soma do gasto diário daquela semana.

#### Scenario: Período com mais de uma semana
- **GIVEN** um orçamento com várias semanas
- **WHEN** a pessoa abre o acompanhamento
- **THEN** o gráfico geral mostra o orçado e o gasto de cada semana

#### Scenario: Semanas futuras
- **GIVEN** o período ainda não terminou
- **WHEN** a pessoa consulta o gráfico geral
- **THEN** o orçado aparece para todas as semanas, mas gasto e tendência só aparecem para as semanas já iniciadas

#### Scenario: Agregação sem transporte entre semanas
- **WHEN** a pessoa consulta o gráfico geral
- **THEN** cada semana usa somente o próprio orçado e o próprio gasto, sem saldo acumulado de outra semana

### Requirement: Calcular a linha de tendência
O sistema SHALL calcular a linha de tendência por regressão linear sobre os valores de gasto dos pontos já decorridos. A tendência SHALL ser exibida apenas quando houver ao menos dois pontos decorridos e algum gasto; caso contrário, não SHALL ser exibida.

#### Scenario: Tendência com dados suficientes
- **GIVEN** uma semana com gasto em pelo menos dois dias decorridos
- **WHEN** o gráfico da semana é exibido
- **THEN** a linha de tendência aparece sobre os dias decorridos

#### Scenario: Tendência sem dados suficientes
- **GIVEN** apenas um dia decorrido ou nenhum gasto
- **WHEN** o gráfico é exibido
- **THEN** nenhuma linha de tendência aparece

#### Scenario: Tendência do período
- **GIVEN** mais de uma semana já iniciada
- **WHEN** o gráfico geral é exibido
- **THEN** a tendência é calculada sobre o gasto dessas semanas

### Requirement: Apresentar os gráficos em reais e com contexto
O sistema SHALL exibir os valores dos gráficos em reais, com legenda identificando orçado, gasto e tendência. O sistema SHALL informar que o gasto livre é reconhecido na data da atualização de saldo.

#### Scenario: Valores em reais
- **WHEN** a pessoa posiciona o cursor sobre um ponto do gráfico
- **THEN** o tooltip mostra o valor em reais

#### Scenario: Contexto do gasto livre
- **WHEN** a pessoa consulta um gráfico que contém gasto livre
- **THEN** a tela informa que esse gasto aparece na data da atualização de saldo

#### Scenario: Sem atualização no período
- **GIVEN** não há atualizações de saldo
- **WHEN** a pessoa consulta os gráficos
- **THEN** a série de gasto contém apenas as despesas de poupança e a tela mantém o aviso sobre a atualização
