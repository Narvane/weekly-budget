# Proposal

## Why

O ajuste de saldo precisa de validações mais robustas para evitar erros inesperados. Além disso, quando o saldo informado é maior que o observado anteriormente (excedente), é preciso avisar a pessoa para conferir a conta e transferir o valor excedente para a reserva, tirando-o da conta corrente.

## What Changes

- Adicionar **confirmação/aviso de excedente**: ao informar um saldo maior que o observado anteriormente, alertar para conferir e mover o excedente para a reserva.
- Mapear e validar os **casos de falha** do ajuste de saldo (valor vazio/inválido, data fora do período, data futura, orçamento fora do acompanhamento, atualização inexistente).

## Capabilities

### New Capabilities

<!-- Nenhuma -->

### Modified Capabilities

- `account-balances`: confirmação de excedente e validações da atualização de saldo.

## Impact

- `BalanceUpdateUseCase`, `BalanceUpdateFlow`, `BudgetMonitoringView` (`openBalanceFormDialog`).
