# Spec Delta

## ADDED Requirements

### Requirement: Exibir saldos e reserva no acompanhamento
O acompanhamento SHALL exibir no topo o saldo da poupança, o saldo da conta corrente e a reserva transferida, junto dos totais de planejado, realizado e disponível do período. O sistema SHALL indicar a data da última atualização de saldo.

#### Scenario: Saldos visíveis no topo
- **GIVEN** um orçamento consolidado
- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê os cards de saldo da poupança, saldo da conta corrente e reserva transferida

#### Scenario: Reconciliação visível
- **WHEN** a pessoa consulta os totais do período
- **THEN** o planejado é igual ao realizado mais o disponível, e o disponível é igual à soma dos dois saldos

#### Scenario: Sem atualização de saldo
- **GIVEN** o orçamento não tem nenhuma atualização de saldo
- **WHEN** a pessoa abre o acompanhamento
- **THEN** o saldo da conta corrente mostra o valor inicial planejado e a tela indica que ainda não houve atualização

#### Scenario: Data da última atualização
- **GIVEN** o orçamento tem atualizações de saldo
- **WHEN** a pessoa consulta o card de saldo da conta corrente
- **THEN** a data da atualização usada é exibida

### Requirement: Exibir o gasto livre reconhecido na semana
O bloco de conta corrente de cada semana SHALL exibir o total planejado, o gasto livre reconhecido na semana e o disponível resultante. As linhas individuais de categoria de conta corrente, quando existirem, SHALL continuar sem realizado individual.

#### Scenario: Semana com atualização
- **GIVEN** uma semana contém uma atualização de saldo que reconheceu gasto livre
- **WHEN** a pessoa consulta a semana
- **THEN** o bloco de conta corrente mostra o gasto livre reconhecido e o disponível da semana reduzido por ele

#### Scenario: Semana sem atualização
- **GIVEN** uma semana não contém nenhuma atualização de saldo
- **WHEN** a pessoa consulta a semana
- **THEN** o gasto livre reconhecido aparece como indisponível e o disponível da conta corrente permanece igual ao planejado da semana

#### Scenario: Categoria de conta corrente
- **GIVEN** a semana tem uma linha de categoria de conta corrente
- **WHEN** a pessoa consulta essa linha
- **THEN** o realizado da linha continua indisponível, e o gasto livre aparece no resumo do bloco

#### Scenario: Total do período inclui o gasto reconhecido
- **WHEN** a pessoa consulta o total de realizado do período
- **THEN** ele inclui o gasto livre reconhecido nas atualizações de saldo

### Requirement: Atualizar o saldo pelo acompanhamento
O acompanhamento SHALL oferecer uma ação para registrar, corrigir ou remover atualizações de saldo da conta corrente sem sair da tela. Após uma alteração, o sistema SHALL recalcular os saldos, o gasto livre e os totais exibidos.

#### Scenario: Abrir a atualização
- **WHEN** a pessoa aciona a atualização de saldo
- **THEN** o sistema abre um formulário com data e saldo da conta corrente

#### Scenario: Salvar uma atualização
- **GIVEN** o formulário de atualização está aberto
- **WHEN** a pessoa informa uma data e um saldo válidos e confirma
- **THEN** a atualização é salva e o acompanhamento é recalculado

#### Scenario: Corrigir ou remover pelo acompanhamento
- **GIVEN** existem atualizações de saldo no orçamento
- **WHEN** a pessoa edita ou remove uma atualização pelo acompanhamento
- **THEN** os saldos e os totais são recalculados

#### Scenario: Erro de validação
- **WHEN** a pessoa tenta salvar uma atualização inválida
- **THEN** o sistema mantém o formulário aberto e explica o erro, sem alterar os dados
