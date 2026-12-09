# Design

## Context

Consulte `proposal.md` para motivação e `specs/` para os requisitos de produto. A implementação atual é uma aplicação estática em `index.html`, `app.js`, `budget-core.js` e `styles.css`, com dados no `localStorage`; não há backend Java, banco de dados ou specs principais. O repositório `.reference/fullstack2` foi clonado e examinado. Ele organiza adapters de entrada/saída, casos de uso, portas e configuração explícita, com presenters como gateways de saída. Sua interface é Vue e sua persistência é REST/JPA/Postgres, partes que não serão copiadas.

## Goals / Non-Goals

**Goals:**

- Definir limites claros entre domínio, casos de uso, adaptadores Vaadin e persistência.
- Preservar o plano consolidado e os valores monetários sem erros de ponto flutuante ou escopo entre orçamentos.
- Tornar datas e semanas determinísticas para períodos salariais semiabertos e ajustes de pesos reproduzíveis.

**Non-Goals:**

- Autenticação, múltiplos usuários, hospedagem pública, integração bancária, API REST para a interface ou importação de dados V1.
- Automatizar transações entre as contas corrente e poupança.

## Decisions

### Aplicação local Java com Vaadin Flow

Usar uma aplicação Spring Boot única com Vaadin Flow, executada localmente, para que as telas, eventos e validações sejam implementados em Java. Não haverá servidor Vue nem API REST separada. Adotar Maven para o build e Java 21 LTS como baseline, com versões compatíveis e suportadas de Spring Boot e Vaadin escolhidas ao iniciar a implementação. Essa combinação mantém o deploy como um único processo local e evita infraestrutura de frontend separada. A alternativa de reaproveitar Vue + REST da referência foi descartada porque o usuário pediu Vaadin em Java.

### Clean Architecture e fluxo por presenters

Organizar o código em `br.com.narvane` com áreas `domain`, `application`, `adapters` e `config`. `domain` contém entidades, objetos de valor e regras puras. `application` contém casos de uso e portas; casos de uso recebem input gateways/controllers e chamam output gateways. `adapters/input` contém controllers que recebem comandos da UI Vaadin; `adapters/output/presenters` implementa presenters que recebem respostas dos casos de uso e atualizam modelos de apresentação destinados às views; `adapters/output/persistence` implementa repositórios/gateways. `config` registra dependências com beans explícitos e qualifiers quando houver mais de uma implementação.

Controllers e casos de uso não devolvem dados de negócio por `return`: comandos entram por interfaces de input, e resultados/erros saem por interfaces de output implementadas pelos presenters. As views Vaadin leem o estado de apresentação atualizado pelo presenter. O estado do presenter é por operação/tela Vaadin, nunca singleton mutável compartilhado; repositórios e serviços sem estado podem ser singleton. Isso adapta a separação de gateways e presenters observada na referência sem importar seu REST/Vue. A dependência aponta para dentro; domínio e aplicação não dependem de Vaadin, JPA ou Spring.

### Persistência H2 local e estados do ciclo

Usar H2 em modo arquivo com JPA e migrações Flyway, sem serviço externo. Modelar `Budget` com identificador próprio, nome, `startDate`, `endDateExclusive`, salário de referência e etapa (`CREATED`, `PLANNING`, `TRACKING`). A primeira gravação cria `CREATED`; abrir/editar a página de distribuição transiciona para `PLANNING`; consolidar muda para `TRACKING`. Salvar categorias, totais e semanas dentro do orçamento como snapshots, separados dos padrões editáveis. `Expense` referencia explicitamente orçamento e categoria. Usar restrições e validações de domínio para `startDate < endDateExclusive`, valores não negativos e despesas dentro do período. Não criar unicidade por mês nem bloquear sobreposição.

O banco novo inicia sem dados. Não há leitura do `localStorage` legado. O diretório e o backup do arquivo H2 devem ficar fora do classpath e ser documentados para execução local; migrações versionadas preservam compatibilidade futura do schema.

