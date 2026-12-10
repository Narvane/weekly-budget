# weekly-budget-planning Specification

## Purpose

Define categorias e seus valores padrão, distribuir cada total pelas semanas de um período salarial e permitir ajustes relativos com preservação dos totais.

## Requirements

### Requirement: Categorias configuráveis com valores padrão
O sistema MUST permitir criar, consultar, atualizar e excluir categorias e seus valores padrão. Cada orçamento MUST guardar uma cópia independente das categorias e valores usados no planejamento.

#### Scenario: Personalizar uma categoria para um orçamento
- **GIVEN** uma categoria tem um valor padrão configurado
- **WHEN** a pessoa altera o valor dessa categoria num novo orçamento
- **THEN** o orçamento usa o valor informado sem modificar o padrão nem outros orçamentos

#### Scenario: Manter um orçamento ao mudar padrões
- **GIVEN** um orçamento foi salvo com categorias e valores
- **WHEN** a pessoa modifica ou exclui um padrão
- **THEN** as categorias e valores já salvos naquele orçamento permanecem iguais

### Requirement: Salvar categorias padrão em um único passo
A tela de categorias padrão SHALL permitir criar, editar e remover categorias em lote e persistir todas as alterações por um único salvamento.

#### Scenario: Salvar alterações em lote
- **WHEN** a pessoa cria, edita ou remove categorias e aciona salvar
- **THEN** todas as alterações são persistidas de uma vez

#### Scenario: Descarte ao sair sem salvar
- **WHEN** a pessoa sai da tela sem acionar salvar
- **THEN** as alterações ainda não salvas são descartadas

### Requirement: Divisão semanal configurável no período salarial
O sistema MUST dividir o intervalo semiaberto `[data inicial, data final)` em semanas contíguas, oferecendo como padrão o agrupamento das bordas curtas e uma alternativa que as mantém separadas.

#### Scenario: Agrupar a borda inicial curta
- **GIVEN** o período começa numa quinta-feira e a regra padrão está selecionada
- **WHEN** o sistema divide o período em semanas de calendário
- **THEN** a primeira semana vai da quinta-feira ao domingo da semana seguinte, agrupando a borda inicial curta com a semana seguinte

#### Scenario: Manter bordas curtas separadas
- **GIVEN** o período começa numa quinta-feira e a alternativa está selecionada
- **WHEN** o sistema divide o período em semanas de calendário
- **THEN** a primeira semana vai da quinta-feira ao domingo imediato e as bordas curtas permanecem como semanas próprias

#### Scenario: Cobrir o período sem lacunas
- **WHEN** o sistema exibe as semanas de qualquer orçamento
- **THEN** as semanas cobrem cada dia desde a data inicial até a véspera da data final exatamente uma vez

### Requirement: Distribuir valores iniciais por duração
O sistema MUST preencher o valor de cada categoria nas semanas proporcionalmente à quantidade de dias de cada semana, usando o valor padrão ou a substituição definida para o orçamento.

#### Scenario: Inicializar a distribuição
- **GIVEN** uma categoria tem um total definido e o período contém semanas de durações diferentes
- **WHEN** a etapa de planejamento é aberta
- **THEN** cada semana recebe uma parcela proporcional aos seus dias e a soma das parcelas corresponde ao total da categoria, arredondada a centavos

### Requirement: Ajustar o peso semanal por categoria
O sistema MUST permitir aumentar ou diminuir em 10 pontos percentuais o peso relativo de uma semana para uma categoria e recalcular as parcelas das demais semanas, preservando o total daquela categoria.

#### Scenario: Dar mais peso a uma semana
- **GIVEN** o peso inicial de cada semana é 100% e uma categoria foi distribuída proporcionalmente aos dias
- **WHEN** a pessoa pressiona `+` numa semana para essa categoria
- **THEN** o peso da semana aumenta 10 pontos percentuais e as parcelas da categoria são redistribuídas proporcionalmente aos dias e pesos atualizados

