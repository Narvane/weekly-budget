# Tasks

## 1. Validação de data futura

- [x] 1.1 Adicionar a checagem de data futura no `BalanceUpdateUseCase.update` usando o `Clock` já injetado; verificar que uma data posterior a hoje mostra o erro e não grava a atualização, e que a data de hoje continua válida.
- [x] 1.2 Verificar que a edição de uma atualização também respeita a regra de data futura e que os totais e gráficos continuam coerentes.

## 2. Planejamento

- [x] 2.1 Separar os campos de conta corrente/reserva do botão "Salvar divisão", deixando o botão em uma linha própria alinhada à direita; verificar que ele não desce mais junto com o texto de ajuda.
- [x] 2.2 Mover o badge de conta para a linha de título do card de categoria de poupança, mantendo nome/total/salvar alinhados na linha de edição; verificar em largura normal e reduzida.

## 3. Modal e listas

- [x] 3.1 Deixar o campo de data da despesa com a mesma largura dos outros campos do modal; verificar o formulário de nova despesa e de edição.
- [x] 3.2 Fazer as linhas de despesa e de histórico de saldo ocuparem a largura total do modal; verificar listas curtas e longas.

## 4. Gráficos e auditoria

- [x] 4.1 Conter o overflow dos gráficos nos cards e no host do gráfico geral; verificar em largura normal e reduzida que a página não cria rolagem horizontal.
- [x] 4.2 Revisar os demais alinhamentos das telas de planejamento e acompanhamento (badges de semana atual, ações no topo, resumo semanal, rodapé do modal) e corrigir o que estiver quebrado.
- [x] 4.3 Executar `mvn -q -DskipTests compile`, `mvn -DskipTests package` e abrir o JAR; verificar planejamento, acompanhamento, gráficos e modal sem erro.
- [x] 4.4 Executar `openspec validate ajustes-finos --strict` e `openspec validate --specs`; verificar que a mudança e as specs principais continuam válidas.

## Workflow follow-up

- Arquivar esta mudança depois da revisão e da verificação manual.
- Conferir a spec principal de `account-balances` depois do arquivamento.
