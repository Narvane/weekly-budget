# Spec Delta

## Purpose

Permite acompanhar o orçamento consolidado durante seu período e registrar despesas planejadas vinculadas às categorias da poupança.

## ADDED Requirements

### Requirement: Acompanhar orçamento consolidado
O sistema MUST oferecer uma visão de acompanhamento após consolidar o orçamento, exibindo valores planejados, realizados e disponíveis por categoria e semana.

#### Scenario: Consultar situação semanal
- **GIVEN** um orçamento foi consolidado
- **WHEN** a pessoa abre seu acompanhamento
- **THEN** vê por semana e categoria o valor planejado, as despesas registradas e o saldo disponível

#### Scenario: Consultar situação diária
- **GIVEN** uma semana do orçamento está sendo acompanhada
- **WHEN** a pessoa consulta a sugestão diária
- **THEN** o sistema calcula a sugestão usando o saldo disponível e os dias restantes da semana no período

### Requirement: Registrar despesas planejadas da poupança
O sistema MUST permitir registrar, consultar e corrigir despesas vinculadas a uma categoria de poupança e ao orçamento selecionado.

#### Scenario: Registrar uma despesa
- **GIVEN** a pessoa acompanha um orçamento consolidado
- **WHEN** informa categoria, data, valor e descrição opcional de uma despesa
- **THEN** a despesa fica vinculada somente àquele orçamento e atualiza seu saldo realizado

#### Scenario: Validar data da despesa
- **GIVEN** o orçamento cobre `[data inicial, data final)`
- **WHEN** a pessoa tenta registrar uma despesa fora desse intervalo
- **THEN** o sistema informa que a data deve estar no período do orçamento e não salva a despesa

#### Scenario: Corrigir ou remover uma despesa
- **GIVEN** uma despesa foi registrada no orçamento selecionado
- **WHEN** a pessoa altera ou remove essa despesa
- **THEN** o sistema atualiza o realizado e o saldo da categoria e semana correspondentes

### Requirement: Manter gastos livres sem lançamentos individuais
O sistema MUST mostrar gastos livres como valor de conta corrente sem oferecer registro individual de despesas nessa categoria.

#### Scenario: Consultar gastos livres
- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê o valor de gastos livres planejado e disponível, sem ação para lançar despesas individuais

### Requirement: Preservar plano consolidado durante o acompanhamento
O sistema MUST manter imutáveis as categorias, a distribuição semanal e os pesos após a consolidação, permitindo alterações somente nos lançamentos de despesas.

#### Scenario: Alterar plano consolidado
- **GIVEN** um orçamento está em acompanhamento
- **WHEN** a pessoa tenta mudar categoria, valor planejado ou peso semanal
- **THEN** o sistema mantém o plano consolidado inalterado

#### Scenario: Registrar despesa em orçamentos sobrepostos
- **GIVEN** dois orçamentos sobrepostos estão cadastrados
- **WHEN** a pessoa registra uma despesa enquanto acompanha um deles
- **THEN** a despesa afeta somente o orçamento que está aberto
