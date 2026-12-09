# Proposal

## Why

A tela de acompanhamento atual organiza o orçamento por categoria e coloca as semanas dentro de cada categoria. O uso real é controlar a semana: saber quanto ainda pode ser gasto por dia e por categoria antes de gastar. A hierarquia atual esconde esse número e força a pessoa a somar semanas mentalmente.

## What Changes

- Inverter a tela de acompanhamento: cada semana passa a ser uma seção principal, todas abertas, em ordem cronológica.
- Dentro de cada semana, listar as categorias como linhas, separadas em dois blocos: **Poupança** e **Conta corrente**.
- Mostrar no cabeçalho da semana o disponível, os dias restantes e a sugestão diária agregada (informação auxiliar), com destaque para a semana atual.
- Mostrar em cada linha de categoria o planejado, o realizado, o disponível e a sugestão diária daquela categoria naquela semana. Categoria de conta corrente não exibe realizado (`--`) até a futura função de ajuste de saldo.
- Remover os totais por categoria do período inteiro e a barra de progresso por categoria, mantendo apenas os totais gerais do orçamento no topo.
- Mover a gestão de despesas para um modal único: lista todas as despesas do orçamento com filtro por semana; registrar, editar e remover acontecem nele. A data da despesa define a semana nos cálculos, sem vínculo explícito de semana.
- Manter inalterados o domínio, o banco e o cálculo de disponibilidade e sugestão diária.

## Capabilities

### New Capabilities

- `budget-monitoring`: acompanhamento do orçamento consolidado com foco semanal, incluindo a leitura por semana e a gestão de despesas em modal.

### Modified Capabilities

<!-- Nenhuma. A capability budget-monitoring ainda não está sincronizada em openspec/specs/; ela existe apenas como delta da mudança orcamento-v2-vaadin. -->

## Impact

- `BudgetMonitoringView`: reescrita do render para semana -> blocos -> linhas de categoria.
- `BudgetMonitoringOutputPort` e `BudgetMonitoringPresenter`: estado organizado por semana, com totais semanais e itens de despesa identificando a categoria.
- `BudgetMonitoringUseCase`: agrupamento das alocações por semana em vez de por categoria, preservando os cálculos atuais.
- `src/main/frontend/styles/narvane.css`: classes novas com escopo do acompanhamento; `.week-card` e `.week-grid` são compartilhadas com o planejamento e não devem ser alteradas.
- Sem migração de banco, sem API externa e sem mudança de regra de negócio.
- Dependência de organização: `orcamento-v2-vaadin` está completa mas não arquivada; arquivar ou sincronizar essa mudança consolida a capability `budget-monitoring` antes de aplicar esta.