#### Scenario: Reduzir o peso de uma semana
- **GIVEN** uma semana tem peso acima de zero para essa categoria
- **WHEN** a pessoa pressiona `−` nessa semana
- **THEN** seu peso diminui 10 pontos percentuais até o mínimo de zero e as demais semanas recebem a parcela correspondente

#### Scenario: Preservar o total ao ajustar pesos
- **WHEN** a pessoa altera pesos de uma ou mais semanas
- **THEN** a soma planejada da categoria permanece igual ao total definido para o orçamento, incluindo o ajuste de arredondamento em centavos

### Requirement: Distribuir a conta corrente pelas semanas com controle de peso
O planejamento SHALL distribuir o valor da conta corrente do orçamento pelas semanas do período e SHALL permitir ajustar o peso semanal dessa distribuição, preservando o total da conta corrente.

#### Scenario: Distribuição inicial da conta corrente
- **WHEN** o planejamento é aberto
- **THEN** o valor da conta corrente é distribuído pelas semanas proporcionalmente aos dias

#### Scenario: Ajustar o peso semanal da conta corrente
- **WHEN** a pessoa ajusta o peso de uma semana da conta corrente
- **THEN** as parcelas das demais semanas são recalculadas, preservando o total da conta corrente

#### Scenario: Preservar o total ao ajustar pesos
- **WHEN** a pessoa altera pesos de uma ou mais semanas da conta corrente
- **THEN** a soma distribuída da conta corrente permanece igual ao valor da conta corrente do orçamento

### Requirement: Entrada monetária localizada e validada
O sistema MUST apresentar valores monetários em reais com rótulos claros, formato pt-BR e duas casas decimais, validando valores vazios ou inválidos sem confundir placeholders com valores reais.

#### Scenario: Digitar valor em reais
- **WHEN** a pessoa informa um valor monetário
- **THEN** a tela aceita a convenção pt-BR, apresenta o valor formatado em BRL com duas casas e mantém o valor numérico exato

#### Scenario: Informar valor inválido
- **WHEN** a pessoa tenta salvar um valor vazio ou inválido num campo obrigatório
- **THEN** o sistema mantém o formulário aberto e explica o erro junto ao campo correspondente

### Requirement: Informar a reserva transferida
O sistema SHALL permitir informar, antes da consolidação, um valor de reserva transferida para fora do orçamento. A reserva SHALL reduzir o salário disponível para planejamento e MUST NOT criar categoria nem alterar a distribuição semanal.

#### Scenario: Informar a reserva
- **GIVEN** um orçamento em planejamento
- **WHEN** a pessoa informa um valor de reserva
- **THEN** o valor é salvo e exibido junto ao salário e ao total planejado

#### Scenario: Salário e diferença com reserva
- **GIVEN** o salário de referência é R$ 5.000,00, as categorias somam R$ 4.000,00 e a reserva é R$ 500,00
- **WHEN** a pessoa consulta o resumo do planejamento
- **THEN** o saldo não destinado é R$ 500,00 e a reserva aparece separada do total planejado

#### Scenario: Reserva não vira categoria
- **GIVEN** a pessoa informa uma reserva
- **WHEN** consulta as categorias e as semanas do orçamento
- **THEN** a reserva não aparece como categoria nem recebe distribuição semanal

#### Scenario: Reserva negativa
- **WHEN** a pessoa tenta salvar uma reserva negativa
- **THEN** o sistema informa o erro e não altera a reserva

#### Scenario: Reserva maior que o salário
- **WHEN** a pessoa tenta salvar uma reserva maior que o salário de referência
- **THEN** o sistema informa o erro e não altera a reserva

#### Scenario: Reserva após a consolidação
- **GIVEN** o orçamento já está em acompanhamento
- **WHEN** a pessoa tenta alterar a reserva
- **THEN** o sistema mantém a reserva consolidada inalterada

### Requirement: Editar a divisão do salário no planejamento
O planejamento SHALL exibir a divisão entre conta corrente, poupança e reserva, permitindo editar conta corrente e reserva antes da consolidação. A poupança SHALL ser o salário menos a conta corrente, e o disponível para categorias SHALL ser a poupança menos a reserva.

