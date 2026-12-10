# Tasks

## 1. Validações

- [x] 1.1 Revisar `BalanceUpdateUseCase` e `openBalanceFormDialog` contra o mapa de casos de falha e verificar (testes/manual) que valor vazio/inválido, data vazia/fora do período/futura e orçamento fora do acompanhamento são rejeitados com mensagem no campo certo

## 2. Aviso de excedente

- [x] 2.1 Detectar excedente (novo saldo maior que o observado anterior) no fluxo de ajuste e exibir confirmação que sugere transferir a diferença para a reserva, verificando que o aviso só aparece quando o saldo aumenta
