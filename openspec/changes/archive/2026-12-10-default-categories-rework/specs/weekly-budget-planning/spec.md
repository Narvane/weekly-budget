# Spec Delta

## ADDED Requirements

### Requirement: Salvar categorias padrão em um único passo
A tela de categorias padrão SHALL permitir criar, editar e remover categorias em lote e persistir todas as alterações por um único salvamento.

#### Scenario: Salvar alterações em lote
- **WHEN** a pessoa cria, edita ou remove categorias e aciona salvar
- **THEN** todas as alterações são persistidas de uma vez

#### Scenario: Descarte ao sair sem salvar
- **WHEN** a pessoa sai da tela sem acionar salvar
- **THEN** as alterações ainda não salvas são descartadas
