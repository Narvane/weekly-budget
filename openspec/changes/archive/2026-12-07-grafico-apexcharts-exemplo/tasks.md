# Tasks

## 1. Dependência do ApexCharts

- [x] 1.1 Adicionar o repositório `https://maven.vaadin.com/vaadin-addons` e a dependência `com.github.appreciated:apexcharts:25.0.1` no `pom.xml`; verificar que `mvn -q -DskipTests dependency:resolve` termina sem erro de resolução.
- [x] 1.2 Confirmar que a dependência não conflita com o BOM do Vaadin 25.3.7 nem com o Jackson do Spring Boot; verificar com `mvn -q -DskipTests compile` e conferir a árvore de dependências do addon.

## 2. Página de gráfico de exemplo

- [x] 2.1 Criar `ApexChartsSampleView` em `br.com.narvane.adapters.input.view` com `@Route("charts/sample", layout = MainLayout.class)` e `@PageTitle("Gráfico de exemplo | Narvane")`; verificar que a classe compila e que a rota não é adicionada ao `SideNav`.
- [x] 2.2 Montar o gráfico de linhas com as séries fictícias de orçamento previsto e gasto, categorias de semanas, legenda, tooltip, altura definida e paleta coerente com o tema; verificar no navegador que as duas séries e a legenda aparecem.
- [x] 2.3 Adicionar cabeçalho com `eyebrow`, título, aviso de dados fictícios e botão de retorno para a visão geral, reutilizando os estilos `page-shell`, `page-heading` e `surface-card`; verificar que o botão navega para `/`.
- [x] 2.4 Confirmar que a view não importa nem chama casos de uso, presenters, repositórios ou o banco; verificar que abrir a rota não cria nem altera orçamentos.

## 3. Build e validação integrada

- [x] 3.1 Executar `mvn -DskipTests package` com rede disponível e confirmar que o build do frontend baixa e inclui os pacotes npm `apexcharts`, `onecolor` e `@webcomponents/shadycss`.
- [x] 3.2 Executar a aplicação em desenvolvimento, abrir `http://127.0.0.1:8080/charts/sample` e conferir gráfico, tooltip, aviso e ausência de erros no console do navegador.
- [x] 3.3 Executar o JAR empacotado, abrir a mesma rota e confirmar que o gráfico também é servido pelo frontend de produção.
- [x] 3.4 Documentar no `README.md` a rota de exemplo, o caráter fictício dos dados e a exigência de rede no primeiro build; verificar que a URL documentada corresponde ao `@Route` implementado.
