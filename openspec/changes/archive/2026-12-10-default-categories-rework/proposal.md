# Proposal

## Why

A tela de categorias padrão usa salvamento individual (botão "Salvar"/"Remover" por linha), o modal de adicionar categoria tem os botões colados nos campos, e o layout está básico.

## What Changes

- Tirar o salvamento individual e passar a um **único botão "Salvar"** para persistir todas as alterações (criar, editar, remover) de uma vez.
- Ajustar o modal de adicionar categoria (espaçamento dos botões em relação aos campos).
- Melhorar o layout (mais inline/compacto), reutilizando as skills de front-end design do Vaadin.

## Capabilities

### New Capabilities

<!-- Nenhuma -->

### Modified Capabilities

- `weekly-budget-planning`: salvamento em lote das categorias padrão.

## Impact

- `CategorySettingsView`, `CategoryTemplateFlow`/`CategoryTemplateUseCase` (salvamento em lote).
- `src/main/frontend/styles/narvane.css`.
