# Spec Delta

## ADDED Requirements

### Requirement: Excluir orçamento e dados vinculados
O sistema SHALL permitir excluir um orçamento depois de uma confirmação explícita. A exclusão SHALL remover categorias, semanas, alocações, despesas e atualizações de saldo vinculados e SHALL atualizar a lista de orçamentos.

#### Scenario: Excluir com confirmação
- **GIVEN** um orçamento existente na lista
- **WHEN** a pessoa confirma a exclusão
- **THEN** o orçamento e todos os dados vinculados são removidos e a lista é atualizada

#### Scenario: Cancelar a exclusão
- **GIVEN** a pessoa abriu a confirmação de exclusão
- **WHEN** a pessoa cancela
- **THEN** o orçamento e seus dados permanecem inalterados

#### Scenario: Excluir orçamento em acompanhamento
- **GIVEN** um orçamento em acompanhamento com despesas e atualizações de saldo
- **WHEN** a pessoa confirma a exclusão
- **THEN** o orçamento, as despesas e o histórico de saldo são removidos em cascata

#### Scenario: Orçamento não encontrado
- **GIVEN** o orçamento já não existe
- **WHEN** a pessoa tenta excluí-lo
- **THEN** o sistema informa que o orçamento não foi encontrado e mantém a lista como está
