# Tasks

## 1. Base da aplicação e persistência

- [x] 1.1 Substituir a estrutura de entrada estática por um projeto Spring Boot + Vaadin Flow com Maven e Java 21, mantendo os arquivos V1 em backup separado; verificar que a aplicação inicia localmente e abre a rota principal Vaadin.
- [x] 1.2 Configurar H2 em arquivo, JPA, Flyway e localização externa do arquivo de dados; verificar que a aplicação reinicia preservando uma gravação de demonstração e aplica migrações numa base nova.
- [x] 1.3 Criar a estrutura `br.com.narvane` para domínio, aplicação, adapters e configuração, incluindo registro explícito de dependências; verificar a árvore de pacotes e que controllers/casos de uso não dependem das views nem de JPA.

## 2. Domínio e casos de uso

- [x] 2.1 Implementar entidades, objetos de valor e persistência de orçamento, categorias snapshot, semanas, pesos e despesas; verificar que vários orçamentos do mesmo mês e sobrepostos são armazenados separadamente.
- [x] 2.2 Implementar casos de uso e portas de entrada/saída para criar, listar, abrir e salvar orçamentos usando presenters sem retorno direto de dados; verificar o fluxo de dados pelas interfaces de input/output.
- [x] 2.3 Implementar cálculo de semanas do período semiaberto e as duas regras de borda, com opção e limites persistidos; verificar períodos curtos, bordas agrupadas/separadas e cobertura sem lacunas ou duplicação.
- [x] 2.4 Implementar distribuição por dias e ajuste de pesos por categoria em passos de 10 pontos percentuais, com `BigDecimal` e residual determinístico; verificar que os totais permanecem iguais em todos os ajustes permitidos.
- [x] 2.5 Implementar transições `CREATED` → `PLANNING` → `TRACKING`, consolidação imutável e validações de período/valores/despesas; verificar que edição do plano é recusada após consolidar.

## 3. Interface Vaadin para criação e planejamento

- [x] 3.1 Implementar componente reutilizável de valor em BRL pt-BR e validação de formulários para campos monetários; verificar entrada, edição, apresentação a duas casas decimais e mensagem para valor inválido sem conversão de vazio em zero.
- [x] 3.2 Implementar lista de orçamentos e modal da etapa 1 com nome, datas e salário de referência; verificar salvamento como rascunho, período exclusivo e navegação para retomar o orçamento.
- [x] 3.3 Implementar página da etapa 2 com categorias padrão copiadas para o orçamento, classificação conta corrente/poupança, seleção da regra semanal e controles `+`/`−`; verificar que editar um orçamento não altera padrões nem outros orçamentos.
- [x] 3.4 Implementar resumo de salário, planejado e saldo/excedente, salvamento do planejamento e ação de consolidação; verificar que o resumo não bloqueia excedentes e que a consolidação leva à etapa 3 com plano congelado.

## 4. Interface de acompanhamento e despesas

- [x] 4.1 Implementar página da etapa 3 com valores planejados, realizados e disponíveis por semana/categoria e sugestão diária; verificar os cálculos usando apenas os dias restantes do período daquela semana.
- [x] 4.2 Implementar registro, consulta, edição e remoção de despesas de categorias da poupança, vinculadas ao orçamento aberto; verificar validação de data/valor e atualização dos saldos somente no orçamento selecionado.
- [x] 4.3 Exibir gastos livres como saldo de conta corrente sem lançamentos individuais; verificar que a tela não oferece ação de despesa para essa categoria.

## 5. Integração e entrega local

- [x] 5.1 Integrar navegação, presenters por UI/operação, estados vazios e mensagens de erro nas três etapas; verificar retomada após reinício da aplicação e isolamento entre orçamentos sobrepostos.
- [x] 5.2 Documentar pré-requisitos, comando para iniciar, localização/backup do H2, início vazio da V2 e procedimento de rollback à V1; verificar que cada comando documentado corresponde à configuração do projeto.