#### Scenario: Salvar a divisão
- **GIVEN** o salário é R$ 5.000,00, a conta corrente é R$ 1.500,00 e a reserva é R$ 500,00
- **WHEN** a pessoa salva a divisão
- **THEN** o valor de conta corrente do orçamento passa a R$ 1.500,00, a reserva fica em R$ 500,00 e o disponível para poupança é R$ 3.000,00

#### Scenario: Conta corrente maior que o salário
- **WHEN** a pessoa tenta salvar uma conta corrente maior que o salário
- **THEN** o sistema informa o erro e não altera a divisão

#### Scenario: Reserva maior que a poupança
- **GIVEN** o salário é R$ 5.000,00 e a conta corrente é R$ 4.000,00
- **WHEN** a pessoa tenta salvar uma reserva maior que R$ 1.000,00
- **THEN** o sistema informa o erro e não altera a divisão

#### Scenario: Distribuição da poupança
- **GIVEN** o disponível para poupança é R$ 3.000,00 e as categorias de poupança somam R$ 2.500,00
- **WHEN** a pessoa consulta a divisão
- **THEN** o sistema mostra R$ 2.500,00 distribuídos e R$ 500,00 não distribuídos

#### Scenario: Divisão após a consolidação
- **GIVEN** o orçamento já está em acompanhamento
- **WHEN** a pessoa tenta alterar a divisão
- **THEN** o sistema mantém a divisão consolidada inalterada

### Requirement: Exibir resumo semanal do planejamento
O planejamento SHALL exibir, para cada semana, o total planejado e as parcelas de conta corrente e de poupança. O resumo SHALL refletir alterações de totais e pesos.

#### Scenario: Resumo por semana
- **GIVEN** as categorias estão distribuídas nas semanas
- **WHEN** a pessoa consulta o planejamento
- **THEN** cada semana mostra o total planejado, a parcela de conta corrente e a de poupança

#### Scenario: Atualização do resumo
- **WHEN** a pessoa altera o total de uma categoria ou o peso de uma semana
- **THEN** o resumo semanal é recalculado

#### Scenario: Semana sem valores
- **GIVEN** uma semana está com zero em todas as categorias
- **WHEN** o resumo é exibido
- **THEN** a semana mostra zero nas três parcelas

### Requirement: Destacar a semana atual no planejamento
O planejamento SHALL destacar a semana que contém a data atual no resumo semanal e nos cards de semana das categorias. Quando a data atual não pertencer a nenhuma semana do orçamento, nenhuma semana SHALL ser destacada.

#### Scenario: Semana atual no período
- **GIVEN** a data atual pertence a uma das semanas do orçamento
- **WHEN** a pessoa consulta o planejamento
- **THEN** a semana correspondente aparece destacada no resumo e nos cards de categoria

#### Scenario: Data atual fora do período
- **GIVEN** a data atual não pertence a nenhuma semana do orçamento
- **WHEN** a pessoa consulta o planejamento
- **THEN** nenhuma semana aparece destacada

### Requirement: Exibir sugestão diária no resumo semanal
O resumo semanal SHALL exibir, para cada semana, a sugestão diária calculada como o total planejado da semana dividido pela quantidade de dias da semana.

#### Scenario: Sugestão diária por semana
- **GIVEN** uma semana tem R$ 700,00 planejados em 7 dias
- **WHEN** a pessoa consulta o resumo semanal
- **THEN** a sugestão diária aparece como R$ 100,00

#### Scenario: Sugestão recalculada
- **WHEN** a pessoa altera o total de uma categoria ou o peso de uma semana
- **THEN** a sugestão diária do resumo é recalculada

#### Scenario: Semana sem valores
- **GIVEN** uma semana está com zero em todas as categorias
- **WHEN** o resumo é exibido
- **THEN** a sugestão diária aparece como zero

### Requirement: Avisar sobre poupança não distribuída
O planejamento SHALL exibir um aviso quando a soma das categorias de poupança for diferente do disponível para poupança. O aviso SHALL indicar quanto falta distribuir ou quanto as categorias ultrapassam o disponível, e SHALL aparecer também na confirmação de consolidação. O aviso MUST NOT impedir a consolidação.

