# Weekly Budget V2

Aplicação individual local de orçamento financeiro, feita em Java 21, Spring Boot, Vaadin Flow e H2. Não há login, integração bancária ou API REST separada.

## Executar

Pré-requisitos: JDK 21 e Maven.

No PowerShell, na pasta do projeto:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn -DskipTests package
java -jar target\weekly-budget-2.0.0-SNAPSHOT-exec.jar
```

Abra <http://127.0.0.1:8080>. Para encerrar, pressione `Ctrl+C` no terminal que está executando a aplicação.

## Gráfico de exemplo

A rota <http://127.0.0.1:8080/charts/sample> exibe um gráfico de linhas do addon ApexCharts.js com dados fictícios de orçamento previsto versus gasto. A página não lê nem altera os orçamentos salvos e não aparece na navegação principal; abra a URL diretamente.

O primeiro build do frontend precisa de acesso à rede para baixar as dependências npm `apexcharts`, `onecolor` e `@webcomponents/shadycss`. Depois de baixadas, elas ficam em `node_modules`.

## Dados e backup

O banco H2 fica por padrão em `data/weekly-budget.mv.db`, fora do classpath. O Flyway aplica as migrações ao iniciar. O diretório pode ser alterado pela variável `WEEKLY_BUDGET_DATA_DIR`; ela indica a pasta que conterá o arquivo `weekly-budget.mv.db`:

```powershell
$env:WEEKLY_BUDGET_DATA_DIR = 'C:/Users/User/Documents/weekly-budget-data'
java -jar target\weekly-budget-2.0.0-SNAPSHOT-exec.jar
```

Para fazer backup, encerre a aplicação primeiro e copie `weekly-budget.mv.db` do diretório configurado. Copie também `weekly-budget.trace.db`, se existir. Guarde as cópias fora da pasta ativa do banco.

A primeira execução da V2 começa sem orçamentos. Os modelos de categoria vêm pré-configurados, mas nenhum dado de orçamento ou despesa do `localStorage` da V1 é importado.

## Voltar à V1

Encerre a V2. A cópia completa da versão anterior está em `legacy-v1/`. Para reabrir a V1 na localização original, restaure esses arquivos à raiz do projeto e abra `index.html` no navegador. A V1 continua usando o armazenamento local do navegador; a V2 usa o arquivo H2 separado e não altera esses dados. Não existe sincronização entre as versões.

Para voltar à V2 depois, restaure este `README.md` e execute novamente o JAR V2 conforme as instruções acima. O arquivo H2 continua separado da V1.
