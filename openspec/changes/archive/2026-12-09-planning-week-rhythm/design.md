# Design

## Context

Ver `proposal.md` para a motivação. Hoje `BudgetPlanningView.adjust()` chama `renderState()`, que limpa e recria `splitSummary`, `weeklySummary` e `categories` a cada `+`/`−`. Isso explica o pulo de rolagem, a perda de foco, os cliques rápidos descartados e os textos digitados apagados. O resumo semanal já soma as categorias por semana (`weeklySummaryCards`), então o agregado do topo não exige mudança de domínio.

O `PlanningView` já entrega, por categoria, as semanas com posição, datas, peso e valor planejado. A tela é Vaadin Flow com Aura 25.3.7, estilos globais em `src/main/frontend/styles/narvane.css`, sem tema escuro. Não há infraestrutura de testes no projeto hoje.

## Goals / Non-Goals

**Goals:**

- Atualizar o ajuste de peso sem recriar a página, preservando rolagem, foco, texto digitado e cliques rápidos.
- Classificar e representar o ritmo de cada semana por categoria e no agregado do mês.
- Usar uma paleta divergente muted (vermelho → âmbar → verde) coerente com o app, com contraste e alternativas não cromáticas.
- Exibir um mapa compacto do mês no topo.
- Corrigir os problemas de usabilidade levantados: heading de poupança, grade em larguras médias, semana atual e aviso ao trocar o modo das semanas.

**Non-Goals:**

- Alterar o algoritmo de distribuição, o modelo de dados, a persistência ou as APIs.
- Implementar auto-save no blur para divisão/categoria; os botões de confirmação continuam, e a mensagem será corrigida.
- Tema escuro, novos gráficos ou mudanças na tela de acompanhamento.
- Unificar a consolidação ou o fluxo de despesas.

## Decisions

### 1. Atualização in-place com referências de componentes

`renderState()` continua sendo o caminho estrutural: abertura, salvamento da divisão, salvamento de categoria e troca do modo das semanas. Para o ajuste de peso, criar um caminho leve:

- Ao montar cada card, guardar referências em mapas: `categoryId -> { weekId -> { amount H2, weight label, minus, plus } }`, `weekId -> { summary total/current/savings/daily, chip, map chip }`.
- `adjust()` chama `adjustWeekWeight`, lê `presenter.state()` e atualiza apenas os rótulos da categoria clicada e do resumo/mapa. Não chama `renderState()`.
- Como o botão não é removido, o foco permanece e cliques rápidos continuam chegando ao servidor. O Vaadin enfileira os eventos; ambos são aplicados.
- Se `presenter.state()` vier nulo (orçamento não editável ou erro de domínio), mostrar a mensagem, reabrir o orçamento com `open(budgetId)` e fazer um `renderState()` de recuperação. Esse é o único caminho de ajuste que pode reposicionar a tela, e só em erro.
- O resumo da divisão não muda ao ajustar pesos, porque a distribuição preserva o total da categoria. Não é preciso recriá-lo.

Alternativa considerada: salvar/restaurar `scrollTop` e foco em volta do `renderState()`. É um paliativo: não corrige cliques perdidos, texto digitado apagado nem o custo de recriar todos os cards.

### 2. Cálculo do ritmo em um helper puro

Criar um helper de apresentação (por exemplo, `WeekRhythm`) no pacote de componentes da view, sem dependência de Vaadin, para permitir teste unitário. Ele recebe valores e dias e devolve o nível:

```
periodDays = soma dos dias de todas as semanas
categoryDailyAverage = total da categoria / periodDays
weekDaily = valor da semana / dias da semana
ratio = weekDaily / categoryDailyAverage
```

Para o agregado do mês:

```
weekTotal = soma do valor planejado de todas as categorias naquela semana
periodTotal = soma dos totais de todas as semanas
periodDailyAverage = periodTotal / periodDays
ratio = (weekTotal / dias da semana) / periodDailyAverage
```

Faixas:

| `ratio` | Nível | Rótulo | Seta |
|---|---|---|---|
| `< 0,80` | 1 | Muito apertada | `↓` |
| `0,80 – 0,90` | 2 | Apertada | `↓` |
| `0,90 – 1,10` | 3 | Equilibrada | `=` |
| `1,10 – 1,20` | 4 | Folgada | `↑` |
| `> 1,20` | 5 | Muito folgada | `↑` |
| total 0 / sem dias | 0 | Sem valor | — |