#### Scenario: Poupança não distribuída
- **GIVEN** o disponível para poupança é R$ 3.000,00 e as categorias somam R$ 2.500,00
- **WHEN** a pessoa consulta o planejamento
- **THEN** o sistema avisa que R$ 500,00 ainda não foram distribuídos

#### Scenario: Categorias acima do disponível
- **GIVEN** as categorias de poupança somam mais que o disponível
- **WHEN** a pessoa consulta o planejamento
- **THEN** o sistema avisa quanto as categorias ultrapassam o disponível

#### Scenario: Poupança totalmente distribuída
- **GIVEN** as categorias de poupança somam exatamente o disponível
- **WHEN** a pessoa consulta o planejamento
- **THEN** nenhum aviso de poupança não distribuída é exibido

#### Scenario: Aviso na consolidação
- **GIVEN** existe diferença entre distribuído e disponível
- **WHEN** a pessoa abre a confirmação de consolidação
- **THEN** o diálogo mostra o mesmo aviso antes de confirmar

### Requirement: Manter ações principais acessíveis
O planejamento SHALL oferecer as ações de voltar para orçamentos, salvar o planejamento e consolidar distribuição no topo e no fim da página. As alterações de divisão, categorias e pesos SHALL ser persistidas por um único salvamento do planejamento.

#### Scenario: Ações no topo
- **WHEN** a pessoa abre o planejamento
- **THEN** vê as ações principais antes de percorrer as categorias

#### Scenario: Ações no fim
- **WHEN** a pessoa termina de ajustar as categorias
- **THEN** encontra as mesmas ações no fim da página

#### Scenario: Salvamento automático
- **WHEN** a pessoa ajusta a divisão, categorias ou pesos
- **THEN** a tela informa que as alterações serão persistidas por um único botão de salvar o planejamento

### Requirement: Ajustar peso sem interromper a interação

Ao ajustar o peso de uma semana, o planejamento SHALL atualizar os valores afetados sem recriar a página, preservando a posição de rolagem, o foco do controle acionado e os textos ainda não salvos nos demais campos. Acionamentos rápidos e sucessivos SHALL NOT ser descartados.

#### Scenario: Rolagem preservada

- **GIVEN** a pessoa está com a tela rolada até uma categoria no fim da página
- **WHEN** ela pressiona `+` ou `−` em uma semana
- **THEN** a tela permanece na mesma posição de rolagem

#### Scenario: Foco preservado

- **GIVEN** o botão `+` de uma semana está focado
- **WHEN** a pessoa o aciona
- **THEN** o foco permanece no controle e ela pode repetir a ação pelo teclado

#### Scenario: Cliques rápidos

- **GIVEN** o peso da semana está em 100%
- **WHEN** a pessoa aciona `−` duas vezes rapidamente
- **THEN** o peso termina em 80% e as duas reduções são aplicadas

#### Scenario: Texto digitado preservado

- **GIVEN** a pessoa digitou um novo nome ou total em uma categoria sem salvar
- **WHEN** ela ajusta o peso de uma semana
- **THEN** o texto digitado permanece no campo

### Requirement: Representar o ritmo semanal de cada categoria

O planejamento SHALL classificar cada semana de uma categoria em cinco níveis — muito apertada, apertada, equilibrada, folgada e muito folgada — comparando o valor diário da semana com a média diária da própria categoria. Categorias com total zero SHALL permanecer neutras. A representação SHALL combinar cor, rótulo textual e ícone ou seta, e SHALL NOT depender apenas de cor.

#### Scenario: Cálculo do ritmo

- **GIVEN** uma categoria tem R$ 600,00 distribuídos em 30 dias e uma semana de 4 dias recebeu R$ 60,00
- **WHEN** o ritmo da semana é calculado
- **THEN** o valor diário é R$ 15,00 contra uma média de R$ 20,00, resultando em uma semana muito apertada

#### Scenario: Semana dentro da média

