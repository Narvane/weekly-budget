# Design

## Context

`BalanceUpdateUseCase.update` já valida estágio (`TRACKING`), data dentro do período, data não futura e saldo não nulo. `computeBalances` calcula o reconhecido como `saldoAnterior − saldoNovo`, então um saldo maior que o anterior gera reconhecido negativo (excedente). A view valida campo vazio via `BrMoneyField.validateRequired()`.

## Goals / Non-Goals

**Goals:**
- Avisar e confirmar quando a atualização indica excedente.
- Cobrir os casos de falha de forma explícita e consistente.

**Non-Goals:**
- Alterar o cálculo do gasto livre (continua por diferença entre atualizações).

## Decisions

- **Detecção de excedente:** comparar o novo saldo com o saldo efetivo anterior (o `previous` do cálculo de balanço, ou a última atualização observada). Quando `novo > anterior`, o fluxo sinaliza excedente e a view mostra uma confirmação que sugere transferir a diferença para a reserva.
- **Mapa de casos de falha** (cada um já coberto no domínio ou na view, e a tarefa confirma todos):
  - valor vazio ou não numérico → view (`validateRequired`);
  - data vazia → view;
  - data fora do período → `BalanceUpdateUseCase`;
  - data futura → `BalanceUpdateUseCase`;
  - orçamento fora do acompanhamento → `BalanceUpdateUseCase`;
  - atualização inexistente ao editar/remover → `BalanceUpdateUseCase`;
  - duas atualizações no mesmo dia → vale a última (já definido no cálculo).

## Risks / Trade-offs

- [Excedente legítimo (depósito) ser tratado como erro] → a confirmação é um aviso, não um bloqueio; a pessoa pode prosseguir.
- [Detecção de excedente divergir do valor "anterior" esperado] → usar exatamente o saldo observado anterior usado no cálculo de reconhecimento.

## Migration Plan

Nenhuma migração de dados.
