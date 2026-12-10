# Design

## Context

Vaadin 25.3 (Flow), tema Aura customizado em `src/main/frontend/styles/narvane.css`. As views usam `com.vaadin.flow.component.notification.Notification` diretamente e `Dialog` sem configuração global de fechamento. Não há nenhuma abstração de feedback hoje.

## Goals / Non-Goals

**Goals:**
- Um único ponto de entrada para toasts de sucesso/erro/info, reutilizável por todas as views.
- Indicador de carregamento reutilizável, sem recriar lógica em cada tela.
- Comportamento uniforme de "não fechar ao clicar fora" em todos os `Dialog`.

**Non-Goals:**
- Redesenhar os formulários em si (isso pertence aos changes de planejamento/acompanhamento/categorias).
- Substituir o componente de gráfico ou a estrutura de rotas.

## Decisions

- **Toast:** usar o `Notification` nativo do Vaadin com `Position` fixa (canto inferior) e duração padrão, centralizado numa classe utilitária `Feedback` (ou similar) que expõe `success`, `error`, `info`. Evita nova dependência e aproveita o tema Aura. Alternativa considerada: biblioteca de toast externa — rejeitada por adicionar dependência sem necessidade.
- **Loader:** usar `ProgressBar` (indeterminada) ou desabilitar o botão acionado com `setEnabled(false)` durante a ação. A escolha por ação fica documentada nas tarefas; a regra é nunca deixar a ação sem retorno visual.
- **Modais:** definir `setCloseOnOutsideClick(false)` em todos os `Dialog`. Como são criados inline em várias views, a tarefa percorre cada criação e aplica a flag. Alternativa: subclasse ou helper de fábrica de dialog — avaliada, mas mantida como opcional para não forçar refactor de todos os call sites.

## Risks / Trade-offs

- [Perder algum `Dialog` sem a flag] → tarefa de verificação com grep por `new Dialog(` e checklist de todos os call sites.
- [Toast sobreposto em telas com muitos modais] → posição fixa no canto evita sobrepor o conteúdo central.
- [Loader deixado para trás em erro] → usar bloco `try/finally` ou listener de conclusão para sempre remover o indicador.

## Migration Plan

Nenhuma migração de dados. Mudança apenas em componentes de UI.
