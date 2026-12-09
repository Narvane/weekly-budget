# Spec Delta

## Purpose

Define a visão de acompanhamento do orçamento consolidado com foco na semana, para decidir quanto gastar por dia e por categoria e gerenciar todas as despesas do orçamento em um único lugar.

## ADDED Requirements

### Requirement: Exibir acompanhamento organizado por semana

O sistema SHALL apresentar as semanas como seções principais do acompanhamento, em ordem cronológica e todas visíveis, com as categorias como linhas dentro de cada semana. A semana que contém a data atual SHALL ser destacada.

#### Scenario: Abrir o acompanhamento

- **GIVEN** um orçamento consolidado com mais de uma semana
- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê todas as semanas abertas em ordem cronológica, cada uma com suas categorias

#### Scenario: Identificar a semana atual

- **GIVEN** a data atual pertence a uma das semanas do orçamento
- **WHEN** a tela é exibida
- **THEN** a semana correspondente é destacada como semana atual

### Requirement: Separar categorias por tipo de conta

Dentro de cada semana, o sistema SHALL separar as categorias de poupança das categorias de conta corrente em blocos distintos, mantendo em cada bloco a ordem atual das categorias do orçamento.

#### Scenario: Semana com os dois tipos de conta

- **GIVEN** o orçamento possui categorias de poupança e de conta corrente
- **WHEN** a pessoa consulta uma semana
- **THEN** as categorias aparecem em um bloco de poupança e em um bloco de conta, sem misturar os tipos

### Requirement: Mostrar resumo semanal e sugestão por categoria

O sistema SHALL exibir no cabeçalho de cada semana o valor disponível, os dias restantes e a sugestão diária agregada. Em cada linha de categoria, SHALL exibir o planejado, o realizado e o disponível da semana, além da sugestão diária daquela categoria. Quando a semana não tiver dias restantes, a sugestão diária SHALL aparecer como indisponível.

#### Scenario: Semana em andamento

- **GIVEN** a semana atual ainda tem dias restantes
- **WHEN** a pessoa consulta a semana
- **THEN** o cabeçalho mostra a sugestão diária agregada e cada categoria mostra sua própria sugestão diária

#### Scenario: Semana encerrada

- **GIVEN** uma semana cujo último dia já passou
- **WHEN** a pessoa consulta a semana
- **THEN** as sugestões diárias aparecem como indisponíveis e os demais valores continuam visíveis

#### Scenario: Linha de conta corrente

- **GIVEN** uma semana que contém uma categoria de conta corrente
- **WHEN** a pessoa consulta a linha dessa categoria
- **THEN** o realizado aparece como indisponível, sem ação de lançamento de despesa na linha

### Requirement: Gerenciar despesas em modal com filtro semanal

O sistema SHALL oferecer um único modal de despesas por orçamento, listando todas as despesas desse orçamento e oferecendo um filtro por semana. Registrar, editar e remover despesas SHALL acontecer nesse modal. A data da despesa SHALL determinar a semana usada nos cálculos, sem exigir vínculo explícito com a semana.

#### Scenario: Listar despesas de qualquer semana

- **GIVEN** um orçamento com despesas em mais de uma semana
- **WHEN** a pessoa abre o modal a partir de uma semana qualquer
- **THEN** o modal lista todas as despesas do orçamento e permite filtrar por uma semana específica

#### Scenario: Registrar despesa pela data

- **GIVEN** o modal de despesas está aberto
- **WHEN** a pessoa informa categoria, data, valor e descrição opcional
- **THEN** a despesa passa a compor o realizado e o disponível da semana em que a data cai

#### Scenario: Editar ou remover afeta a semana da data

- **GIVEN** uma despesa registrada em uma semana
- **WHEN** a pessoa altera a data, o valor ou remove a despesa no modal
- **THEN** os valores da semana de origem e da semana da nova data são recalculados

### Requirement: Manter o foco nos totais do período

O sistema SHALL manter no topo do acompanhamento os totais gerais do período. As linhas de categoria SHALL mostrar somente os valores da semana correspondente, sem totais do período inteiro nem barra de progresso por categoria.

#### Scenario: Totais gerais no topo

- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê os totais de planejado, realizado e disponível do período inteiro no topo da tela

#### Scenario: Categoria sem total do período

- **WHEN** a pessoa consulta uma linha de categoria dentro de uma semana
- **THEN** a linha mostra apenas os valores daquela semana, sem acumulado do período nem percentual utilizado da categoria