Usar `BigDecimal` com escala 4 nas comparações, para evitar surpresas de arredondamento. O nível 3 é a faixa neutra de ±10%; semanas iguais caem todas nele. A referência é sempre a média da própria categoria (ou do período, no topo), e não o peso de 100%. Por isso uma semana de 100% pode aparecer verde quando as outras estão em 60%; a média da categoria aparece no cabeçalho para explicar isso.

Alternativa considerada: usar o peso bruto (`100%` = amarelo). É mais direto, mas perde o formato de altos e baixos dentro da categoria e ignora durações diferentes.

### 3. Paleta, tokens e acessibilidade

Tokens em `:root` de `narvane.css`, com valores explícitos para auditoria de contraste:

```css
--rhythm-0-bg: #f6f8f3; --rhythm-0-border: #e5ebe2;

--rhythm-1-bg: #f0d7d1; --rhythm-1-border: #ebbfb9;
--rhythm-1-rail: #8f3f3b; --rhythm-1-ink: #8f3f3b;

--rhythm-2-bg: #f3e4df; --rhythm-2-border: #efd1cb;
--rhythm-2-rail: #a95c54; --rhythm-2-ink: #a95c54;

--rhythm-3-bg: #fbf8ec; --rhythm-3-border: #efe7cf;
--rhythm-3-rail: #ab8829; --rhythm-3-ink: #173d36; --rhythm-3-chip: #8a6a1f;

--rhythm-4-bg: #dfeae2; --rhythm-4-border: #c8dcd1;
--rhythm-4-rail: #3f7d63; --rhythm-4-ink: #3f7d63;

--rhythm-5-bg: #d0e1d6; --rhythm-5-border: #b4cfc1;
--rhythm-5-rail: #23604a; --rhythm-5-ink: #23604a;

--rhythm-2-chip: #8f3f3b;
--rhythm-4-chip: #23604a;
--rhythm-5-chip: #23604a;
--rhythm-secondary-ink: #4c665e;
```

- O card recebe `data-rhythm="1..5"`; o CSS aplica fundo, borda e `box-shadow: inset 4px 0 var(--rhythm-*-rail)`.
- O valor grande usa `--rhythm-*-ink`. No nível 3 ele é **neutro** (`#173d36`) para não puxar a leitura para marrom; o chip mantém o dourado `#8a6a1f`.
- O chip fica na linha da data, com seta + rótulo, `title` e `aria-label` com o nome completo (“Muito apertada”, etc.). A legenda no resumo mostra as três famílias e a regra de comparação.
- Cor nunca é o único sinal: seta, rótulo e legenda acompanham. O trilho de 4 px e o valor também mudam de cor.
- Contraste: texto primário `#173d36`; secundário `#4c665e`; rail ≥ 3:1; chip ≥ 4,5:1. O nível 3 ficou no ponto mais claro em que o chip ainda lê bem.
- A semana atual usa `outline: 2px solid #9aa8a2; outline-offset: 2px` e o badge “Atual” vira neutro (`BadgeVariant.CONTRAST`). O preenchimento fica reservado para o ritmo.
- O estado 0 é neutro, sem chip nem trilho; para uma categoria com total zero, todos os cards ficam neutros.

Alternativas consideradas: usar preenchimento forte (saturado) deixaria os cards com cara de “sucesso” e pioraria o contraste do texto; usar uma escala sequencial só de verde perderia a leitura de apertado/folgado. A escala divergente muted foi escolhida para manter o clima do app e a distinção dos três estados. Para a semana atual, o gradiente verde atual foi descartado porque competia com o verde de “folgada”; o anel neutro preserva o destaque sem ambiguidade.

### 4. Mapa do mês

Uma `Div`/`HorizontalLayout` compacta logo abaixo do período, no cabeçalho da página, com um chip por semana (`S1`, `S2`, ...). Cada chip usa a mesma classe de nível agregado, mostra a data curta e tem `aria-label` com semana e ritmo. Para períodos longos (o app permite até um ano), a faixa usa `overflow-x: auto` em vez de quebrar em várias linhas. Os chips não são interativos nesta mudança; servem de leitura rápida. A faixa é atualizada in-place junto com o resumo.

Alternativa considerada: colorir apenas os cards do “Resumo das semanas” e não ter faixa. Foi descartada porque os cards são grandes e, em larguras médias, quebram em 3+1; a faixa entrega a leitura do mês antes de qualquer rolagem.

