# Design

## Context

Ver `proposal.md` para motivação. A aplicação usa Java 21, Spring Boot 4.1.0 e Vaadin Flow 25.3.7, com Maven e build de frontend pelo `vaadin-maven-plugin`. As views ficam em `br.com.narvane.adapters.input.view` e usam `@Route(..., layout = MainLayout.class)` com os estilos de `src/main/frontend/styles/narvane.css`. Ainda não existe biblioteca de gráficos nem dependências npm relacionadas.

O addon escolhido, ApexCharts.js para Vaadin Flow, tem versão 25.0.1 construída sobre Vaadin 25.0.7, Java 21 e Jackson 3, publicada em `https://maven.vaadin.com/vaadin-addons`. A aplicação usa uma minor mais nova do Vaadin 25, então a compatibilidade precisa ser confirmada no build e no navegador.

## Goals / Non-Goals

**Goals:**

- Instalar o addon ApexCharts de forma reproduzível no Maven.
- Entregar uma rota isolada de exemplo que valide a renderização de um gráfico de linhas no frontend de desenvolvimento e no JAR final.
- Manter a página coerente com o layout e os estilos já existentes, sem depender de dados reais.

**Non-Goals:**

- Integrar gráficos às telas reais de orçamento, planejamento ou acompanhamento.
- Criar endpoints, casos de uso, presenters ou persistência para dados de gráfico.
- Alterar a navegação principal, o domínio, o schema H2 ou as migrações.
- Definir uma abstração interna de gráficos para uso futuro; a página de exemplo pode usar o addon diretamente.

## Decisions

### Usar o addon ApexCharts 25.0.1 do Vaadin Directory

Adicionar ao `pom.xml` a dependência `com.github.appreciated:apexcharts:25.0.1` e o repositório `https://maven.vaadin.com/vaadin-addons`. A versão acompanha a linha do Vaadin 25 e é a mais recente publicada para esse major. A alternativa de usar Vaadin Charts foi descartada porque o pedido é explicitamente pelo ApexCharts e porque a integração deve ser validada com esse addon. Integrar ApexCharts manualmente via JavaScript foi descartado por exigir mais código de ponte e manutenção do que o addon pronto.

O `pom.xml` já importa o BOM do Vaadin, mas o addon não faz parte desse BOM; por isso a versão precisa ser declarada na dependência.

### Página de exemplo como view Vaadin isolada

Criar uma view em `br.com.narvane.adapters.input.view` com `@Route("charts/sample", layout = MainLayout.class)` e `@PageTitle("Gráfico de exemplo | Narvane")`. A view monta um `ApexCharts` com:

- tipo `LINE`, série de orçamento previsto e série de gasto;
- categorias de semanas de exemplo (`Semana 1` a `Semana 6`);
- dados fictícios constantes na própria classe;
- legenda, tooltip padrão e altura fixa de aproximadamente 380 px, com largura de 100%;
- paleta alinhada ao verde/terracota dos estilos atuais.

Usar o `ApexChartsBuilder` do addon para montar a configuração, seguindo os exemplos oficiais, e `setHeight`/`setWidth` para dimensionar o componente dentro de um `surface-card`. A página terá cabeçalho com `eyebrow`, título e parágrafo explicativo, um aviso de que os valores são fictícios e um botão terciário de retorno para `""` (visão geral).

A rota não será adicionada ao `SideNav` do `MainLayout`, pois é uma página de validação técnica, não uma funcionalidade de acompanhamento. O acesso se dá pela URL documentada.

### Formatação monetária sem formatter JavaScript customizado

Os valores serão exibidos como números no eixo Y, com o rótulo do eixo indicando reais (`Valor (R$)`), e o texto da página explicará que os dados são ilustrativos. Não será usado formatter JavaScript customizado nesta validação porque a serialização de funções entre Java e ApexCharts aumenta o risco de erro sem contribuir para validar a instalação do addon. Uma formatação de moeda mais sofisticada pode ser decidida quando o gráfico for incorporado a uma tela real.

### Verificação em desenvolvimento e no pacote final

A validação inclui compilar e empacotar com Maven, abrir a aplicação e conferir a rota no navegador: título, aviso, duas séries, legenda, tooltip e ausência de erros no console. Depois, repetir a abertura a partir do JAR empacotado, para confirmar que os pacotes npm do addon foram incluídos no bundle de produção.

## Risks / Trade-offs

- [Addon 25.0.1 construído com Vaadin 25.0.7 pode apresentar incompatibilidade com o Vaadin 25.3.7 do projeto] → compilar e validar no navegador; se houver erro de API ou de frontend, ajustar a versão do addon ou isolar um workaround antes de concluir a tarefa.
- [Build de frontend depende de acesso à rede para baixar `apexcharts`, `onecolor` e `@webcomponents/shadycss`] → executar `mvn -DskipTests package` com rede disponível e confirmar que o JAR final serve o gráfico; documentar a necessidade no README apenas se ela não for óbvia pelo build.
- [A rota de exemplo pode ser confundida com uma tela de produto] → título, aviso de dados fictícios e ausência de item na navegação principal deixam o caráter de teste explícito.
- [Gráfico sem formatação monetária completa pode parecer inconsistente com o restante do app] → rótulo de eixo e texto esclarecem a unidade; a formatação definitiva fica para a integração real.
- [Página de exemplo vira código morto se nunca evoluir] → é uma rota de validação pequena, sem dependências de domínio, fácil de remover ou substituir quando o addon for adotado nas telas reais.

## Migration Plan

1. Adicionar repositório e dependência no `pom.xml`.
2. Criar a view de exemplo e compilar; o build do Vaadin atualiza as dependências do frontend.
3. Abrir a rota em desenvolvimento e conferir o gráfico.
4. Empacotar o JAR e repetir a verificação.
5. Rollback: remover a view, a dependência e o repositório do `pom.xml`; nenhum dado persistido precisa ser revertido.

## Open Questions

Nenhuma decisão necessária permanece em aberto para implementar a rota de exemplo.
