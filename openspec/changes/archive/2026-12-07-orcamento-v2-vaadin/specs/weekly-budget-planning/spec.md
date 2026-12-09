# Spec Delta

## Purpose

Define categorias e seus valores padrão, distribuir cada total pelas semanas de um período salarial e permitir ajustes relativos com preservação dos totais.

## ADDED Requirements

### Requirement: Categorias configuráveis com valores padrão
O sistema MUST permitir criar, consultar, atualizar e excluir categorias e seus valores padrão. Cada orçamento MUST guardar uma cópia independente das categorias e valores usados no planejamento.

#### Scenario: Personalizar uma categoria para um orçamento
- **GIVEN** uma categoria tem um valor padrão configurado
- **WHEN** a pessoa altera o valor dessa categoria num novo orçamento
- **THEN** o orçamento usa o valor informado sem modificar o padrão nem outros orçamentos

#### Scenario: Manter um orçamento ao mudar padrões
- **GIVEN** um orçamento foi salvo com categorias e valores
- **WHEN** a pessoa modifica ou exclui um padrão
- **THEN** as categorias e valores já salvos naquele orçamento permanecem iguais

### Requirement: Distinguir categorias por conta
O sistema MUST marcar a categoria de gastos livres como conta corrente e as demais categorias planejadas como poupança, mostrando essa associação no planejamento e acompanhamento.

#### Scenario: Identificar conta de cada categoria
- **WHEN** a pessoa consulta as categorias do orçamento
- **THEN** gastos livres aparecem associados à conta corrente e as demais categorias aparecem associadas à poupança

### Requirement: Divisão semanal configurável no período salarial
O sistema MUST dividir o intervalo semiaberto `[data inicial, data final)` em semanas contíguas, oferecendo como padrão o agrupamento das bordas curtas e uma alternativa que as mantém separadas.

#### Scenario: Agrupar a borda inicial curta
- **GIVEN** o período começa numa quinta-feira e a regra padrão está selecionada
- **WHEN** o sistema divide o período em semanas de calendário
- **THEN** a primeira semana vai da quinta-feira ao domingo da semana seguinte, agrupando a borda inicial curta com a semana seguinte

#### Scenario: Manter bordas curtas separadas
- **GIVEN** o período começa numa quinta-feira e a alternativa está selecionada
- **WHEN** o sistema divide o período em semanas de calendário
- **THEN** a primeira semana vai da quinta-feira ao domingo imediato e as bordas curtas permanecem como semanas próprias

#### Scenario: Cobrir o período sem lacunas
- **WHEN** o sistema exibe as semanas de qualquer orçamento
- **THEN** as semanas cobrem cada dia desde a data inicial até a véspera da data final exatamente uma vez

### Requirement: Distribuir valores iniciais por duração
O sistema MUST preencher o valor de cada categoria nas semanas proporcionalmente à quantidade de dias de cada semana, usando o valor padrão ou a substituição definida para o orçamento.

#### Scenario: Inicializar a distribuição
- **GIVEN** uma categoria tem um total definido e o período contém semanas de durações diferentes
- **WHEN** a etapa de planejamento é aberta
- **THEN** cada semana recebe uma parcela proporcional aos seus dias e a soma das parcelas corresponde ao total da categoria, arredondada a centavos

### Requirement: Ajustar o peso semanal por categoria
O sistema MUST permitir aumentar ou diminuir em 10 pontos percentuais o peso relativo de uma semana para uma categoria e recalcular as parcelas das demais semanas, preservando o total daquela categoria.

#### Scenario: Dar mais peso a uma semana
- **GIVEN** o peso inicial de cada semana é 100% e uma categoria foi distribuída proporcionalmente aos dias
- **WHEN** a pessoa pressiona `+` numa semana para essa categoria
- **THEN** o peso da semana aumenta 10 pontos percentuais e as parcelas da categoria são redistribuídas proporcionalmente aos dias e pesos atualizados

#### Scenario: Reduzir o peso de uma semana
- **GIVEN** uma semana tem peso acima de zero para uma categoria
- **WHEN** a pessoa pressiona `−` nessa semana
- **THEN** seu peso diminui 10 pontos percentuais até o mínimo de zero e as demais semanas recebem a parcela correspondente

#### Scenario: Preservar o total ao ajustar pesos
- **WHEN** a pessoa altera pesos de uma ou mais semanas
- **THEN** a soma planejada da categoria permanece igual ao total definido para o orçamento, incluindo o ajuste de arredondamento em centavos

### Requirement: Entrada monetária localizada e validada
O sistema MUST apresentar valores monetários em reais com rótulos claros, formato pt-BR e duas casas decimais, validando valores vazios ou inválidos sem confundir placeholders com valores reais.

#### Scenario: Digitar valor em reais
- **WHEN** a pessoa informa um valor monetário
- **THEN** a tela aceita a convenção pt-BR, apresenta o valor formatado em BRL com duas casas e mantém o valor numérico exato

#### Scenario: Informar valor inválido
- **WHEN** a pessoa tenta salvar um valor vazio ou inválido num campo obrigatório
- **THEN** o sistema mantém o formulário aberto e explica o erro junto ao campo correspondente