### 5. Stepper e layout dos cards

Substituir o parágrafo “Peso N%” + dois botões separados por um stepper:

```
[−]  Peso 120%  [+]
```

- `−` desabilitado quando o peso é 0 ou quando é o último peso positivo.
- Tooltip/aria-label: “Diminuir 10 pontos percentuais” / “Aumentar 10 pontos percentuais”.
- O valor usa numerais tabulares; o card fica mais baixo e o controle fica junto do valor que ele altera.
- A linha da data vira um `Div`/`HorizontalLayout` com a data e o chip de ritmo; o título fica com “Semana N” e o badge “Atual”.

Alternativa considerada: manter o texto “Peso N%” separado e os dois botões embaixo. Foi descartada porque o valor e o controle ficavam distantes, o card ficava mais alto e não havia indicação do passo de 10%.

### 6. Mensagem de salvamento

Manter os botões “Salvar divisão” e “Salvar categoria”, que controlam validação e confirmação. Trocar a nota para:

> “Os pesos são salvos automaticamente. A divisão do salário e os dados da categoria são salvos ao usar os botões de confirmação.”

A atualização in-place já evita que um `+`/`−` apague textos digitados. Auto-save no blur foi considerado, mas mudaria o fluxo de validação e o escopo; fica para uma mudança própria.

### 7. Aviso ao trocar o modo das semanas

No listener do `weekMode`, antes de chamar `changeWeekBoundaryMode`, verificar se alguma semana tem peso diferente de 100%. Se tiver, abrir um diálogo explicando que os pesos serão redistribuídos para 100%. Confirmar aplica e faz `renderState()`; cancelar restaura o valor do rádio com a flag `loading` e não chama o controller. Se todos os pesos forem 100%, aplica direto.

### 8. Layout e responsividade

- O heading de poupança hoje é um `VerticalLayout` com a classe `.section-heading`, cujo `align-items: center` centraliza os filhos. Usar um `Div` ou uma classe modificadora `planning-section-heading` com `align-items: flex-start`; não alterar o `.section-heading` global se outras telas dependerem dele.
- `.week-grid`: acrescentar breakpoints para 2 colunas até 1024 px e 1 coluna até 640 px. Isso evita o 3+1 card órfão em ~880 px e mantém 4 colunas no desktop.
- O card continua com `min-width: 0`; o stepper e o chip não devem estourar a largura.

Alternativa considerada: manter o `auto-fit` de 205 px e aceitar o 3+1. Foi descartada porque o card órfão quebra a leitura do mês e some com a comparação lado a lado das quatro semanas.

## Risks / Trade-offs

- **Referências obsoletas após render estrutural** → `renderState()` limpa e remonta os mapas de refs; o caminho de ajuste nunca usa refs depois de um render estrutural.
- **Falha no ajuste deixa a tela inconsistente** → em `state() == null`, mostrar o erro e reabrir/renderizar. É a única exceção que pode reposicionar a tela.
- **Muitas semanas (até ~52)** → o mapa do mês usa rolagem horizontal; o grid já é auto-fit. A tela continua longa, mas o topo dá a leitura rápida.
- **Daltonismo vermelho/verde** → seta, rótulo textual, legenda e `aria-label`; a cor é reforço, não o único canal.
- **Contraste nos fundos tingidos** → tokens auditados; texto secundário escurecido; valor do nível 3 neutro; chip e trilho com contraste mínimo.
- **“Peso 100%” nem sempre amarelo** → mostrar “Peso médio da categoria” e “média R$ X/dia” no cabeçalho, além da legenda “comparado à média desta categoria”.
- **Badge “Atual” verde competindo com o ritmo** → badge neutro e anel externo; o preenchimento continua sendo só do ritmo.
- **Auto-save percebido como incompleto** → a nota passa a dizer exatamente o que é automático e o que exige botão; a inconsistência atual deixa de existir.
- **Sem suíte de testes** → adicionar testes unitários puros para o helper de ritmo (JUnit 5 em escopo de teste) e verificar os cenários de UI no navegador; testes browserless podem ser adicionados depois.

## Migration Plan

Não há migração de dados nem mudança de schema. A alteração é só de apresentação e interação; o H2 e as distribuições existentes continuam válidos. Rollback = redeploy da versão anterior do JAR.
