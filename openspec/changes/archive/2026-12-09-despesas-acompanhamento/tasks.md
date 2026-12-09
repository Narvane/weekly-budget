# Tasks

## 1. Base do grid de despesas

- [x] 1.1 Criar um construtor de grid reutilizável com Data, Categoria, Descrição, Valor e Ações; usar `ComponentRenderer` para editar e remover, com rótulos acessíveis, e verificar que os callbacks disparam para a despesa correta.
- [x] 1.2 Adicionar a opção de coluna Semana e ordenação por data decrescente; verificar a renderização com e sem a coluna em uma lista com despesas de semanas diferentes.

## 2. Cadastro e listagem semanal

- [x] 2.1 Extrair o formulário de despesa para um `Dialog` próprio de nova/editar, com data padrão da semana de origem; verificar criar, editar e cancelar sem alterar dados.
- [x] 2.2 Criar o `Dialog` de listagem da semana usando o grid filtrado por `fallsIn` e sem filtro de semana; verificar uma semana com despesas e uma semana vazia.
- [x] 2.3 Substituir o botão "Despesas" do rodapé do card por `[Listar despesas]` (outline) e `[Adicionar despesa]` (solid verde), alinhados à direita; verificar que cada botão abre o modal correto.
- [x] 2.4 Após editar ou remover pela listagem semanal, recarregar o estado, reconstruir a grid e atualizar os totais sem fechar o modal; verificar que a linha some ou muda e que os totais acompanham.

## 3. Listagem geral e barra de ações

- [x] 3.1 Criar o `Dialog` de listagem geral com todas as despesas do orçamento e coluna Semana; verificar um orçamento com despesas em várias semanas e um sem despesas.
- [x] 3.2 Adicionar a barra de ações abaixo dos totalizadores com `[Listar despesas]` (outline) e `[Ajustar saldo]` (solid verde), remover o botão de dentro do card de saldo corrente e renomear a ação; verificar que a listagem geral e o modal de saldo atual abrem.
- [x] 3.3 Garantir que editar ou remover pela listagem geral atualiza a grid e os totais sem fechar o modal; verificar.

## 4. Estilos e integração

- [x] 4.1 Remover ou ajustar o CSS das linhas antigas de despesa e ajustar largura e altura dos diálogos e da grid; verificar em 360 px, 768 px e 1240 px sem rolagem horizontal e com a coluna de ações utilizável.
- [x] 4.2 Executar `mvn -q -DskipTests compile` e testar manualmente cadastro, edição, remoção, listagem semanal e listagem geral em um orçamento consolidado.

## Workflow follow-up

- Executar `openspec validate despesas-acompanhamento --strict` e arquivar depois da revisão e da verificação manual.
