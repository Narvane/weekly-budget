# Spec Delta

## MODIFIED Requirements

### Requirement: Calcular o saldo da conta corrente
O sistema SHALL calcular o saldo da conta corrente a partir da atualização de saldo mais recente do orçamento. Quando não houver atualização, o saldo SHALL ser o valor planejado de conta corrente do orçamento. O sistema SHALL exibir a data da atualização usada.

#### Scenario: Saldo inicial sem atualização
- **GIVEN** o orçamento tem R$ 1.500,00 planejados em conta corrente e nenhuma atualização de saldo
- **WHEN** a pessoa consulta o saldo da conta corrente
- **THEN** o saldo exibido é R$ 1.500,00 e a tela indica que é o saldo inicial

#### Scenario: Saldo após atualização
- **GIVEN** o orçamento tem atualizações de saldo em datas diferentes
- **WHEN** a pessoa consulta o saldo da conta corrente
- **THEN** o sistema usa o saldo da atualização mais recente e mostra a data correspondente
