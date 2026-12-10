# Spec Delta

## MODIFIED Requirements

### Requirement: Manter ações principais acessíveis
O planejamento SHALL oferecer as ações de voltar para orçamentos, salvar o planejamento e consolidar distribuição no topo e no fim da página. As alterações de divisão, categorias e pesos SHALL ser persistidas por um único salvamento do planejamento.

#### Scenario: Ações no topo
- **WHEN** a pessoa abre o planejamento
- **THEN** vê as ações principais antes de percorrer as categorias

#### Scenario: Ações no fim
- **WHEN** a pessoa termina de ajustar as categorias
- **THEN** encontra as mesmas ações no fim da página

#### Scenario: Salvamento automático
- **WHEN** a pessoa ajusta a divisão, categorias ou pesos
- **THEN** a tela informa que as alterações serão persistidas por um único botão de salvar o planejamento

## ADDED Requirements

### Requirement: Atualizar o planejamento em tempo real
O planejamento SHALL recalcular os totais, os resumos semanais e o saldo a distribuir conforme a pessoa digita ou altera os valores (nos eventos de mudança e de perda de foco), sem recarregar a página, e SHALL persistir essas alterações somente ao salvar o planejamento.

#### Scenario: Atualização ao digitar
- **WHEN** a pessoa altera o total de uma categoria
- **THEN** os totais, o resumo semanal e o saldo a distribuir são recalculados imediatamente, sem recarregar a página

#### Scenario: Atualização ao sair do campo
- **WHEN** a pessoa edita um valor e move o foco para outro campo
- **THEN** os valores derivados são recalculados sem perder o texto digitado

#### Scenario: Persistência pelo salvamento
- **WHEN** a pessoa aciona salvar o planejamento
- **THEN** todas as alterações de divisão, categorias e pesos são persistidas de uma vez

### Requirement: Remover categoria do planejamento
O planejamento SHALL permitir remover uma categoria do orçamento, com confirmação, sem afetar as categorias padrão nem outros orçamentos.

#### Scenario: Remover uma categoria
- **GIVEN** o planejamento tem mais de uma categoria
- **WHEN** a pessoa remove uma categoria e confirma
- **THEN** a categoria e suas semanas são removidas do orçamento e os totais são recalculados

#### Scenario: Cancelar a remoção
- **WHEN** a pessoa cancela a confirmação de remoção
- **THEN** a categoria permanece no planejamento

#### Scenario: Padrões preservados
- **WHEN** a pessoa remove uma categoria do orçamento
- **THEN** as categorias padrão e os demais orçamentos não são alterados