### Semanas e redistribuição calculadas no domínio

Representar todas as datas como `LocalDate` e intervalos como `[início, fim)`. As semanas de calendário seguem segunda a domingo. Se a opção padrão de bordas agrupadas estiver selecionada, unir a primeira semana parcial à semana completa seguinte e unir a última parcial à semana anterior. Se o período não comportar semana completa, tratá-lo como uma única semana. Na alternativa de bordas curtas, manter cada trecho parcial como sua própria semana. Persistir a opção e os limites calculados para que mudanças futuras de código/calendário não alterem planos já salvos.

Cada categoria do orçamento tem total, classificação de conta e peso independente por semana. Inicializar pesos em 100. Um toque em `+`/`−` altera o peso da semana em 10 pontos percentuais (limite inferior zero; não permitir zerar todos os pesos). Calcular a parcela com `diasDaSemana × pesoDaSemana / soma(dias × peso)` multiplicado pelo total da categoria. Usar `BigDecimal` e arredondamento monetário a centavos; atribuir qualquer centavo residual de forma determinística à semana de maior resto fracionário, com desempate pela ordem cronológica. A soma sempre corresponde ao total definido.

### Entrada de moeda

Criar um componente reutilizável de valor monetário para Vaadin com rótulo, indicação BRL e formato de entrada pt-BR, convertendo para `BigDecimal` de duas casas antes de enviar ao controller. Não usar `double`/`float`. Usar validação de formulário vinculada ao campo e mensagens locais claras. O componente encapsula parsing, foco/edição e formatação para corrigir os problemas atuais de campos numéricos básicos; valores vazios não viram zero implicitamente.

### Plano imutável e despesas isoladas

Consolidar numa transação que persiste o snapshot final de categorias, semanas, pesos e valores antes de mover para `TRACKING`. Os casos de uso de edição de plano só aceitam `CREATED`/`PLANNING`; o estado `TRACKING` rejeita alterações ao plano. No acompanhamento, despesas alteram apenas os totais realizados; associação explícita ao orçamento aberto evita que sobreposições cruzem os lançamentos. A sugestão diária é saldo restante da semana dividido pelos dias restantes daquela semana que pertencem ao orçamento; fora do intervalo não há dia elegível.

## Risks / Trade-offs

- [Sem login, qualquer pessoa com acesso ao processo/arquivo local pode ver os dados] → limitar a execução ao uso local e documentar backup e diretório dos dados.
- [Períodos sobrepostos podem levar a duplicar manualmente a mesma despesa] → exibir nome e período em destaque no registro e manter cada lançamento explicitamente no orçamento aberto.
- [Vaadin server-side mantém estado de UI no servidor] → escopar estado de view/presenter à UI/operação e persistir dados relevantes no H2, sem depender da sessão para salvar.
- [Arredondamento pode produzir centavos diferentes entre semanas] → usar `BigDecimal` e regra determinística de distribuição do residual descrita acima.
- [Divisão de semana é diferente da semana ISO usual por agrupar bordas] → mostrar datas completas em cada semana e persistir limites e regra escolhida no orçamento.

## Migration Plan

1. Substituir o ponto de entrada estático pelo projeto Spring Boot/Vaadin e configurar H2 em arquivo e migrações.
2. Implementar domínio e casos de uso antes das telas, adicionando dados novos somente ao H2.
3. Criar telas Vaadin e fluxo de presenter/controller para as três etapas.
4. Iniciar V2 vazia, sem importar `localStorage`. Manter cópia de segurança do código/dados V1 antes da troca; usuários que precisem dos valores antigos continuam podendo consultar a V1 no navegador, mas a V2 não os consome.
5. Para rollback, executar a versão V1 com seus arquivos estáticos e armazenamento do navegador; manter o arquivo H2 separado. Não há migração reversa de despesas/plano para V1.

## Open Questions

Nenhuma decisão funcional ou arquitetural necessária permanece em aberto para iniciar a implementação.
