# Tasks

## 1. Utilitário de feedback

- [x] 1.1 Criar utilitário de toast (`success`/`error`/`info`) e substituir todos os `Notification.show(...)` espalhados, verificando que nenhuma view usa `Position.MIDDLE` nem `Notification.show` cru (grep por `Notification.show`)
- [x] 1.2 Definir posição fixa e duração padrão do toast no tema, verificando visualmente que aparece fora do centro e some sozinho

## 2. Loaders

- [x] 2.1 Adicionar indicador de carregamento (ProgressBar indeterminada ou botão desabilitado) às ações assíncronas (salvar/excluir/abrir) de `BudgetPlanningView`, `BudgetMonitoringView` e `CategorySettingsView`, verificando que o indicador some ao concluir (sucesso ou erro)

## 3. Modais

- [x] 3.1 Aplicar `setCloseOnOutsideClick(false)` em todos os `Dialog` e verificar por grep (`new Dialog(`) que nenhum modal fecha ao clicar fora
