# Spec Delta

## MODIFIED Requirements

### Requirement: Atualizar o saldo pelo acompanhamento
O acompanhamento SHALL oferecer ações separadas para ajustar o saldo da conta corrente e consultar o histórico de atualizações, sem sair da tela. A ação de ajuste SHALL abrir somente o formulário, e o histórico SHALL abrir uma listagem em grid. Após uma alteração, o sistema SHALL recalcular os saldos, o gasto livre e os totais exibidos.

#### Scenario: Abrir a atualização
- **WHEN** a pessoa aciona a atualização de saldo
- **THEN** o sistema abre um formulário com data e saldo da conta corrente

#### Scenario: Salvar uma atualização
- **GIVEN** o formulário de ajuste está aberto
- **WHEN** a pessoa informa uma data e um saldo válidos e confirma
- **THEN** a atualização é salva e o acompanhamento é recalculado

#### Scenario: Consultar o histórico
- **GIVEN** existem atualizações de saldo no orçamento
- **WHEN** a pessoa aciona o histórico de ajustes
- **THEN** o sistema abre uma grid com data, saldo, gasto reconhecido e ações para editar ou remover cada atualização

#### Scenario: Corrigir ou remover pelo acompanhamento
- **GIVEN** o histórico de ajustes está aberto
- **WHEN** a pessoa edita ou remove uma atualização pela coluna de ações
- **THEN** a grid e os saldos e totais do acompanhamento são recalculados sem fechar o histórico

#### Scenario: Erro de validação
- **WHEN** a pessoa tenta salvar uma atualização inválida
- **THEN** o sistema mantém o formulário aberto e explica o erro, sem alterar os dados
