# budget-monitoring Specification

## Purpose

Permite acompanhar o orçamento consolidado durante seu período e registrar despesas planejadas vinculadas às categorias da poupança.

## Requirements

### Requirement: Acompanhar orçamento consolidado
O sistema MUST oferecer uma visão de acompanhamento após consolidar o orçamento, exibindo valores planejados, realizados e disponíveis por categoria e semana.

#### Scenario: Consultar situação semanal
- **GIVEN** um orçamento foi consolidado
- **WHEN** a pessoa abre seu acompanhamento
- **THEN** vê por semana e categoria o valor planejado, as despesas registradas e o saldo disponível

#### Scenario: Consultar situação diária
- **GIVEN** uma semana do orçamento está sendo acompanhada
- **WHEN** a pessoa consulta a sugestão diária
- **THEN** o sistema calcula a sugestão usando o saldo disponível e os dias restantes da semana no período

### Requirement: Registrar despesas planejadas da poupança
O sistema MUST permitir registrar, consultar e corrigir despesas vinculadas a uma categoria de poupança e ao orçamento selecionado.

#### Scenario: Registrar uma despesa
- **GIVEN** a pessoa acompanha um orçamento consolidado
- **WHEN** informa categoria, data, valor e descrição opcional de uma despesa
- **THEN** a despesa fica vinculada somente àquele orçamento e atualiza seu saldo realizado

#### Scenario: Validar data da despesa
- **GIVEN** o orçamento cobre `[data inicial, data final)`
- **WHEN** a pessoa tenta registrar uma despesa fora desse intervalo
- **THEN** o sistema informa que a data deve estar no período do orçamento e não salva a despesa

#### Scenario: Corrigir ou remover uma despesa
- **GIVEN** uma despesa foi registrada no orçamento selecionado
- **WHEN** a pessoa altera ou remove essa despesa
- **THEN** o sistema atualiza o realizado e o saldo da categoria e semana correspondentes

### Requirement: Manter gastos livres sem lançamentos individuais
O sistema MUST mostrar gastos livres como valor da conta corrente do orçamento, sem oferecer registro individual de despesas nesse valor.

#### Scenario: Consultar gastos livres
- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê o valor de gastos livres planejado e disponível, sem ação para lançar despesas individuais

### Requirement: Preservar plano consolidado durante o acompanhamento
O sistema MUST manter imutáveis as categorias, a distribuição semanal e os pesos após a consolidação, permitindo alterações somente nos lançamentos de despesas.

#### Scenario: Alterar plano consolidado
- **GIVEN** um orçamento está em acompanhamento
- **WHEN** a pessoa tenta mudar categoria, valor planejado ou peso semanal
- **THEN** o sistema mantém o plano consolidado inalterado

#### Scenario: Registrar despesa em orçamentos sobrepostos
- **GIVEN** dois orçamentos sobrepostos estão cadastrados
- **WHEN** a pessoa registra uma despesa enquanto acompanha um deles
- **THEN** a despesa afeta somente o orçamento que está aberto

### Requirement: Exibir acompanhamento organizado por semana
O sistema SHALL apresentar as semanas como seções principais do acompanhamento, em ordem cronológica e todas visíveis, com as categorias como linhas dentro de cada semana. A semana que contém a data atual SHALL ser destacada.

#### Scenario: Abrir o acompanhamento
- **GIVEN** um orçamento consolidado com mais de uma semana
- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê todas as semanas abertas em ordem cronológica, cada uma com suas categorias

#### Scenario: Identificar a semana atual
- **GIVEN** a data atual pertence a uma das semanas do orçamento
- **WHEN** a tela é exibida
- **THEN** a semana correspondente é destacada como semana atual

### Requirement: Mostrar resumo semanal e sugestão por categoria
O sistema SHALL exibir no cabeçalho de cada semana o valor disponível, os dias restantes e a sugestão diária agregada. Em cada linha de categoria, SHALL exibir o planejado, o realizado e o disponível da semana, além da sugestão diária daquela categoria. Quando a semana não tiver dias restantes, a sugestão diária SHALL aparecer como indisponível.

#### Scenario: Semana em andamento
- **GIVEN** a semana atual ainda tem dias restantes
- **WHEN** a pessoa consulta a semana
- **THEN** o cabeçalho mostra a sugestão diária agregada e cada categoria mostra sua própria sugestão diária

