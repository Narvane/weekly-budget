# ux-feedback Specification

## Purpose

Define o comportamento consistente de notificações, indicadores de carregamento e modais em toda a aplicação.

## Requirements

### Requirement: Mensagens de sucesso e erro padronizadas

O sistema SHALL apresentar mensagens de sucesso e de erro em notificações tipo toast, em posição fixa e fora do centro da tela, com variante visual distinta para cada tipo e desaparecimento automático.

#### Scenario: Ação concluída com sucesso

- **WHEN** uma ação assíncrona conclui com sucesso
- **THEN** o sistema exibe um toast de sucesso em posição fixa, com estilo de sucesso, que desaparece automaticamente

#### Scenario: Ação falha

- **WHEN** uma ação assíncrona falha com uma mensagem de erro
- **THEN** o sistema exibe um toast de erro em posição fixa, com estilo de erro, que desaparece automaticamente

### Requirement: Feedback visual durante ações assíncronas

O sistema SHALL exibir um indicador de carregamento enquanto uma ação que depende de resposta do servidor está em andamento e SHALL removê-lo ao concluir, evitando que a tela pareça não responder.

#### Scenario: Ação em andamento

- **WHEN** o usuário dispara uma ação assíncrona (salvar, excluir, carregar lista)
- **THEN** o sistema exibe um indicador de carregamento no componente afetado ou na ação acionada

#### Scenario: Ação concluída ou falha

- **WHEN** a ação em andamento termina, com sucesso ou erro
- **THEN** o sistema remove o indicador de carregamento e exibe o resultado (toast) quando aplicável

### Requirement: Modais não fecham ao clicar fora

O sistema SHALL manter todos os modais abertos quando o usuário clica fora deles. Um modal SHALL fechar somente por ação explícita do usuário (botão Fechar, Cancelar, Salvar ou equivalente).

#### Scenario: Clique fora do modal

- **WHEN** o usuário clica fora da área de um modal aberto
- **THEN** o modal permanece aberto

#### Scenario: Fechamento explícito

- **WHEN** o usuário aciona o botão de fechar, cancelar ou concluir do modal
- **THEN** o modal fecha
