# Meu orçamento

Ferramenta individual de orçamento mensal que roda no navegador, sem instalação, conta ou integração bancária. Abra `index.html` em um navegador moderno. Categorias padrão, preferências, orçamentos e lançamentos ficam no armazenamento local do navegador (`localStorage`) deste perfil e dispositivo. Use **Baixar meus dados** para guardar uma cópia JSON.

## Como usar

1. Abra o arquivo `index.html` e crie um orçamento na data em que recebeu o salário.
2. Ajuste os valores semanais por categoria e inicie o plano. A configuração e as semanas desse mês ficam congeladas; os lançamentos de despesas podem continuar sendo adicionados.
3. Registre somente gastos das categorias planejadas. Gastos livres não precisam de lançamento; sua parcela planejada ajuda a visualizar a faixa esperada da conta corrente.
4. Consulte o cartão da semana atual e o andamento diário. Para começar outro mês, crie um novo orçamento.

As categorias padrão são gastos livres, saídas baratas, eventos, presentes, saídas caras e aquisições. Começam com R$ 0,00 e podem ser editadas em **Configurações**. A opção padrão agrupa uma borda curta com a semana de calendário seguinte e junta a borda curta final à semana anterior. A alternativa mantém as duas bordas em semanas próprias.

No fim do mês, confira o que sobrou e transfira para a poupança se quiser. A ferramenta não controla a reserva de emergência nem movimenta dinheiro entre contas.

Os dados do navegador não são sincronizados entre dispositivos. Baixe uma cópia JSON periodicamente se quiser uma cópia de segurança.

## Verificação local

Para conferir as regras de semanas, a cobertura dos meses, a distribuição e o fluxo de criação, reabertura e lançamentos, execute `node smoke-test.cjs` na pasta do projeto.