#### Scenario: Semana encerrada
- **GIVEN** uma semana cujo último dia já passou
- **WHEN** a pessoa consulta a semana
- **THEN** as sugestões diárias aparecem como indisponíveis e os demais valores continuam visíveis

#### Scenario: Linha de conta corrente
- **GIVEN** uma semana que contém uma categoria de conta corrente
- **WHEN** a pessoa consulta a linha dessa categoria
- **THEN** o realizado aparece como indisponível, sem ação de lançamento de despesa na linha

### Requirement: Registrar e corrigir despesas em modal próprio
O sistema SHALL oferecer um modal próprio para registrar e corrigir despesas, separado das listagens. A data informada SHALL determinar a semana usada nos cálculos, sem exigir vínculo explícito com a semana.

#### Scenario: Registrar despesa pela data
- **GIVEN** o modal de cadastro de despesa está aberto
- **WHEN** a pessoa informa categoria, data, valor e descrição opcional
- **THEN** a despesa passa a compor o realizado e o disponível da semana em que a data cai

#### Scenario: Editar despesa afeta a semana da data
- **GIVEN** uma despesa registrada em uma semana
- **WHEN** a pessoa altera a data ou o valor em uma listagem
- **THEN** os valores da semana de origem e da semana da nova data são recalculados

#### Scenario: Cancelar o cadastro
- **GIVEN** o modal de cadastro está aberto com dados preenchidos
- **WHEN** a pessoa cancela
- **THEN** nenhuma despesa é criada ou alterada

### Requirement: Registrar despesa direto na linha da categoria
O acompanhamento SHALL oferecer, em cada linha de categoria de poupança, uma ação discreta de adicionar despesa que abre o modal de despesa com aquela categoria já selecionada.

#### Scenario: Adicionar despesa pela linha
- **GIVEN** uma semana com uma categoria de poupança
- **WHEN** a pessoa aciona a ação de adicionar despesa na linha dessa categoria
- **THEN** o modal de despesa abre com aquela categoria pré-selecionada

#### Scenario: Data padrão da semana
- **GIVEN** a pessoa aciona a ação de adicionar despesa na linha de uma semana
- **THEN** o modal abre com a data padrão da semana, ainda editável

### Requirement: Listar despesas de uma semana em grid
O sistema SHALL listar, em grid, apenas as despesas da semana selecionada, com data, categoria, descrição, valor e ações para editar ou remover, sem filtro adicional de semana.

#### Scenario: Abrir a listagem a partir da semana
- **GIVEN** uma semana com despesas registradas
- **WHEN** a pessoa aciona a listagem daquela semana
- **THEN** a grid mostra somente as despesas da semana, com as ações de editar e remover em cada linha

#### Scenario: Semana sem despesas
- **GIVEN** uma semana sem despesas registradas
- **WHEN** a pessoa aciona a listagem daquela semana
- **THEN** a grid informa que não há despesas naquela semana

#### Scenario: Editar ou remover pela listagem semanal
- **GIVEN** a listagem de uma semana está aberta
- **WHEN** a pessoa edita ou remove uma despesa pela coluna de ações
- **THEN** a grid e os totais da semana são atualizados sem fechar a listagem

### Requirement: Listar todas as despesas do orçamento em grid
O sistema SHALL oferecer uma listagem geral com todas as despesas do orçamento aberto, identificando a semana de cada uma e oferecendo as mesmas ações da listagem semanal.

#### Scenario: Abrir a listagem geral
- **GIVEN** o orçamento tem despesas em mais de uma semana
- **WHEN** a pessoa aciona a listagem geral do acompanhamento
- **THEN** a grid mostra todas as despesas do orçamento, com a semana de cada uma e as ações de editar e remover

#### Scenario: Orçamento sem despesas
- **GIVEN** o orçamento não tem despesas registradas
- **WHEN** a pessoa aciona a listagem geral
- **THEN** a grid informa que não há despesas registradas

#### Scenario: Editar ou remover pela listagem geral
- **GIVEN** a listagem geral está aberta
- **WHEN** a pessoa edita ou remove uma despesa pela coluna de ações
- **THEN** a grid e os totais do acompanhamento são atualizados sem fechar a listagem

### Requirement: Manter o foco nos totais do período
O sistema SHALL manter no topo do acompanhamento os totais gerais do período. As linhas de categoria SHALL mostrar somente os valores da semana correspondente, sem totais do período inteiro nem barra de progresso por categoria.

