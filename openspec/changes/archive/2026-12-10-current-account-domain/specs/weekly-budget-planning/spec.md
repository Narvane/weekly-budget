# Spec Delta

## ADDED Requirements

### Requirement: Distribuir a conta corrente pelas semanas com controle de peso
O planejamento SHALL distribuir o valor da conta corrente do orçamento pelas semanas do período e SHALL permitir ajustar o peso semanal dessa distribuição, preservando o total da conta corrente.

#### Scenario: Distribuição inicial da conta corrente
- **WHEN** o planejamento é aberto
- **THEN** o valor da conta corrente é distribuído pelas semanas proporcionalmente aos dias

#### Scenario: Ajustar o peso semanal da conta corrente
- **WHEN** a pessoa ajusta o peso de uma semana da conta corrente
- **THEN** as parcelas das demais semanas são recalculadas, preservando o total da conta corrente

#### Scenario: Preservar o total ao ajustar pesos
- **WHEN** a pessoa altera pesos de uma ou mais semanas da conta corrente
- **THEN** a soma distribuída da conta corrente permanece igual ao valor da conta corrente do orçamento

## MODIFIED Requirements

### Requirement: Editar a divisão do salário no planejamento
O planejamento SHALL exibir a divisão entre conta corrente, poupança e reserva, permitindo editar conta corrente e reserva antes da consolidação. A poupança SHALL ser o salário menos a conta corrente, e o disponível para categorias SHALL ser a poupança menos a reserva.

#### Scenario: Salvar a divisão
- **GIVEN** o salário é R$ 5.000,00, a conta corrente é R$ 1.500,00 e a reserva é R$ 500,00
- **WHEN** a pessoa salva a divisão
- **THEN** o valor de conta corrente do orçamento passa a R$ 1.500,00, a reserva fica em R$ 500,00 e o disponível para poupança é R$ 3.000,00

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

## REMOVED Requirements

### Requirement: Distinguir categorias por conta
**Reason**: O gasto livre (conta corrente) deixa de ser uma categoria e passa a ser um valor do orçamento. Todas as categorias são de poupança, então não há mais distinção por tipo de conta.
**Migration**: A conta corrente passa a ser lida do campo `current_account_amount` do orçamento; as categorias de conta corrente existentes são removidas na migração de dados.

### Requirement: Manter a conta corrente como categoria única
**Reason**: Não há mais categoria de conta corrente; o valor de conta corrente é um campo do orçamento.
**Migration**: A regra de categoria única de conta corrente é removida; o valor passa a ser gerido pelo campo do orçamento.