- **GIVEN** o valor diário da semana está entre 90% e 110% da média da categoria
- **WHEN** a semana é classificada
- **THEN** ela aparece como equilibrada, com o tom âmbar

#### Scenario: Semana acima da média

- **GIVEN** o valor diário da semana é mais de 20% superior à média da categoria
- **WHEN** a semana é classificada
- **THEN** ela aparece como muito folgada, com o tom verde mais forte

#### Scenario: Categoria sem valor

- **GIVEN** o total planejado da categoria é zero
- **WHEN** as semanas da categoria são exibidas
- **THEN** nenhuma semana recebe classificação de ritmo e todas ficam no estado neutro

#### Scenario: Semanas iguais

- **GIVEN** todas as semanas de uma categoria têm o mesmo valor diário
- **WHEN** as semanas são classificadas
- **THEN** todas aparecem como equilibradas

#### Scenario: Peso 100% fora da média

- **GIVEN** uma categoria tem pesos 100%, 60%, 140% e 60%
- **WHEN** as semanas são classificadas
- **THEN** a semana de 100% aparece como folgada, porque está acima da média da categoria

#### Scenario: Cor não é o único sinal

- **WHEN** uma semana é classificada
- **THEN** o card mostra também um rótulo textual e uma seta ou ícone correspondente ao nível

### Requirement: Representar o ritmo agregado do mês

O resumo semanal SHALL somar, para cada semana, os valores planejados de todas as categorias do orçamento e SHALL classificar o total da semana com os mesmos cinco níveis de ritmo, comparando seu valor diário com a média diária do período. A cor do resumo SHALL refletir esse total agregado, incluindo conta corrente e poupança.

#### Scenario: Soma de todas as categorias

- **GIVEN** a categoria A tem R$ 100,00 na semana 1 e a categoria B tem R$ 200,00 na mesma semana
- **WHEN** o resumo da semana 1 é calculado
- **THEN** a classificação usa R$ 300,00 como total planejado da semana

#### Scenario: Mês equilibrado

- **GIVEN** todas as semanas têm valor diário dentro de 10% da média do período
- **WHEN** o resumo é exibido
- **THEN** todas as semanas aparecem como equilibradas

#### Scenario: Mês com altos e baixos

- **GIVEN** uma semana está mais de 20% acima da média do período e outra mais de 20% abaixo
- **WHEN** o resumo é exibido
- **THEN** a semana acima aparece como muito folgada e a abaixo como muito apertada

#### Scenario: Período sem valores

- **GIVEN** nenhuma categoria tem valor planejado no período
- **WHEN** o resumo é exibido
- **THEN** todas as semanas ficam no estado neutro

### Requirement: Exibir mapa do mês

O planejamento SHALL exibir uma faixa compacta com todas as semanas do período, cada uma com a cor e o rótulo do ritmo agregado, para leitura rápida de equilíbrio ou altos e baixos. A faixa SHALL usar a mesma classificação e o mesmo total do resumo semanal.

#### Scenario: Faixa com as semanas

- **GIVEN** o período tem quatro semanas
- **WHEN** o planejamento é exibido
- **THEN** a faixa mostra quatro chips, cada um com o número da semana, sua cor e seu rótulo de ritmo

#### Scenario: Leitura acessível

- **WHEN** a pessoa navega pela faixa com leitor de tela
- **THEN** cada chip informa a semana e o nível de ritmo em texto, sem depender apenas da cor

#### Scenario: Atualização junto com o resumo

- **WHEN** a pessoa altera o peso de uma semana
- **THEN** a classificação da faixa é atualizada junto com o card correspondente do resumo

### Requirement: Controlar o peso com limites e feedback

O planejamento SHALL apresentar o peso da semana como um controle de passo `[−] Peso N% [+]`, com incremento e decremento de 10 pontos percentuais. O botão `−` SHALL estar desabilitado quando o peso for zero e quando a redução deixaria todas as semanas com peso zero. O controle SHALL explicar o passo de 10 pontos percentuais e SHALL anunciar o novo valor após o ajuste.

#### Scenario: Peso zero

- **GIVEN** uma semana está com peso 0%
- **WHEN** o controle é exibido
- **THEN** o botão `−` aparece desabilitado