#### Scenario: Totais gerais no topo
- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê os totais de planejado, realizado e disponível do período inteiro no topo da tela

#### Scenario: Categoria sem total do período
- **WHEN** a pessoa consulta uma linha de categoria dentro de uma semana
- **THEN** a linha mostra apenas os valores daquela semana, sem acumulado do período nem percentual utilizado da categoria

### Requirement: Exibir saldos e reserva no acompanhamento
O acompanhamento SHALL exibir no topo o saldo da poupança, o saldo da conta corrente e a reserva transferida, junto dos totais de planejado, realizado e disponível do período. O sistema SHALL indicar a data da última atualização de saldo.

#### Scenario: Saldos visíveis no topo
- **GIVEN** um orçamento consolidado
- **WHEN** a pessoa abre o acompanhamento
- **THEN** vê os cards de saldo da poupança, saldo da conta corrente e reserva transferida

#### Scenario: Reconciliação visível
- **WHEN** a pessoa consulta os totais do período
- **THEN** o planejado é igual ao realizado mais o disponível, e o disponível é igual à soma dos dois saldos

#### Scenario: Sem atualização de saldo
- **GIVEN** o orçamento não tem nenhuma atualização de saldo
- **WHEN** a pessoa abre o acompanhamento
- **THEN** o saldo da conta corrente mostra o valor inicial planejado e a tela indica que ainda não houve atualização

#### Scenario: Data da última atualização
- **GIVEN** o orçamento tem atualizações de saldo
- **WHEN** a pessoa consulta o card de saldo da conta corrente
- **THEN** a data da atualização usada é exibida

### Requirement: Exibir o gasto livre reconhecido na semana
O bloco de conta corrente de cada semana SHALL exibir o total planejado da semana, o gasto livre reconhecido na semana e o disponível resultante, sendo o disponível igual ao planejado menos o gasto reconhecido. Quando a semana não tiver atualização de saldo, o gasto reconhecido SHALL aparecer como indisponível e o disponível SHALL permanecer igual ao planejado.

#### Scenario: Semana com atualização
- **GIVEN** uma semana contém uma atualização de saldo que reconheceu gasto livre
- **WHEN** a pessoa consulta a semana
- **THEN** o bloco de conta corrente mostra o gasto livre reconhecido e o disponível da semana reduzido por ele

#### Scenario: Semana sem atualização
- **GIVEN** uma semana não contém nenhuma atualização de saldo
- **WHEN** a pessoa consulta a semana
- **THEN** o gasto livre reconhecido aparece como indisponível e o disponível da conta corrente permanece igual ao planejado da semana

#### Scenario: Categoria de conta corrente
- **GIVEN** a semana tem o bloco de conta corrente derivado do campo do orçamento
- **WHEN** a pessoa consulta o bloco
- **THEN** o gasto livre reconhecido aparece no resumo do bloco, sem linha de categoria individual

#### Scenario: Total do período inclui o gasto reconhecido
- **WHEN** a pessoa consulta o total de realizado do período
- **THEN** ele inclui o gasto livre reconhecido nas atualizações de saldo

### Requirement: Atualizar o saldo pelo acompanhamento
O acompanhamento SHALL oferecer ações separadas para ajustar o saldo da conta corrente e consultar o histórico de atualizações, sem sair da tela. A ação de ajuste SHALL abrir somente o formulário, e o histórico SHALL abrir uma listagem em grid. Após uma alteração, o sistema SHALL recalcular os saldos, o gasto livre e os totais exibidos.

#### Scenario: Abrir a atualização
- **WHEN** a pessoa aciona a atualização de saldo
- **THEN** o sistema abre um formulário com data e saldo da conta corrente

#### Scenario: Salvar uma atualização
- **GIVEN** o formulário de ajuste está aberto
- **WHEN** a pessoa informa uma data e um saldo válidos e confirma
- **THEN** a atualização é salva e o acompanhamento é recalculado

#### Scenario: Consultar o histórico
- **GIVEN** existem atualizações de saldo no orçamento
- **WHEN** a pessoa aciona o histórico de ajustes
- **THEN** o sistema abre uma grid com data, saldo, gasto reconhecido e ações para editar ou remover cada atualização

#### Scenario: Corrigir ou remover pelo acompanhamento
- **GIVEN** o histórico de ajustes está aberto
- **WHEN** a pessoa edita ou remove uma atualização pela coluna de ações
- **THEN** a grid e os saldos e totais do acompanhamento são recalculados sem fechar o histórico

