# account-balances Specification

## Purpose

Define a reserva do período e os saldos reais de poupança e conta corrente, com atualizações de saldo que permitem reconhecer o gasto livre sem lançar cada compra.

## Requirements

### Requirement: Calcular o saldo da poupança
O sistema SHALL calcular o saldo da poupança como a soma dos valores planejados nas categorias de poupança menos as despesas registradas nelas. A reserva transferida SHALL ser exibida separadamente e MUST NOT ser descontada novamente desse saldo.

#### Scenario: Saldo com despesas registradas
- **GIVEN** as categorias de poupança somam R$ 1.000,00 e há R$ 200,00 em despesas de poupança
- **WHEN** a pessoa consulta o saldo da poupança
- **THEN** o saldo exibido é R$ 800,00

#### Scenario: Saldo sem despesas
- **GIVEN** as categorias de poupança somam R$ 1.000,00 e não há despesas de poupança
- **WHEN** a pessoa consulta o saldo da poupança
- **THEN** o saldo exibido é R$ 1.000,00

#### Scenario: Reserva exibida separadamente
- **GIVEN** o orçamento tem R$ 300,00 de reserva e R$ 1.000,00 distribuídos em categorias de poupança
- **WHEN** a pessoa consulta o saldo da poupança
- **THEN** o saldo das categorias continua sendo R$ 1.000,00 menos as despesas, e a reserva aparece como informação separada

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

### Requirement: Registrar atualizações de saldo da conta corrente
O sistema SHALL permitir registrar, consultar, corrigir e remover atualizações de saldo da conta corrente. Cada atualização SHALL ter data e saldo absoluto, pertencer a um único orçamento em acompanhamento, estar dentro do período do orçamento e não pode estar no futuro.

#### Scenario: Registrar uma atualização
- **GIVEN** um orçamento consolidado dentro do período
- **WHEN** a pessoa informa a data e o saldo atual da conta corrente
- **THEN** a atualização é salva e os saldos e o gasto livre são recalculados

#### Scenario: Data fora do período
- **GIVEN** o orçamento cobre `[data inicial, data final)`
- **WHEN** a pessoa tenta registrar uma atualização com data fora desse intervalo
- **THEN** o sistema informa o erro e não salva a atualização

#### Scenario: Data futura
- **GIVEN** a data atual é 08/12/2026
- **WHEN** a pessoa tenta registrar uma atualização com data posterior
- **THEN** o sistema informa o erro e não salva a atualização

#### Scenario: Orçamento fora do acompanhamento
- **GIVEN** um orçamento ainda está em planejamento
- **WHEN** a pessoa tenta registrar uma atualização de saldo
- **THEN** o sistema não permite a operação

#### Scenario: Corrigir ou remover uma atualização
- **GIVEN** uma atualização de saldo foi registrada
- **WHEN** a pessoa altera a data ou o saldo, ou remove a atualização
- **THEN** o sistema recalcula o gasto livre das atualizações seguintes e os totais exibidos

#### Scenario: Consultar o histórico
- **GIVEN** o orçamento tem mais de uma atualização de saldo
- **WHEN** a pessoa abre o histórico
- **THEN** vê as atualizações em uma grid, em ordem de data, com o saldo, o gasto reconhecido e ações para editar ou remover cada uma

### Requirement: Reconhecer o gasto livre na data da atualização
O sistema SHALL reconhecer o gasto livre de cada atualização como a diferença entre o saldo observado anterior e o novo saldo, atribuída à data da atualização. O valor MUST NOT ser rateado entre dias sem atualização.

#### Scenario: Primeira atualização
- **GIVEN** o saldo inicial planejado da conta corrente é R$ 2.000,00 e não há atualizações
- **WHEN** a pessoa registra uma atualização de R$ 1.500,00 no dia 10
- **THEN** R$ 500,00 de gasto livre são reconhecidos no dia 10

#### Scenario: Atualização seguinte
- **GIVEN** a última atualização observada é de R$ 1.500,00
- **WHEN** a pessoa registra uma atualização de R$ 1.200,00 no dia 15
- **THEN** R$ 300,00 de gasto livre são reconhecidos no dia 15

#### Scenario: Dia sem atualização
- **GIVEN** um dia do período não tem atualização de saldo
- **WHEN** o sistema calcula o gasto livre desse dia
- **THEN** nenhum gasto livre é reconhecido naquele dia

#### Scenario: Saldo maior que o anterior
- **GIVEN** a última atualização observada é de R$ 1.500,00
- **WHEN** a pessoa registra uma atualização de R$ 1.600,00
- **THEN** o sistema reconhece R$ 100,00 como crédito líquido, e não como gasto

#### Scenario: Duas atualizações no mesmo dia
- **GIVEN** a pessoa registra duas atualizações de saldo no mesmo dia
- **WHEN** o sistema calcula o gasto livre do dia
- **THEN** usa a última atualização do dia e mantém as duas no histórico

### Requirement: Reconciliar planejado, realizado e disponível
O sistema SHALL manter a reconciliação do período: planejado SHALL ser igual a realizado mais disponível, e disponível SHALL ser igual ao saldo da poupança mais o saldo da conta corrente.

#### Scenario: Reconciliação com atualizações
- **GIVEN** o planejado do período é R$ 3.000,00, as despesas de poupança somam R$ 500,00 e o gasto livre reconhecido soma R$ 400,00
- **WHEN** a pessoa consulta os totais do período
- **THEN** o realizado é R$ 900,00, o disponível é R$ 2.100,00 e a soma dos dois saldos confere com esse disponível

#### Scenario: Reconciliação sem atualizações
- **GIVEN** não há nenhuma atualização de saldo
- **WHEN** a pessoa consulta os totais do período
- **THEN** o gasto livre é zero e o disponível é a soma do planejado de conta corrente com o saldo da poupança

#### Scenario: Gasto acima do plano
- **GIVEN** o gasto reconhecido ultrapassa o planejado do período
- **WHEN** a pessoa consulta os totais
- **THEN** o disponível aparece negativo e a reconciliação continua válida

### Requirement: Preservar a reserva transferida
A reserva SHALL ser um valor do orçamento, não uma categoria, e SHALL representar dinheiro transferido para fora do acompanhamento. O sistema MUST NOT incluir a reserva no disponível, na distribuição semanal ou no realizado.

#### Scenario: Reserva não vira categoria
- **GIVEN** a pessoa informa uma reserva no orçamento
- **WHEN** consulta as categorias e as semanas
- **THEN** a reserva não aparece como categoria nem recebe distribuição semanal

#### Scenario: Reserva fora do disponível
- **GIVEN** o orçamento tem reserva transferida
- **WHEN** a pessoa consulta o disponível do período
- **THEN** a reserva não compõe o disponível

#### Scenario: Reserva não é gasto
- **GIVEN** o orçamento tem reserva transferida
- **WHEN** a pessoa consulta o realizado do período
- **THEN** a reserva não compõe o realizado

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
