# Tasks

## 1. Base do ritmo

- [x] 1.1 Adicionar `spring-boot-starter-test` em escopo de teste e criar o helper puro de ritmo com os níveis 0–5, as faixas 80/90/110/120 e os cálculos por categoria e agregado; verificar compilação com `mvn -q -DskipTests package`
- [x] 1.2 Criar testes unitários para os limites (79,9 / 80 / 90 / 110 / 120 / 120,1), total zero, semanas iguais, o caso 100/60/140/60 e o agregado de várias categorias; verificar com `mvn test`
- [x] 1.3 Documentar no Javadoc do helper a fórmula, a referência (média da categoria ou do período) e o motivo de o peso 100% não ser sempre equilibrado; verificar que o Javadoc aparece no código e os testes continuam passando

## 2. Atualização in-place

- [x] 2.1 Refatorar a montagem dos cards para guardar referências de valor, peso, botões, resumo e mapa; limpar e remontar os mapas no `renderState()`; verificar que a tela abre e os cards atuais continuam renderizando
- [x] 2.2 Implementar um caminho leve de `adjust()` que chama o controller, lê o novo estado e atualiza apenas a categoria clicada, o resumo semanal e o mapa do mês, sem chamar `renderState()`; verificar no navegador que a rolagem, o foco, dois cliques rápidos e um texto digitado em outro campo são preservados
- [x] 2.3 Tratar o caso de `state() == null` no ajuste com mensagem de erro, reabertura do orçamento e render de recuperação; verificar por revisão do fluxo e, se possível, simulando uma falha no controller
- [x] 2.4 Adicionar uma região `aria-live="polite"` e anunciar semana, categoria, novo peso e novo valor após cada ajuste; verificar no DOM e com leitor de tela

## 3. Cores, resumo e mapa

- [x] 3.1 Aplicar os níveis nas semanas de cada categoria e mostrar no cabeçalho o peso médio e a média diária da categoria; verificar com o orçamento "Real teste" e com uma categoria de total zero
- [x] 3.2 Aplicar os níveis no resumo usando a soma de todas as categorias por semana, com legenda "total planejado da semana" e valor neutro no nível 3; verificar que as semanas 1–4 do "Real teste" ficam verde, vermelho, amarelo e amarelo
- [x] 3.3 Criar a faixa compacta "Mapa do mês" no topo, com um chip por semana, cores do agregado, rolagem horizontal em períodos longos e rótulo acessível; verificar em um orçamento de 1 mês e em um de 1 ano
- [x] 3.4 Criar os tokens e estilos de ritmo em `narvane.css` (fundos, bordas, trilhos, chips, legenda, `.sr-only`, anel da semana atual, breakpoints 2/1 colunas e heading de poupança); verificar visualmente nos cards e no resumo
- [x] 3.5 Auditar contraste dos tokens (trilho ≥ 3:1, chip ≥ 4,5:1) e a leitura sem cor (seta, rótulo e `aria-label`); registrar o resultado e ajustar se algum par falhar

## 4. Controles e usabilidade

- [x] 4.1 Substituir o peso em texto + dois botões pelo stepper `[−] Peso N% [+]`, com `−` desabilitado em 0 e no último peso positivo, tooltips de ±10% e rótulos acessíveis; verificar com mouse e teclado
- [x] 4.2 Corrigir o alinhamento do heading de poupança e a grade das semanas com 2 colunas até 1024 px e 1 coluna até 640 px; verificar em larguras de desktop, tablet e celular
- [x] 4.3 Trocar o destaque da semana atual por anel externo + badge neutro "Atual", sem preenchimento verde; verificar na semana atual e em uma semana fora do período
- [x] 4.4 Atualizar a nota de salvamento para dizer que os pesos são automáticos e que divisão/categoria usam os botões; verificar que o texto corresponde ao comportamento real
- [x] 4.5 Adicionar o diálogo de confirmação ao trocar o modo das semanas quando houver peso diferente de 100%, com cancelamento que restaura o rádio sem chamar o controller; verificar com todos os pesos em 100% e com uma semana em 120%
- [x] 4.6 Exibir a referência da categoria ("Peso médio" e "média R$/dia") e a legenda que explica a comparação; verificar que o caso de peso 100% acima da média fica compreensível na tela

## 5. Integração

- [x] 5.1 Rodar `mvn test` e `mvn -DskipTests package`; verificar que os testes e o build passam
- [x] 5.2 Executar a checklist manual dos cenários da spec no navegador (rolagem, foco, cliques rápidos, texto preservado, cores por categoria, agregado, mapa, stepper, aviso de modo e nota de salvamento); registrar o resultado
- [x] 5.3 Abrir um orçamento existente do H2 e confirmar que os dados continuam carregando e que nenhuma migração de schema foi criada; verificar que o comportamento de consolidação e acompanhamento não mudou

## Workflow follow-up

- Arquivar a mudança depois que os requisitos de revisão do projeto forem atendidos.
- Verificar o resultado arquivado.
