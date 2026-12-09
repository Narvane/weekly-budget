# Spec Delta

## ADDED Requirements

### Requirement: Editar a divisão do salário no planejamento
O planejamento SHALL exibir a divisão entre conta corrente, poupança e reserva, permitindo editar conta corrente e reserva antes da consolidação. A poupança SHALL ser o salário menos a conta corrente, e o disponível para categorias SHALL ser a poupança menos a reserva.

#### Scenario: Salvar a divisão
- **GIVEN** o salário é R$ 5.000,00, a conta corrente é R$ 1.500,00 e a reserva é R$ 500,00
- **WHEN** a pessoa salva a divisão
- **THEN** o total da categoria de conta corrente passa a R$ 1.500,00, a reserva fica em R$ 500,00 e o disponível para poupança é R$ 3.000,00

#### Scenario: Conta corrente maior que o salário
- **WHEN** a pessoa tenta salvar uma conta corrente maior que o salário
- **THEN** o sistema informa o erro e não altera a divisão

#### Scenario: Reserva maior que a poupança
- **GIVEN** o salário é R$ 5.000,00 e a conta corrente é R$ 4.000,00
- **WHEN** a pessoa tenta salvar uma reserva maior que R$ 1.000,00
- **THEN** o sistema informa o erro e não altera a divisão

#### Scenario: Distribuição da poupança
- **GIVEN** o disponível para poupança é R$ 3.000,00 e as categorias de poupança somam R$ 2.500,00
- **WHEN** a pessoa consulta a divisão
- **THEN** o sistema mostra R$ 2.500,00 distribuídos e R$ 500,00 não distribuídos

#### Scenario: Divisão após a consolidação
- **GIVEN** o orçamento já está em acompanhamento
- **WHEN** a pessoa tenta alterar a divisão
- **THEN** o sistema mantém a divisão consolidada inalterada

### Requirement: Manter a conta corrente como categoria única
O planejamento SHALL tratar a conta corrente como uma única categoria e MUST NOT permitir uma segunda categoria padrão de conta corrente. Se o orçamento não tiver categoria de conta corrente, o sistema SHALL informar que ela precisa existir antes de salvar a divisão.

#### Scenario: Nova categoria padrão de conta corrente
- **GIVEN** já existe uma categoria padrão de conta corrente
- **WHEN** a pessoa tenta adicionar outra
- **THEN** o sistema informa o erro e não salva a nova categoria

#### Scenario: Orçamento com uma categoria de conta corrente
- **WHEN** a pessoa salva a divisão
- **THEN** a única categoria de conta corrente recebe o valor informado e suas semanas são redistribuídas

#### Scenario: Orçamento sem categoria de conta corrente
- **GIVEN** o orçamento não tem categoria de conta corrente
- **WHEN** a pessoa tenta salvar a divisão
- **THEN** o sistema informa que é preciso existir uma categoria de conta corrente e não altera a divisão

### Requirement: Exibir resumo semanal do planejamento
O planejamento SHALL exibir, para cada semana, o total planejado e as parcelas de conta corrente e de poupança. O resumo SHALL refletir alterações de totais e pesos.

#### Scenario: Resumo por semana
- **GIVEN** as categorias estão distribuídas nas semanas
- **WHEN** a pessoa consulta o planejamento
- **THEN** cada semana mostra o total planejado, a parcela de conta corrente e a de poupança

#### Scenario: Atualização do resumo
- **WHEN** a pessoa altera o total de uma categoria ou o peso de uma semana
- **THEN** o resumo semanal é recalculado

#### Scenario: Semana sem valores
- **GIVEN** uma semana está com zero em todas as categorias
- **WHEN** o resumo é exibido
- **THEN** a semana mostra zero nas três parcelas
