# Spec Delta

## ADDED Requirements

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

Se qualquer categoria tiver peso diferente de 100%, mudar o modo de divisão das semanas SHALL pedir confirmação antes de reconstruir as semanas e redistribuir os pesos para 100%. Se a pessoa cancelar, o modo e os pesos SHALL permanecer inalterados.

#### Scenario: Pesos personalizados

- **GIVEN** uma categoria tem uma semana com peso 120%
- **WHEN** a pessoa muda o modo de divisão das semanas
- **THEN** o sistema explica que os pesos serão redistribuídos para 100% e pede confirmação

#### Scenario: Cancelar a mudança

- **WHEN** a pessoa cancela a confirmação
- **THEN** o modo de divisão e todos os pesos permanecem inalterados

#### Scenario: Sem personalização

- **GIVEN** todas as semanas de todas as categorias estão com peso 100%
- **WHEN** a pessoa muda o modo de divisão das semanas
- **THEN** a mudança é aplicada sem confirmação adicional

#### Scenario: Confirmar a mudança

- **WHEN** a pessoa confirma a mudança
- **THEN** as semanas são reconstruídas e os pesos voltam a 100%

## MODIFIED Requirements

### Requirement: Manter ações principais acessíveis

O planejamento SHALL oferecer as ações de voltar para orçamentos e consolidar distribuição no topo e no fim da página, e SHALL informar quais alterações são salvas automaticamente e quais exigem confirmação.

#### Scenario: Ações no topo

- **WHEN** a pessoa abre o planejamento
- **THEN** vê as ações principais antes de percorrer as categorias

#### Scenario: Ações no fim

- **WHEN** a pessoa termina de ajustar as categorias
- **THEN** encontra as mesmas ações no fim da página

#### Scenario: Salvamento automático

- **WHEN** a pessoa ajusta a divisão, uma categoria ou um peso
- **THEN** a tela informa que os pesos são salvos automaticamente e que a divisão e a categoria são salvas pelos botões de confirmação