#### Scenario: Último peso positivo

- **GIVEN** todas as outras semanas estão com peso 0% e esta semana está com 10%
- **WHEN** o controle é exibido
- **THEN** o botão `−` aparece desabilitado para impedir que todos os pesos cheguem a zero

#### Scenario: Ajuste de dez pontos

- **GIVEN** uma semana está com peso 100%
- **WHEN** a pessoa aciona `+`
- **THEN** o peso passa a 110% e o valor da semana é recalculado

#### Scenario: Explicação do passo

- **WHEN** a pessoa focaliza ou passa o mouse sobre `+` ou `−`
- **THEN** o controle informa que o passo é de 10 pontos percentuais

#### Scenario: Anúncio do novo valor

- **WHEN** a pessoa ajusta o peso
- **THEN** uma região `aria-live` anuncia a semana, a categoria, o novo peso e o novo valor

### Requirement: Avisar antes de redistribuir ao mudar o modo das semanas

Mudar o modo de divisão das semanas SHALL pedir confirmação antes de reconstruir as semanas e resetar o planejamento. Ao confirmar, o sistema SHALL reconstruir as semanas, devolver todos os pesos para 100% e devolver os valores das categorias ao estado inicial, como ao abrir o orçamento pela primeira vez. Se a pessoa cancelar, o modo, os pesos e os valores SHALL permanecer inalterados.

#### Scenario: Pesos personalizados

- **GIVEN** uma categoria tem uma semana com peso diferente de 100%
- **WHEN** a pessoa muda o modo de divisão das semanas
- **THEN** o sistema explica que o planejamento será reconstruído e resetado (pesos e valores) e pede confirmação

#### Scenario: Cancelar a mudança

- **WHEN** a pessoa cancela a confirmação
- **THEN** o modo de divisão, os pesos e os valores permanecem inalterados

#### Scenario: Sem personalização

- **GIVEN** todas as semanas de todas as categorias estão com peso 100%
- **WHEN** a pessoa muda o modo de divisão das semanas
- **THEN** o sistema ainda pede confirmação, pois o reset apaga valores e pesos

#### Scenario: Confirmar a mudança

- **WHEN** a pessoa confirma a mudança
- **THEN** as semanas são reconstruídas, os pesos voltam a 100% e os valores das categorias voltam ao estado inicial, refletindo imediatamente sem recarregar a página

### Requirement: Atualizar o planejamento em tempo real
O planejamento SHALL recalcular os totais, os resumos semanais e o saldo a distribuir conforme a pessoa digita ou altera os valores (nos eventos de mudança e de perda de foco), sem recarregar a página, e SHALL persistir essas alterações somente ao salvar o planejamento.

#### Scenario: Atualização ao digitar
- **WHEN** a pessoa altera o total de uma categoria
- **THEN** os totais, o resumo semanal e o saldo a distribuir são recalculados imediatamente, sem recarregar a página

#### Scenario: Atualização ao sair do campo
- **WHEN** a pessoa edita um valor e move o foco para outro campo
- **THEN** os valores derivados são recalculados sem perder o texto digitado

#### Scenario: Persistência pelo salvamento
- **WHEN** a pessoa aciona salvar o planejamento
- **THEN** todas as alterações de divisão, categorias e pesos são persistidas de uma vez

### Requirement: Remover categoria do planejamento
O planejamento SHALL permitir remover uma categoria do orçamento, com confirmação, sem afetar as categorias padrão nem outros orçamentos.

#### Scenario: Remover uma categoria
- **GIVEN** o planejamento tem mais de uma categoria
- **WHEN** a pessoa remove uma categoria e confirma
- **THEN** a categoria e suas semanas são removidas do orçamento e os totais são recalculados

#### Scenario: Cancelar a remoção
- **WHEN** a pessoa cancela a confirmação de remoção
- **THEN** a categoria permanece no planejamento

#### Scenario: Padrões preservados
- **WHEN** a pessoa remove uma categoria do orçamento
- **THEN** as categorias padrão e os demais orçamentos não são alterados
