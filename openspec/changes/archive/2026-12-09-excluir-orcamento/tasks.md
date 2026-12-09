# Tasks

## 1. Porta e persistência

- [x] 1.1 Adicionar `delete(UUID)` ao `BudgetStore` e implementar no `BudgetPersistenceAdapter` com `repository.deleteById(id)`; verificar que o projeto compila e que a exclusão de um orçamento com filhos é resolvida pela cascata do banco.

## 2. Caso de uso e fluxo

- [x] 2.1 Criar `DeleteBudgetInputPort`, `DeleteBudgetOutputPort`, `DeleteBudgetUseCase`, presenter, controller, flow e bean em `ApplicationConfiguration`; verificar que o caso de uso exclui quando o orçamento existe e devolve "Orçamento não encontrado." quando não existe.
- [x] 2.2 Adicionar teste unitário do caso de uso para sucesso e orçamento não encontrado; executar `mvn -q -Dtest=DeleteBudgetUseCaseTest test` e verificar que os dois cenários passam.

## 3. Ação na Home

- [x] 3.1 Adicionar a ação de excluir no card do orçamento, agrupada com "Abrir orçamento", com ícone de lixeira, estilo de erro e rótulo acessível; verificar o layout em largura normal e reduzida.
- [x] 3.2 Criar a confirmação com o nome do orçamento e aviso de cascata; verificar cancelar (nada muda), confirmar (remove, notifica e atualiza a lista) e orçamento já removido (erro sem quebrar a lista).

## 4. Verificação final

- [x] 4.1 Executar `mvn -q -DskipTests compile` e validar manualmente a exclusão de um rascunho e de um orçamento em acompanhamento, conferindo que categorias, despesas e ajustes de saldo somem.

## Workflow follow-up

- Executar `openspec validate excluir-orcamento --strict` e arquivar depois da revisão e da verificação manual.
