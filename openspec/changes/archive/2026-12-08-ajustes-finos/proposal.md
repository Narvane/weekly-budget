# Proposal

## Why

Uma atualização de saldo com data futura entra nos totais do período, mas o gráfico diário só mostra até o dia atual, criando divergência entre o topo e os gráficos. Além disso, alguns alinhamentos e larguras nas telas de planejamento, despesas e acompanhamento quebram a leitura, principalmente em janelas estreitas.

## What Changes

- Rejeitar **atualização de saldo com data futura**, mantendo a data dentro do período e não depois de hoje.
- Corrigir o alinhamento do botão "Salvar divisão", que hoje fica na linha dos campos e desce junto com o texto de ajuda.
- Mover o badge da conta para o cabeçalho do card de categoria de poupança, deixando a linha de nome/total/botão mais limpa.
- Deixar o campo de data da despesa com a mesma largura dos demais campos do modal.
- Fazer as linhas de despesa e de histórico de saldo ocuparem a largura total do modal.
- Conter o overflow dos gráficos dentro dos cards, principalmente em larguras reduzidas.
- Revisar outros pequenos desalinhamentos encontrados durante a verificação.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `account-balances`: a atualização de saldo passa a rejeitar datas futuras.

## Impact

- **Aplicação**: `BalanceUpdateUseCase` ganha a validação com o `Clock`.
- **Interface**: `BudgetPlanningView`, `BudgetMonitoringView` e CSS do acompanhamento/planejamento.
- **Sem migração, sem dependência nova e sem mudança de cálculo.**
- As correções de layout são de apresentação; não alteram regras de negócio.