#### Scenario: Erro de validação
- **WHEN** a pessoa tenta salvar uma atualização inválida
- **THEN** o sistema mantém o formulário aberto e explica o erro, sem alterar os dados

### Requirement: Exibir gráfico diário em cada semana
O acompanhamento SHALL exibir em cada semana um gráfico com os dias da semana no eixo horizontal, a série de orçado por dia, a série de gasto por dia e a linha de tendência. O orçado diário SHALL ser o planejado da semana dividido pelos seus dias. O gasto diário SHALL somar as despesas de poupança da data e o gasto livre reconhecido naquela data, sem rateio.

#### Scenario: Semana com movimento
- **GIVEN** uma semana com planejado e despesas
- **WHEN** a pessoa abre a semana
- **THEN** o gráfico mostra as linhas de orçado e gasto para os dias decorridos e a tendência

#### Scenario: Dias futuros
- **GIVEN** a semana ainda não terminou
- **WHEN** a pessoa consulta o gráfico
- **THEN** o orçado aparece para todos os dias, mas gasto e tendência só aparecem até o dia atual

#### Scenario: Semana isolada
- **GIVEN** outra semana recebeu despesas ou atualizações
- **WHEN** a pessoa consulta o gráfico desta semana
- **THEN** os valores desta semana não mudam por causa dos dados da outra

#### Scenario: Semana sem movimento
- **GIVEN** uma semana sem planejado e sem gasto
- **WHEN** a pessoa consulta a semana
- **THEN** o sistema indica que não há movimento em vez de exibir um gráfico vazio

### Requirement: Exibir gráfico geral por semana
O acompanhamento SHALL exibir no topo um gráfico com as semanas do período no eixo horizontal, a série de orçado por semana, a série de gasto por semana e a linha de tendência. O gasto da semana SHALL ser a soma do gasto diário daquela semana.

#### Scenario: Período com mais de uma semana
- **GIVEN** um orçamento com várias semanas
- **WHEN** a pessoa abre o acompanhamento
- **THEN** o gráfico geral mostra o orçado e o gasto de cada semana

#### Scenario: Semanas futuras
- **GIVEN** o período ainda não terminou
- **WHEN** a pessoa consulta o gráfico geral
- **THEN** o orçado aparece para todas as semanas, mas gasto e tendência só aparecem para as semanas já iniciadas

#### Scenario: Agregação sem transporte entre semanas
- **WHEN** a pessoa consulta o gráfico geral
- **THEN** cada semana usa somente o próprio orçado e o próprio gasto, sem saldo acumulado de outra semana

### Requirement: Calcular a linha de tendência
O sistema SHALL calcular a linha de tendência por regressão linear sobre os valores de gasto dos pontos já decorridos. A tendência SHALL ser exibida apenas quando houver ao menos dois pontos decorridos e algum gasto; caso contrário, não SHALL ser exibida.

#### Scenario: Tendência com dados suficientes
- **GIVEN** uma semana com gasto em pelo menos dois dias decorridos
- **WHEN** o gráfico da semana é exibido
- **THEN** a linha de tendência aparece sobre os dias decorridos

#### Scenario: Tendência sem dados suficientes
- **GIVEN** apenas um dia decorrido ou nenhum gasto
- **WHEN** o gráfico é exibido
- **THEN** nenhuma linha de tendência aparece

#### Scenario: Tendência do período
- **GIVEN** mais de uma semana já iniciada
- **WHEN** o gráfico geral é exibido
- **THEN** a tendência é calculada sobre o gasto dessas semanas

### Requirement: Apresentar os gráficos em reais e com contexto
O sistema SHALL exibir os valores dos gráficos em reais, com legenda identificando orçado, gasto e tendência. O sistema SHALL informar que o gasto livre é reconhecido na data da atualização de saldo.

#### Scenario: Valores em reais
- **WHEN** a pessoa posiciona o cursor sobre um ponto do gráfico
- **THEN** o tooltip mostra o valor em reais

#### Scenario: Contexto do gasto livre
- **WHEN** a pessoa consulta um gráfico que contém gasto livre
- **THEN** a tela informa que esse gasto aparece na data da atualização de saldo

#### Scenario: Sem atualização no período
- **GIVEN** não há atualizações de saldo
- **WHEN** a pessoa consulta os gráficos
- **THEN** a série de gasto contém apenas as despesas de poupança e a tela mantém o aviso sobre a atualização
