# Design

## Context

O repositório contém apenas a configuração OpenSpec, sem aplicação, código, persistência ou convenções técnicas existentes. A proposta e a spec definem um fluxo individual baseado em orçamentos mensais independentes, com despesas seletivas registradas manualmente. Consulte [proposal.md](proposal.md) e `specs/monthly-budget/spec.md` para motivação e contrato observável.

## Goals / Non-Goals

**Goals:**
- Separar regras de orçamento e composição de semanas da forma de apresentação dos dados.
- Manter configurações padrão de categorias e regra semanal separadas dos valores congelados em cada orçamento mensal.
- Tornar valores e datas calculados a partir dos dados do orçamento, evitando duplicar fontes de verdade.

**Non-Goals:**
- Integração com bancos, importação automática de transações ou controle da reserva de emergência.
- Contabilizar individualmente compras da categoria de gastos livres.
- Implementar notificações por e-mail nesta primeira versão.

## Decisions

- **Começar com uma ferramenta simples de uso individual, sem integração bancária.** O repositório não fornece uma aplicação a estender e o pedido privilegia uma solução simples. Um fluxo manual reduz dependências e permite validar a rotina antes de escolher uma interface definitiva. Alternativas consideradas: aplicativo financeiro completo e importação bancária; ambos adicionam escopo sem serem necessários para o acompanhamento desejado.
- **Persistir cada orçamento mensal como um registro autônomo e manter separadas as preferências padrão.** Ao criar o orçamento, copiar para ele os valores das categorias e a regra semanal então selecionados. Isso permite valores mensais personalizados sem alterar os padrões ou dados de outros meses. Alternativa: recalcular orçamentos antigos sempre que padrões mudarem, o que faria o histórico variar inesperadamente.
- **Representar as regras de semanas como opções nomeadas e reproduzíveis.** O padrão usa a data de criação como início e estende as semanas extremas para agrupar as bordas; a alternativa usa períodos regulares e mantém bordas curtas isoladas. Armazenar a opção escolhida no orçamento e persistir as datas resultantes permite que a visualização permaneça estável. Alternativa: uma única convenção fixa, que impediria a pessoa de trocar para a opção solicitada.
- **Calcular acompanhamento a partir dos limites e lançamentos guardados.** Saldo restante e gasto diário sugerido derivam do orçamento e das despesas registradas, com o número de dias do período exibido para contextualizar a sugestão. A faixa de saldo da conta é uma referência planejada, não uma leitura bancária. Alternativa: registrar saldos bancários reais, o que exigiria conciliação fora do escopo.

## Risks / Trade-offs

- [A regra de agrupamento produz semanas de durações diferentes] → Exibir início, fim e número de dias em cada período, além do limite e do valor diário sugerido.
- [Sem registrar gastos livres, o saldo projetado não representa o saldo bancário real] → Identificar a faixa como planejada e usar os lançamentos apenas para categorias controladas.
- [Não foi indicada uma interface ou tecnologia específica] → Manter o primeiro corte pequeno e decidir a forma de entrega ao iniciar a implementação, usando este modelo de domínio e os requisitos como contrato.
