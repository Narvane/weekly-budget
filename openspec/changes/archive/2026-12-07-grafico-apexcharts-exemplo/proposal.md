# Proposal

## Why

O projeto ainda não possui uma biblioteca de gráficos, então não há como validar visualizações de orçamento versus gasto antes de incorporá-las às telas reais. Adicionar o addon ApexCharts para Vaadin Flow e uma rota de exemplo permite comprovar a instalação, o build do frontend e a renderização de um gráfico de linhas sem alterar os dados ou as regras do orçamento.

## What Changes

- Adicionar a dependência `com.github.appreciated:apexcharts:25.0.1` (addon ApexCharts.js para Vaadin 25), publicada no repositório Vaadin Directory, ao `pom.xml`.
- Criar uma rota de teste `charts/sample`, acessível diretamente pela URL, com um gráfico de linhas de exemplo comparando orçamento previsto e gasto ao longo de algumas semanas.
- Usar somente dados fictícios embutidos na tela; não consultar, alterar ou persistir orçamentos, categorias ou despesas reais.
- Exibir a rota no layout principal da aplicação, com título, aviso de dados de exemplo e link de retorno para a visão geral, sem incluí-la na navegação principal.
- Garantir que o build Maven continue gerando o frontend com as dependências npm do addon e que a rota funcione tanto em desenvolvimento quanto no JAR empacotado.

## Capabilities

### New Capabilities

- `chart-visualization`: disponibilidade do addon de gráficos no projeto e renderização de um gráfico de linhas de exemplo numa rota de teste, com dados fictícios de orçamento versus gasto.

### Modified Capabilities

- Nenhuma. O comportamento das capacidades existentes de orçamento não muda.

## Impact

- `pom.xml`: nova dependência e repositório Maven do addon.
- `src/main/java/br/com/narvane/adapters/input/view/`: nova view Vaadin para a rota de exemplo.
- `package.json`, `vite.generated.ts` e recursos gerados do frontend podem ser atualizados automaticamente pelo build do Vaadin ao incluir os pacotes npm `apexcharts`, `onecolor` e `@webcomponents/shadycss`.
- Sem mudanças em domínio, casos de uso, banco H2, migrações ou APIs existentes.
- O primeiro build frontend passa a exigir acesso à rede para baixar as dependências npm do addon.
