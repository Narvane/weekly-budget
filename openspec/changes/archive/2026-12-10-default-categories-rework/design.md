# Design

## Context

`CategorySettingsView` renderiza cada template com botões "Salvar" e "Remover" por linha (salvamento individual), e o modal de adicionar usa os botões logo abaixo dos campos sem espaçamento adequado.

## Goals / Non-Goals

**Goals:**
- Um único salvamento para todas as alterações de categorias padrão.
- Modal com espaçamento adequado.
- Layout mais compacto/inline.

**Non-Goals:**
- Remover o seletor de tipo e a categoria "gastos livres" (isso é feito pelo change de domínio `current-account-domain`).

## Decisions

- **Salvamento em lote:** manter um rascunho local da lista de templates (adicionar/editar/remover marcados) e um único botão "Salvar" que persiste tudo via uma operação em lote no use case.
- **Modal:** separar os campos dos botões (rodapé do `Dialog` ou margem), eliminando o aspecto "colado".
- **Layout:** aplicar a skill `vaadin-frontend-design` para linhas mais compactas (campos inline) com menos espaço vertical.

## Risks / Trade-offs

- [Alterações em lote parcialmente inválidas] → validar cada linha antes de salvar e informar qual campo está inválido, sem salvar parcialmente.
- [Sair sem salvar e perder edições] → comportamento definido na spec (descarte), com possibilidade futura de aviso de alterações pendentes.

## Migration Plan

Nenhuma migração de dados.
