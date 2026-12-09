# Design

## Context

A atualização de saldo já tem `Clock` no caso de uso, então a validação de data futura é uma checagem local. Os problemas de layout estão em três pontos: o card de divisão do salário no planejamento, o cabeçalho dos cards de categoria, o modal de despesas e os gráficos do acompanhamento.

Ver `proposal.md` para a motivação. A spec principal de `account-balances` já existe.

Restrições:

- O modal de despesas e o histórico de saldo são compartilhados com o acompanhamento.
- Os gráficos usam ApexCharts já configurado.
- O CSS deve evitar alterar telas não relacionadas.
- Sem migração e sem teste automatizado.

## Goals / Non-Goals

**Goals:**

- Rejeitar data futura na atualização de saldo.
- Alinhar o botão de salvar divisão com os campos, não com o texto de ajuda.
- Limpar o cabeçalho dos cards de poupança.
- Padronizar larguras no modal de despesas e nas listas.
- Conter o overflow dos gráficos em qualquer largura.

**Non-Goals:**

- Alterar cálculos, saldos, gráficos ou regras de consolidação.
- Redesenhar as telas por completo.
- Mudar o comportamento do modal além de largura/alinhamento.

## Decisions

### Data futura

Em `BalanceUpdateUseCase.update`, depois de validar o período e antes de salvar:

```java
if (effectiveOn.isAfter(LocalDate.now(clock))) {
    throw new IllegalArgumentException("A data da atualização não pode estar no futuro.");
}
```

A mensagem é exibida pelo fluxo existente e o formulário permanece aberto, como nos outros erros de validação.

### Card de divisão do salário

Separar o formulário da ação:

- linha 1: campos de conta corrente e reserva;
- linha 2: botão "Salvar divisão" alinhado à direita.

Assim o botão não é mais alinhado ao fim do texto de ajuda dos campos. A nota de salário e os cards de resumo continuam abaixo.

### Cabeçalho dos cards de categoria

Mover o badge "Poupança · despesa acompanhada" para a linha do título do card, ao lado de "Ajustar categoria". A linha de edição fica apenas com nome, total e botão de salvar, alinhados pelo fim. O nome recebe `flex-grow` para ocupar o espaço disponível e o botão não fica espremido.

### Modal de despesas

- `DatePicker` da data da despesa recebe `setWidthFull()`.
- `.monitoring-expense-row` e `.monitoring-balance-row` recebem `width: 100%`, para as linhas ocuparem o modal em vez de encolherem para o conteúdo.
- A lista continua com rolagem vertical própria.

### Gráficos

Adicionar contenção aos contêineres:

```css
.monitoring-chart-card { min-width: 0; max-width: 100%; overflow: hidden; }
.monitoring-chart { min-width: 0; max-width: 100%; overflow: hidden; }
```

O host do gráfico geral recebe a classe `monitoring-chart-card` para ter o mesmo comportamento. Isso impede que o SVG com largura calculada empurre a página ou seja cortado na horizontal.

### Auditoria adicional

Durante a verificação, revisar:

- alinhamento dos badges de semana atual em títulos estreitos;
- linhas de despesa e histórico em largura reduzida;
- rodapé do modal e botões;
- cards de resumo e ações no topo;
- gráficos na largura normal e reduzida.

Correções pontuais de espaçamento ou `min-width` entram no mesmo ajuste, sem mudar comportamento.

## Risks / Trade-offs

- [CSS compartilhado entre acompanhamento e planejamento] -> usar classes específicas (`monitoring-*`, `planning-*`) e verificar as duas telas.
- [Overflow hidden pode cortar o gráfico em vez de redimensioná-lo] -> validar na largura normal e reduzida; o ApexCharts já escuta resize.
- [Data futura pode ser usada para planejamento] -> a atualização representa saldo observado, não previsão; a mensagem explica a restrição.
- [Sem testes automatizados] -> checklist manual de datas, alinhamentos, modais e gráficos.

## Migration Plan

1. Adicionar a validação de data futura e o cenário na spec.
2. Ajustar o card de divisão e o cabeçalho das categorias.
3. Ajustar o modal de despesas e as listas.
4. Ajustar a contenção dos gráficos.
5. Compilar, empacotar e verificar no navegador.

Rollback: reverter os arquivos; sem migração de banco.

## Open Questions

Nenhuma. O ajuste é de validação e apresentação, sem novas regras de negócio.
