# Proposal

## Why

A rotina atual não oferece uma forma leve de distribuir o salário ao longo do mês, o que aumenta o risco de faltar dinheiro nas últimas semanas. Um orçamento mensal organizado por semanas deve tornar o ritmo de gastos visível sem exigir o registro cansativo de cada compra cotidiana.

## What Changes

- Permitir abrir um orçamento independente para cada mês com base no salário recebido.
- Planejar o mês em semanas, definindo períodos fortes ou fracos e um limite por semana, sem alterar o plano original durante o mês.
- Usar como padrão semanas contadas a partir do dia em que o orçamento é feito, agrupando as bordas por extensão dos períodos das extremidades; oferecer uma configuração pronta alternativa que mantenha as bordas curtas separadas.
- Acompanhar por semana os valores orçados, gastos registrados nas categorias planejadas, saldo disponível e ritmo diário sugerido.
- Registrar somente despesas pagas pelo orçamento da poupança; manter gastos livres da conta corrente como valor planejado, sem exigir lançamentos individuais.
- Permitir categorias mensais dinâmicas, com valores padrão editáveis e valores específicos substituíveis a cada orçamento.
- Mostrar uma faixa planejada para o saldo da conta ao longo da semana e uma visão diária do andamento.
- Deixar a implementação inicial aberta a uma ferramenta simples, sem exigir aplicativo dedicado nem integração bancária.

## Capabilities

### New Capabilities
- `monthly-budget`: criação de orçamentos mensais independentes, categorias configuráveis e distribuição semanal com acompanhamento do período.

### Modified Capabilities
- Nenhuma.

## Impact

Ainda não há código de produto ou specs existentes neste repositório. O escopo proposto afeta a futura experiência e o modelo de dados de orçamentos mensais, semanas, categorias e lançamentos planejados; tecnologia, armazenamento e canal de entrega serão definidos no design. A regra padrão da semana começa na data do orçamento e agrupa as bordas; uma alternativa pré-configurada mantém as bordas curtas em semanas separadas.
