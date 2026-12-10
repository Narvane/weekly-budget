# Design

## Context

`MainLayout` é um `AppLayout` compartilhado por todas as rotas, com um `SideNav` básico e sem nenhum estado de conteúdo. O tema é Aura customizado (`narvane.css`).

## Goals / Non-Goals

**Goals:**
- Menu lateral visualmente polido, reutilizando variáveis do tema Aura.
- Totalizador principal fixo na navbar, sem duplicar o que já está na tela.

**Non-Goals:**
- Reestruturar as rotas ou a navegação em si (pertence a `direct-navigation`).
- Publicar todos os totalizadores; apenas os principais.

## Decisions

- **Menu:** estilizar `SideNav`/`SideNavItem` via CSS no `narvane.css`, usando as variáveis `--aura-*` já existentes, e usar `addClassName` no layout para scoping.
- **Estado do totalizador:** criar um estado compartilhado no escopo da sessão (ex.: um componente/bean `AppShellState` acessível por `UI.getCurrent()`), que a view publica ao renderizar e o `MainLayout` observa. Alternativa considerada: injetar o valor direto no layout por rota — rejeitada por acoplar layout a rotas específicas.
- **Visibilidade por rolagem:** usar um listener de rolagem (ou `IntersectionObserver` via `executeJs`) no componente de conteúdo que detém o totalizador, para alternar a exibição na navbar quando o valor sai/entra na área visível. O totalizador na navbar reaproveita a mesma fonte do valor no conteúdo.

## Risks / Trade-offs

- [Acoplamento view ↔ layout] → mitigar centralizando a publicação no `AppShellState` e limpando ao navegar para outra tela.
- [Deteção de rolagem frágil em múltiplos tamanhos de tela] → manter fallback simples (sempre visível na navbar) caso a detecção falhe.
- [Duplicação de estado entre telas] → cada `beforeEnter` re-publica e limpa os totalizadores da tela anterior.

## Migration Plan

Nenhuma migração de dados.
