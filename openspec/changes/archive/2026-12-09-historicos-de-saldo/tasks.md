# Tasks

## 1. Formulário de ajuste

- [x] 1.1 Extrair o formulário de data e saldo para um `Dialog` próprio, usado para nova atualização e para edição; verificar abrir, salvar, cancelar e manter o formulário aberto em erro de validação.

## 2. Histórico em grid

- [x] 2.1 Criar o `Dialog` de histórico com grid de Data, Saldo, Gasto reconhecido e Ações, com editar e remover por linha; verificar ordem decrescente e o estado vazio.
- [x] 2.2 Após editar ou remover uma atualização, recarregar o estado, reconstruir a grid e atualizar os totais e gráficos sem fechar o histórico; verificar que a linha muda ou some e que os valores acompanham.

## 3. Barra de ações

- [x] 3.1 Adicionar `[Histórico de ajustes]` (outline) à esquerda de `[Listar despesas]` e ligar `[Ajustar saldo]` (solid verde) ao formulário; verificar a ordem `[Histórico] [Listar] ... [Ajustar]` e que cada botão abre o modal correto.

## 4. Estilos e integração

- [x] 4.1 Ajustar o CSS dos diálogos e da grid de histórico, removendo os estilos antigos de histórico em cards; verificar em larguras normal e reduzida.
- [x] 4.2 Executar `mvn -q -DskipTests compile` e testar manualmente criar, editar e remover atualizações, conferindo totais, gasto reconhecido e gráficos.

## Workflow follow-up

- Executar `openspec validate historicos-de-saldo --strict` e arquivar depois da revisão e da verificação manual.
