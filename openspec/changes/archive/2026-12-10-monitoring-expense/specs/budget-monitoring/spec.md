# Spec Delta

## ADDED Requirements

### Requirement: Registrar despesa direto na linha da categoria
O acompanhamento SHALL oferecer, em cada linha de categoria de poupança, uma ação discreta de adicionar despesa que abre o modal de despesa com aquela categoria já selecionada.

#### Scenario: Adicionar despesa pela linha
- **GIVEN** uma semana com uma categoria de poupança
- **WHEN** a pessoa aciona a ação de adicionar despesa na linha dessa categoria
- **THEN** o modal de despesa abre com aquela categoria pré-selecionada

#### Scenario: Data padrão da semana
- **GIVEN** a pessoa aciona a ação de adicionar despesa na linha de uma semana
- **THEN** o modal abre com a data padrão da semana, ainda editável
