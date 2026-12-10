# Tasks

## 1. Estado em rascunho e tempo real

- [x] 1.1 Refatorar `BudgetPlanningView` para manter estado local e recalcular apenas componentes derivados em `onChange`/`blur`, verificando que totais, resumo semanal e saldo a distribuir atualizam sem recarregar a página

## 2. Salvamento único

- [x] 2.1 Adicionar operação de salvamento em lote (divisão + categorias + pesos) no use case e trocar os botões "Salvar categoria"/"Salvar divisão" por um único "Salvar planejamento", verificando que todas as alterações persistem de uma vez

## 3. Remoção de categoria

- [x] 3.1 Adicionar ação de remover categoria com confirmação e verificar que a categoria sai do orçamento, os totais recalculam e os padrões não são afetados

## 4. Layout inline

- [x] 4.1 Aplicar a skill `vaadin-frontend-design` e compactar o layout (cards menores, campos inline, menos espaço vertical), verificando visualmente a redução de altura e a responsividade
