# Proposal

## Why

As mensagens de sucesso/erro usam `Notification.show(...)` espalhado pelas telas, muitas vezes em `Notification.Position.MIDDLE` (no meio da tela, padrão que incomoda), sem distinção visual clara entre sucesso e erro. Além disso, ações assíncronas não dão nenhum feedback de carregamento (parece que "nada aconteceu"), e os modais fecham ao clicar fora, comportamento que o usuário quer remover.

## What Changes

- Padronizar mensagens de sucesso e erro em **toasts** consistentes: posição fixa, variantes visuais distintas (sucesso/erro/info) e desaparecimento automático.
- Adicionar **indicadores de carregamento** (loaders) durante ações assíncronas que hoje não dão retorno visual.
- Fazer com que **todos os modais** deixem de fechar ao clicar fora; fechar apenas por ação explícita (botão Fechar/Cancelar/Salvar).
- Remover o uso de `Notification.Position.MIDDLE` e do `Notification.show` "cru" em todo o sistema.

## Capabilities

### New Capabilities

- `ux-feedback`: comportamento consistente de notificações, carregamento e modais em toda a aplicação.

### Modified Capabilities

<!-- Nenhum requisito de spec existente muda; é um novo comportamento transversal. -->

## Impact

- Todas as views (`HomeView`, `BudgetPlanningView`, `BudgetMonitoringView`, `CategorySettingsView`, `BudgetResumeView`).
- Todos os pontos que abrem `Dialog` (formulários de despesa, ajuste de saldo, confirmações, listagens em grid).
- Possível nova dependência de biblioteca de toast, ou uso do `Notification` do Vaadin com posição/duração padronizadas.
