# chart-visualization Specification

## Purpose

Oferecer visualizações de gráficos no aplicativo e validar, por meio de uma página de exemplo, a integração necessária para comparar orçamento previsto e gasto ao longo do tempo.

## Requirements

### Requirement: Rota de gráfico de exemplo

O sistema SHALL disponibilizar a rota `/charts/sample`, acessível diretamente pela URL, para exibir um gráfico de linhas de exemplo sem exigir que exista um orçamento cadastrado. A rota SHALL funcionar tanto na execução local de desenvolvimento quanto no JAR empacotado.

#### Scenario: Acesso direto à rota

- **WHEN** o usuário abre `/charts/sample`
- **THEN** a página é carregada dentro do layout principal da aplicação

#### Scenario: Acesso sem orçamentos cadastrados

- **GIVEN** que não há nenhum orçamento cadastrado
- **WHEN** o usuário abre `/charts/sample`
- **THEN** o gráfico de exemplo é renderizado com os dados fictícios

#### Scenario: Rota disponível no JAR empacotado

- **GIVEN** que a aplicação foi empacotada com o build Maven
- **WHEN** o JAR é executado e o usuário abre `/charts/sample`
- **THEN** a página e o gráfico são servidos pelo frontend gerado no pacote

### Requirement: Conteúdo do gráfico de exemplo

A página SHALL exibir um gráfico de linhas interativo com duas séries nomeadas — orçamento previsto e gasto — distribuídas por semanas de exemplo. O gráfico SHALL apresentar legenda e tooltip com a semana e os valores correspondentes.

#### Scenario: Séries e categorias visíveis

- **WHEN** a página termina de carregar
- **THEN** o gráfico mostra a série de orçamento previsto e a série de gasto sobre as mesmas semanas

#### Scenario: Consulta de valores no gráfico

- **WHEN** o usuário posiciona o cursor sobre um ponto do gráfico
- **THEN** um tooltip identifica a semana e os valores das duas séries naquele ponto

### Requirement: Isolamento dos dados reais

A página de exemplo SHALL usar somente valores fictícios definidos na própria tela e MUST NOT ler, gravar ou alterar orçamentos, categorias ou despesas reais da aplicação.

#### Scenario: Orçamentos existentes não alteram o exemplo

- **GIVEN** que existem orçamentos reais cadastrados
- **WHEN** o usuário abre `/charts/sample`
- **THEN** o gráfico exibe exatamente os mesmos dados fictícios de quando não há orçamentos

#### Scenario: Interação não persiste dados

- **WHEN** o usuário interage com o gráfico ou recarrega a página
- **THEN** nenhum dado de orçamento é criado, alterado ou removido no banco

### Requirement: Contexto e retorno da página de exemplo

A página SHALL identificar-se como um exemplo, informar que os dados são fictícios e oferecer um controle para voltar à visão geral dos orçamentos.

#### Scenario: Aviso de dados fictícios

- **WHEN** o usuário abre `/charts/sample`
- **THEN** a página exibe um título e um aviso de que os valores apresentados são apenas para demonstração

#### Scenario: Retorno à visão geral

- **WHEN** o usuário aciona o controle de voltar
- **THEN** a aplicação navega para a rota principal de orçamentos
