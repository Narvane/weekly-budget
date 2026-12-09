# Spec Delta

## Purpose

Permite planejar cada mês a partir do salário recebido, distribuir limites por semana e acompanhar gastos planejados sem exigir o registro de despesas cotidianas livres.

## ADDED Requirements

### Requirement: Orçamentos mensais independentes
O sistema MUST permitir criar um orçamento para um mês a partir do salário recebido, mantendo os dados desse orçamento independentes de outros meses.

#### Scenario: Criar orçamento mensal
- **WHEN** a pessoa informa o mês e o valor do salário recebido
- **THEN** o sistema cria um orçamento daquele mês sem exigir dados de orçamentos anteriores

### Requirement: Distribuição semanal imutável durante o mês
O sistema MUST permitir distribuir o orçamento mensal entre semanas e marcar semanas ou limites como fortes ou fracos, preservando os valores definidos quando o orçamento for iniciado.

#### Scenario: Consultar distribuição definida
- **WHEN** a pessoa consulta o orçamento após sua criação
- **THEN** o sistema exibe as semanas, seus limites e sua classificação conforme definidos no início do mês

#### Scenario: Não alterar plano iniciado
- **WHEN** o orçamento do mês já foi iniciado
- **THEN** o sistema mantém a distribuição original sem permitir sua alteração naquele orçamento

### Requirement: Regra configurável de composição das semanas
O sistema MUST oferecer regras pré-configuradas para compor as semanas a partir da data em que o orçamento é criado: uma regra padrão que agrupa as bordas estendendo os períodos das extremidades, e uma alternativa que mantém períodos regulares e separa as bordas curtas.

#### Scenario: Regra padrão agrupa bordas
- **GIVEN** o orçamento é criado numa quinta-feira e a regra padrão está selecionada
- **WHEN** o sistema divide o mês em semanas
- **THEN** a primeira semana vai da quinta-feira até o domingo da semana seguinte, agrupando os dias da borda e tendo mais dias que as semanas intermediárias

#### Scenario: Alternativa mantém bordas curtas
- **GIVEN** o orçamento é criado numa quinta-feira e a regra alternativa está selecionada
- **WHEN** o sistema divide o mês em semanas
- **THEN** a primeira semana vai da quinta-feira até o domingo imediato, com quatro dias, e as bordas curtas permanecem em semanas próprias

#### Scenario: Exibir composição escolhida
- **WHEN** a pessoa consulta a divisão do mês
- **THEN** o sistema exibe datas de início e fim e duração de cada semana conforme a regra selecionada

### Requirement: Categorias mensais dinâmicas e valores padrão
O sistema MUST permitir criar, consultar, atualizar e excluir categorias de orçamento, manter valores padrão editáveis e permitir substituir esses valores no orçamento de um mês.

#### Scenario: Personalizar valor mensal
- **GIVEN** uma categoria tem um valor padrão
- **WHEN** a pessoa prepara um orçamento e informa outro valor para a categoria
- **THEN** o orçamento do mês usa o valor substituto sem alterar o valor padrão

### Requirement: Registro seletivo de despesas
O sistema MUST permitir registrar despesas cobertas pelas categorias planejadas da poupança sem exigir lançamentos individuais dos gastos livres da conta corrente.

#### Scenario: Registrar despesa planejada
- **WHEN** a pessoa registra uma despesa numa categoria planejada
- **THEN** o valor é contabilizado nos gastos e no saldo disponível da categoria e da semana correspondentes

#### Scenario: Gastos livres sem lançamento individual
- **WHEN** a pessoa acompanha o orçamento
- **THEN** o sistema mantém o valor planejado para gastos livres sem exigir registro de cada compra cotidiana

### Requirement: Acompanhamento semanal e diário
O sistema MUST mostrar o valor disponível no início da semana, os gastos registrados, o saldo disponível, o gasto diário sugerido e a faixa planejada de saldo da conta para a semana.

#### Scenario: Acompanhar andamento semanal
- **WHEN** a pessoa consulta uma semana em andamento
- **THEN** o sistema apresenta o limite inicial, as despesas lançadas, o saldo restante, o gasto diário sugerido dividido pelos dias do período e a faixa planejada de saldo da conta

#### Scenario: Conferir andamento diário
- **WHEN** a pessoa consulta o orçamento em qualquer dia
- **THEN** o sistema mostra o andamento do dia em relação ao plano da semana
