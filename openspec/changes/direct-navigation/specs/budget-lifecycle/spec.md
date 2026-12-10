# Spec Delta

## MODIFIED Requirements

### Requirement: Encontrar e retomar orçamentos salvos
O sistema MUST exibir uma lista de orçamentos com nome, período e etapa atual, permitindo abrir qualquer item diretamente na tela da sua etapa — planejamento para rascunhos e planejamentos, acompanhamento para orçamentos consolidados — sem uma tela intermediária de resumo.

#### Scenario: Retomar um rascunho
- **GIVEN** um orçamento foi salvo na primeira etapa
- **WHEN** a pessoa o abre na lista
- **THEN** o sistema abre diretamente a etapa de planejamento ainda não consolidada

#### Scenario: Abrir um orçamento em acompanhamento
- **GIVEN** um orçamento foi consolidado
- **WHEN** a pessoa o abre na lista
- **THEN** o sistema abre diretamente a etapa de acompanhamento sem alterar sua distribuição
