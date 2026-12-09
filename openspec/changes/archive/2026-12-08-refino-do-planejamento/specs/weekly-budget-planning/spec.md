# Spec Delta

## ADDED Requirements

### Requirement: Destacar a semana atual no planejamento
O planejamento SHALL destacar a semana que contém a data atual no resumo semanal e nos cards de semana das categorias. Quando a data atual não pertencer a nenhuma semana do orçamento, nenhuma semana SHALL ser destacada.

#### Scenario: Semana atual no período
- **GIVEN** a data atual pertence a uma das semanas do orçamento
- **WHEN** a pessoa consulta o planejamento
- **THEN** a semana correspondente aparece destacada no resumo e nos cards de categoria

#### Scenario: Data atual fora do período
- **GIVEN** a data atual não pertence a nenhuma semana do orçamento
- **WHEN** a pessoa consulta o planejamento
- **THEN** nenhuma semana aparece destacada

### Requirement: Exibir sugestão diária no resumo semanal
O resumo semanal SHALL exibir, para cada semana, a sugestão diária calculada como o total planejado da semana dividido pela quantidade de dias da semana.

#### Scenario: Sugestão diária por semana
- **GIVEN** uma semana tem R$ 700,00 planejados em 7 dias
- **WHEN** a pessoa consulta o resumo semanal
- **THEN** a sugestão diária aparece como R$ 100,00

#### Scenario: Sugestão recalculada
- **WHEN** a pessoa altera o total de uma categoria ou o peso de uma semana
- **THEN** a sugestão diária do resumo é recalculada

#### Scenario: Semana sem valores
- **GIVEN** uma semana está com zero em todas as categorias
- **WHEN** o resumo é exibido
- **THEN** a sugestão diária aparece como zero

### Requirement: Avisar sobre poupança não distribuída
O planejamento SHALL exibir um aviso quando a soma das categorias de poupança for diferente do disponível para poupança. O aviso SHALL indicar quanto falta distribuir ou quanto as categorias ultrapassam o disponível, e SHALL aparecer também na confirmação de consolidação. O aviso MUST NOT impedir a consolidação.

#### Scenario: Poupança não distribuída
- **GIVEN** o disponível para poupança é R$ 3.000,00 e as categorias somam R$ 2.500,00
- **WHEN** a pessoa consulta o planejamento
- **THEN** o sistema avisa que R$ 500,00 ainda não foram distribuídos

#### Scenario: Categorias acima do disponível
- **GIVEN** as categorias de poupança somam mais que o disponível
- **WHEN** a pessoa consulta o planejamento
- **THEN** o sistema avisa quanto as categorias ultrapassam o disponível

#### Scenario: Poupança totalmente distribuída
- **GIVEN** as categorias de poupança somam exatamente o disponível
- **WHEN** a pessoa consulta o planejamento
- **THEN** nenhum aviso de poupança não distribuída é exibido

#### Scenario: Aviso na consolidação
- **GIVEN** existe diferença entre distribuído e disponível
- **WHEN** a pessoa abre a confirmação de consolidação
- **THEN** o diálogo mostra o mesmo aviso antes de confirmar

### Requirement: Manter ações principais acessíveis
O planejamento SHALL oferecer as ações de voltar para orçamentos e consolidar distribuição no topo e no fim da página, e SHALL informar que as alterações são salvas automaticamente.

#### Scenario: Ações no topo
- **WHEN** a pessoa abre o planejamento
- **THEN** vê as ações principais antes de percorrer as categorias

#### Scenario: Ações no fim
- **WHEN** a pessoa termina de ajustar as categorias
- **THEN** encontra as mesmas ações no fim da página

#### Scenario: Salvamento automático
- **WHEN** a pessoa ajusta a divisão, uma categoria ou um peso
- **THEN** a tela informa que as alterações são salvas automaticamente
