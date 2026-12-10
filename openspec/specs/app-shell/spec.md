# app-shell Specification

## Purpose

Define o comportamento do menu lateral e da barra de navegação fixa, incluindo a exibição de totalizadores principais.

## Requirements

### Requirement: Totalizadores principais na barra de navegação

A barra de navegação SHALL exibir, de forma fixa, os totalizadores principais do contexto atual (por exemplo, o saldo a distribuir no planejamento). Um totalizador SHALL aparecer na barra quando o valor correspondente deixa de estar visível na área de conteúdo, e SHALL não duplicar o valor quando ele já está visível.

#### Scenario: Totalizador fora da área visível

- **GIVEN** o usuário está no planejamento e rolou a página até o totalizador sair da área visível
- **WHEN** a página é rolada
- **THEN** a barra de navegação passa a exibir o totalizador principal correspondente

#### Scenario: Totalizador visível

- **GIVEN** o totalizador principal está visível na área de conteúdo
- **WHEN** a página é exibida
- **THEN** a barra de navegação não duplica o valor que já está visível

### Requirement: Menu lateral com identidade visual do tema

O menu lateral SHALL apresentar estilização coerente com o tema da aplicação, com destaque visual claro do item ativo e leitura confortável dos itens de navegação.

#### Scenario: Identificar o item ativo

- **WHEN** o usuário navega para uma tela
- **THEN** o item correspondente no menu lateral aparece destacado como ativo

#### Scenario: Leitura dos itens

- **WHEN** o menu lateral é exibido
- **THEN** os itens apresentam contraste e espaçamento adequados, sem depender apenas de cor para indicar estado
