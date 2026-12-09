# budget-lifecycle Specification

## Purpose

Permite criar e encontrar vários orçamentos pessoais com períodos independentes, guiando a pessoa da criação inicial ao planejamento consolidado e ao acompanhamento.

## Requirements

### Requirement: Criar orçamentos nomeados com períodos próprios
O sistema MUST permitir salvar um orçamento com nome, data inicial, data final e salário recebido como referência, mantendo-o independente dos demais orçamentos.

#### Scenario: Salvar um orçamento inicial
- **WHEN** a pessoa informa nome, data inicial, data final e salário de referência na primeira etapa
- **THEN** o orçamento é salvo como rascunho e fica disponível para continuar o planejamento

#### Scenario: Validar o período
- **WHEN** a data inicial não antecede a data final
- **THEN** o sistema informa o erro e não salva o orçamento

### Requirement: Limites de período e quantidade de orçamentos
O período de um orçamento MUST incluir a data inicial e excluir a data final. O sistema MUST permitir vários orçamentos no mesmo mês e períodos sobrepostos, sem combinar seus dados automaticamente.

#### Scenario: Orçamentos no mesmo mês
- **WHEN** a pessoa cria mais de um orçamento com datas no mesmo mês
- **THEN** cada orçamento aparece separadamente e pode ser aberto pelo próprio nome e período

#### Scenario: Períodos sobrepostos
- **GIVEN** dois orçamentos têm períodos que se sobrepõem
- **WHEN** a pessoa abre um deles
- **THEN** a tela mostra somente os dados daquele orçamento

### Requirement: Encontrar e retomar orçamentos salvos
O sistema MUST exibir uma lista de orçamentos com nome, período e etapa atual, permitindo abrir qualquer item para retomar sua etapa disponível.

#### Scenario: Retomar um rascunho
- **GIVEN** um orçamento foi salvo na primeira etapa
- **WHEN** a pessoa o abre na lista
- **THEN** o sistema leva a pessoa à etapa de planejamento ainda não consolidada

#### Scenario: Abrir um orçamento em acompanhamento
- **GIVEN** um orçamento foi consolidado
- **WHEN** a pessoa o abre na lista
- **THEN** o sistema exibe a etapa de acompanhamento sem alterar sua distribuição

### Requirement: Fluxo de três etapas
O sistema MUST separar o fluxo em criação salva, planejamento/consolidação e acompanhamento do período, mantendo a etapa atual de cada orçamento.

#### Scenario: Avançar do planejamento ao acompanhamento
- **GIVEN** um orçamento foi criado e seu planejamento está aberto
- **WHEN** a pessoa consolida a distribuição
- **THEN** o orçamento passa para acompanhamento e seu plano fica congelado

#### Scenario: Não consolidar ainda
- **GIVEN** um orçamento está em planejamento
- **WHEN** a pessoa salva e sai sem consolidar
- **THEN** o orçamento continua como rascunho de planejamento e pode ser retomado depois

### Requirement: Salário como referência do orçamento
O sistema MUST exibir o salário informado junto ao total planejado e à diferença entre eles como referência, sem impedir a consolidação somente porque o valor planejado ultrapassa o salário.

#### Scenario: Comparar salário e plano
- **WHEN** a pessoa consulta ou consolida o planejamento
- **THEN** o sistema mostra o salário de referência, o total planejado e o saldo não destinado ou excedente

### Requirement: Iniciar V2 sem importar dados da V1
A primeira execução da V2 MUST iniciar sem carregar os orçamentos guardados no `localStorage` da V1.

#### Scenario: Iniciar uma base V2 vazia
- **WHEN** a aplicação V2 é iniciada pela primeira vez
- **THEN** a lista contém somente os orçamentos criados na V2

### Requirement: Informar a divisão inicial do salário
O sistema SHALL permitir informar, na criação, o valor da conta corrente e o da reserva, derivando a poupança do salário menos a conta corrente. O sistema MUST validar que conta corrente e reserva não ultrapassam o salário e que a reserva não ultrapassa a poupança.

#### Scenario: Divisão válida
- **GIVEN** o salário é R$ 5.000,00, a conta corrente é R$ 1.500,00 e a reserva é R$ 500,00
- **WHEN** a pessoa salva o orçamento
- **THEN** o orçamento guarda conta corrente de R$ 1.500,00, reserva de R$ 500,00 e poupança de R$ 3.500,00

#### Scenario: Conta corrente maior que o salário
- **WHEN** a pessoa informa uma conta corrente maior que o salário
- **THEN** o sistema informa o erro e não salva o orçamento

#### Scenario: Reserva maior que a poupança
- **GIVEN** o salário é R$ 5.000,00 e a conta corrente é R$ 4.000,00
- **WHEN** a pessoa informa uma reserva maior que R$ 1.000,00
- **THEN** o sistema informa o erro e não salva o orçamento

#### Scenario: Divisão opcional
- **GIVEN** a pessoa deixa conta corrente e reserva vazias
- **WHEN** salva o orçamento
- **THEN** os dois valores ficam em zero e a poupança inicial é igual ao salário

### Requirement: Excluir orçamento e dados vinculados
O sistema SHALL permitir excluir um orçamento depois de uma confirmação explícita. A exclusão SHALL remover categorias, semanas, alocações, despesas e atualizações de saldo vinculados e SHALL atualizar a lista de orçamentos.

#### Scenario: Excluir com confirmação
- **GIVEN** um orçamento existente na lista
- **WHEN** a pessoa confirma a exclusão
- **THEN** o orçamento e todos os dados vinculados são removidos e a lista é atualizada

#### Scenario: Cancelar a exclusão
- **GIVEN** a pessoa abriu a confirmação de exclusão
- **WHEN** a pessoa cancela
- **THEN** o orçamento e seus dados permanecem inalterados

#### Scenario: Excluir orçamento em acompanhamento
- **GIVEN** um orçamento em acompanhamento com despesas e atualizações de saldo
- **WHEN** a pessoa confirma a exclusão
- **THEN** o orçamento, as despesas e o histórico de saldo são removidos em cascata

#### Scenario: Orçamento não encontrado
- **GIVEN** o orçamento já não existe
- **WHEN** a pessoa tenta excluí-lo
- **THEN** o sistema informa que o orçamento não foi encontrado e mantém a lista como está
