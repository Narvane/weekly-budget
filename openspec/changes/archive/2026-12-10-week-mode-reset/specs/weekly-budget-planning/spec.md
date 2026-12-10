# Spec Delta

## MODIFIED Requirements

### Requirement: Avisar antes de redistribuir ao mudar o modo das semanas
Mudar o modo de divisão das semanas SHALL pedir confirmação antes de reconstruir as semanas e resetar o planejamento. Ao confirmar, o sistema SHALL reconstruir as semanas, devolver todos os pesos para 100% e devolver os valores das categorias ao estado inicial, como ao abrir o orçamento pela primeira vez. Se a pessoa cancelar, o modo, os pesos e os valores SHALL permanecer inalterados.

#### Scenario: Pesos personalizados
- **GIVEN** uma categoria tem uma semana com peso diferente de 100%
- **WHEN** a pessoa muda o modo de divisão das semanas
- **THEN** o sistema explica que o planejamento será reconstruído e resetado (pesos e valores) e pede confirmação

#### Scenario: Cancelar a mudança
- **WHEN** a pessoa cancela a confirmação
- **THEN** o modo de divisão, os pesos e os valores permanecem inalterados

#### Scenario: Sem personalização
- **GIVEN** todas as semanas de todas as categorias estão com peso 100%
- **WHEN** a pessoa muda o modo de divisão das semanas
- **THEN** o sistema ainda pede confirmação, pois o reset apaga valores e pesos

#### Scenario: Confirmar a mudança
- **WHEN** a pessoa confirma a mudança
- **THEN** as semanas são reconstruídas, os pesos voltam a 100% e os valores das categorias voltam ao estado inicial, refletindo imediatamente sem recarregar a página
