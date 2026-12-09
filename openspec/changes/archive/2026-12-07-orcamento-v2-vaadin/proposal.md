# Proposal

## Why

A V1 atual é uma página estática que mistura criação e distribuição no mesmo modal, identifica orçamentos pelo mês e guarda dados apenas no `localStorage`. A V2 precisa representar ciclos salariais nomeados, separar claramente criação, consolidação e acompanhamento, melhorar a entrada monetária e fornecer uma base Java/Vaadin extensível.

## What Changes

- **BREAKING** Substituir a aplicação estática HTML/CSS/JavaScript por uma aplicação local Spring Boot + Vaadin Flow, escrita em Java, com componentes Vaadin e persistência H2 em arquivo. A V2 será de uso individual, sem login e sem API REST separada.
- **BREAKING** Começar com uma base vazia: não importar nem migrar os orçamentos guardados pelo navegador na V1.
- Criar orçamentos com nome, data inicial, data final exclusiva e salário total de referência. Permitir qualquer quantidade de orçamentos no mesmo mês, inclusive períodos sobrepostos; a lista deve permitir abrir cada orçamento pelo nome e suas datas.
- Organizar o fluxo em três etapas: salvar o orçamento inicial num modal; planejar e consolidar a distribuição numa página própria; acompanhar o período e registrar despesas planejadas numa página de acompanhamento.
- Na etapa de planejamento, iniciar cada categoria com o valor padrão distribuído pelas semanas proporcionalmente à quantidade de dias. Manter a regra de semanas contadas da data inicial, agrupando as bordas por padrão, com opção de deixá-las curtas separadas. Botões `+` e `−` ajustam em 10% o peso relativo da semana para aquela categoria e redistribuem o total da categoria entre as demais semanas. Consolidar congela a distribuição para o restante do período.
- Distinguir a categoria de gastos livres, associada à conta corrente, das demais categorias, associadas à poupança. O acompanhamento permite registrar despesas das categorias planejadas da poupança; gastos livres continuam sem lançamentos individuais.
- Refazer a experiência de valores com entrada monetária localizada em pt-BR, moeda BRL, duas casas decimais, rótulos e validação claros, sem placeholders que pareçam valores reais.
- **BREAKING** Reorganizar o backend em Clean Architecture sob `br.com.narvane`, com controllers/gateways de entrada, presenters/gateways de saída, casos de uso sem retorno direto de dados, adaptadores de persistência e configuração explícita de injeção de dependências. As telas Vaadin serão escritas em Java e usarão os componentes Vaadin apropriados.

## Capabilities

### New Capabilities
- `budget-lifecycle`: criação e listagem de orçamentos nomeados, períodos independentes e navegação entre as três etapas.
- `weekly-budget-planning`: configuração de categorias, distribuição proporcional por semana, ajuste de pesos por `+`/`−` e consolidação imutável.
- `budget-monitoring`: acompanhamento semanal/diário e registro seletivo de despesas das categorias associadas à poupança.

### Modified Capabilities
- Nenhuma. O projeto ainda não possui specs principais em `openspec/specs/`; a V2 será especificada como capacidades novas.

## Impact

A implementação atual nos arquivos `index.html`, `app.js`, `budget-core.js`, `styles.css` e `smoke-test.cjs` será substituída pela nova aplicação Java/Vaadin. O desenho seguirá o padrão de adapters, application, ports e config observado em `.reference/fullstack2`, mas usará o domínio `br.com.narvane`, não o domínio de exemplo da referência. A interface será server-side Vaadin, sem frontend Vue ou API REST independente. H2 em arquivo persistirá dados entre execuções locais; a V2 inicia vazia e não lê os dados V1 do navegador.
