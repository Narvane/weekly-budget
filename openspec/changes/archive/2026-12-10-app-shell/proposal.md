# Proposal

## Why

O menu lateral (`SideNav` em `MainLayout`) está muito básico visualmente, e os totalizadores importantes (ex.: "saldo a distribuir" no planejamento) ficam no topo do conteúdo e somem ao rolar, obrigando o usuário a voltar ao topo para consultá-los.

## What Changes

- Melhorar a estilização do menu lateral (sidebar), coerente com o tema Aura.
- Exibir os totalizadores **principais** na barra de navegação (navbar), de forma fixa (sticky), visíveis quando o valor correspondente deixa de estar visível na área de conteúdo.

## Capabilities

### New Capabilities

- `app-shell`: comportamento do menu lateral e da barra de navegação fixa (totalizadores e navegação).

### Modified Capabilities

<!-- Nenhum requisito de spec existente muda. -->

## Impact

- `MainLayout` (SideNav, navbar, DrawerToggle).
- Views que publicam o estado do totalizador para a navbar (inicialmente `BudgetPlanningView`).
- `src/main/frontend/styles/narvane.css` (estilos do menu).
