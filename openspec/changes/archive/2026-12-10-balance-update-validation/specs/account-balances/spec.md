# Spec Delta

## ADDED Requirements

### Requirement: Confirmar excedente ao aumentar o saldo
Ao registrar uma atualização de saldo maior que o saldo observado anterior, o sistema SHALL alertar a pessoa de que houve um excedente na conta corrente e SHALL sugerir transferi-lo para a reserva, tirando-o da conta corrente, antes de confirmar a atualização.

#### Scenario: Saldo maior que o anterior
- **GIVEN** a última atualização observada é de R$ 1.500,00
- **WHEN** a pessoa informa um novo saldo de R$ 1.600,00
- **THEN** o sistema alerta sobre o excedente de R$ 100,00 e pede confirmação antes de salvar

#### Scenario: Saldo igual ou menor que o anterior
- **GIVEN** a última atualização observada é de R$ 1.500,00
- **WHEN** a pessoa informa um novo saldo de R$ 1.400,00 ou menor
- **THEN** o sistema salva sem o alerta de excedente

### Requirement: Rejeitar atualização de saldo inválida
O sistema SHALL rejeitar uma atualização de saldo com valor vazio ou inválido, explicando o erro junto ao campo, e SHALL não salvar a atualização.

#### Scenario: Valor vazio
- **WHEN** a pessoa tenta salvar uma atualização sem informar o saldo
- **THEN** o sistema mantém o formulário aberto e explica o erro junto ao campo

#### Scenario: Valor inválido
- **WHEN** a pessoa informa um valor não numérico ou com formato inválido
- **THEN** o sistema explica o erro junto ao campo e não salva
