# Tasks

## 1. Overflow do card da semana

- [x] 1.1 Ajustar `.monitoring-week-metrics`, `.monitoring-account-summary` e `.monitoring-block` com `box-sizing: border-box`, `min-width: 0` e `max-width: 100%`; verificar em 360 px, 768 px e 1240 px que "Planejado na semana", "Gasto livre reconhecido" e "Disponível" ficam dentro do card e que a página não cria rolagem horizontal.

## 2. Alinhamento dos cards do topo

- [x] 2.1 Garantir `align-items: stretch` no `.summary-grid` e altura consistente do `.metric-card`, sem altura fixa; verificar que os seis cards mantêm a mesma altura na linha e que valores longos não são cortados.

## 3. Ícones do planejamento

- [x] 3.1 Trocar `VaadinIcon.CHECK` por `VaadinIcon.ARROW_LEFT` no botão "Voltar para orçamentos" e `VaadinIcon.LOCK` por `VaadinIcon.CHECK` em "Consolidar distribuição"; verificar visualmente que cada ícone corresponde à ação.

## 4. Verificação final

- [x] 4.1 Executar `mvn -q -DskipTests compile` e abrir o acompanhamento e o planejamento; verificar alinhamento, overflow e ícones em largura normal e reduzida.

## Workflow follow-up

- Arquivar esta mudança depois da revisão e da verificação manual.
