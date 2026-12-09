(() => {
  const core = window.BudgetCore;
  const STORAGE_KEY = 'meu-orcamento-v1';
  const moneyFormat = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
  const monthFormat = new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric' });
  const shortDate = new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: 'short' });
  const longDate = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'long', year: 'numeric' });
  const defaultCategories = [
    { id: 'free-spending', label: 'Gastos livres', defaultAmount: 0, freeSpending: true },
    { id: 'cheap-outings', label: 'Saídas baratas', defaultAmount: 0, freeSpending: false },
    { id: 'events', label: 'Eventos', defaultAmount: 0, freeSpending: false },
    { id: 'gifts', label: 'Presentes', defaultAmount: 0, freeSpending: false },
    { id: 'expensive-outings', label: 'Saídas caras', defaultAmount: 0, freeSpending: false },
    { id: 'purchases', label: 'Aquisições', defaultAmount: 0, freeSpending: false },
  ];

  const $ = (id) => document.getElementById(id);
  const state = loadState();
  let workingBudget = null;
  let toastTimer = null;

  function id() { return globalThis.crypto?.randomUUID?.() || `id-${Date.now()}-${Math.random().toString(16).slice(2)}`; }
  function loadState() {
    try {
      const saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null');
      if (saved && Array.isArray(saved.budgets) && saved.preferences) {
        return { preferences: { weekRule: saved.preferences.weekRule || 'grouped', categories: Array.isArray(saved.preferences.categories) ? saved.preferences.categories : structuredClone(defaultCategories) }, budgets: saved.budgets, selectedBudgetId: saved.selectedBudgetId || saved.budgets.at(-1)?.id || null };
      }
    } catch (error) { console.warn('Não foi possível ler os dados salvos.', error); }
    return { preferences: { weekRule: 'grouped', categories: structuredClone(defaultCategories) }, budgets: [], selectedBudgetId: null };
  }
  function saveState() { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); }
  function formatMoney(value) { return moneyFormat.format(Number(value) || 0); }
  function dateValue(value) { return core.parseDate(value); }
  function dateLabel(value) { return longDate.format(dateValue(value)); }
  function html(value) { return String(value ?? '').replace(/[&<>"']/g, (char) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char]); }
  function budget() { return state.budgets.find((item) => item.id === state.selectedBudgetId) || null; }
  function allPlan(categories, weeks) { return core.weekTotals(categories, weeks); }
  function toast(message) { const element = $('toast'); element.textContent = message; element.classList.add('visible'); clearTimeout(toastTimer); toastTimer = setTimeout(() => element.classList.remove('visible'), 2400); }
  function showDialog(dialogId) { const dialog = $(dialogId); if (!dialog.open) dialog.showModal(); }
  function closeDialog(dialogId) { const dialog = $(dialogId); if (dialog.open) dialog.close(); }

  function renderMonthSelect() {
    const select = $('monthSelect');
    select.replaceChildren();
    if (!state.budgets.length) { select.add(new Option('Nenhum orçamento', '')); select.disabled = true; return; }
    select.disabled = false;
    [...state.budgets].sort((a, b) => b.id.localeCompare(a.id)).forEach((item) => {
      const date = dateValue(`${item.id}-01`);
      const option = new Option(monthFormat.format(date), item.id);
      option.selected = item.id === state.selectedBudgetId;
      select.add(option);
    });
  }

  function render() {
    renderMonthSelect();
    const selected = budget();
    $('emptyState').hidden = Boolean(selected);
    $('dashboard').hidden = !selected;
    if (selected) renderDashboard(selected);
  }

  function renderDashboard(item) {
    const monthDate = dateValue(`${item.id}-01`);
    $('budgetEyebrow').textContent = `ORÇAMENTO DE ${monthFormat.format(monthDate).toLocaleUpperCase('pt-BR')}`;
    $('budgetTitle').textContent = monthFormat.format(monthDate).replace(/^./, (letter) => letter.toLocaleUpperCase('pt-BR'));
    $('budgetSubtitle').textContent = `Iniciado em ${dateLabel(item.startDate)} · salário recebido de ${formatMoney(item.salary)}`;
    const planned = allPlan(item.categories, item.weeks);
    const plannedTotal = planned.reduce((sum, week) => sum + week.total, 0);
    const remainingSalary = Number(item.salary) - plannedTotal;
    const currentIndex = core.currentWeekIndex(item.weeks);
    const shownIndex = currentIndex >= 0 ? currentIndex : Math.max(0, item.weeks.findIndex((week) => week.start > core.todayKey()));
    const focusIndex = shownIndex >= 0 ? shownIndex : item.weeks.length - 1;
    const focus = planned[focusIndex];
    const actual = core.expenseTotals(item.expenses || [], focus);
    const available = focus.total - actual;
    const daysRemaining = core.daysBetween(dateValue(focus.start > core.todayKey() ? focus.start : core.todayKey()), dateValue(focus.end));
    const dailyAvailable = available / Math.max(1, daysRemaining);
    $('budgetSummary').innerHTML = `
      <article class="summary-card"><div class="label">Salário do mês</div><div class="value">${formatMoney(item.salary)}</div><div class="detail">Informado ao criar o orçamento</div></article>
      <article class="summary-card"><div class="label">Plano distribuído</div><div class="value">${formatMoney(plannedTotal)}</div><div class="detail">${formatMoney(remainingSalary)} ainda não destinado</div></article>
      <article class="summary-card highlight"><div class="label">Disponível nesta semana</div><div class="value">${formatMoney(available)}</div><div class="detail">${formatMoney(Math.max(0, dailyAvailable))} por dia até ${shortDate.format(dateValue(focus.end))}</div></article>`;
    renderWeeks(item, planned, focusIndex);
    renderExpenses(item);
    renderCategories(item, planned);
  }

  function renderWeeks(item, planned, focusIndex) {
    const ranges = core.accountRanges(item.checkingBalance, planned);
    $('weeksGrid').innerHTML = item.weeks.map((week, index) => {
      const totals = planned[index];
      const spent = core.expenseTotals(item.expenses || [], week);
      const available = totals.total - spent;
      const percent = totals.total <= 0 ? 0 : Math.max(0, Math.min(100, spent / totals.total * 100));
      const daysOpen = week.start > core.todayKey() ? week.days : Math.max(0, core.daysBetween(dateValue(core.todayKey() < week.start ? week.start : core.todayKey()), dateValue(week.end)));
      const daily = totals.total / Math.max(1, week.days);
      const range = ranges[index];
      const weekName = week.days > 7 ? `Semana ${index + 1} · estendida` : `Semana ${index + 1}`;
      const categories = item.categories.map((category) => {
        const allocation = Number(category.weekly[week.index] || 0);
        const categorySpent = core.expenseTotals(item.expenses || [], week, category.id);
        return `<div class="week-detail"><span>${html(category.label)}</span><b>${formatMoney(allocation - categorySpent)} disponível</b></div>`;
      }).join('');
      const kind = week.kind || 'normal';
      const kindText = kind === 'strong' ? 'Forte' : kind === 'weak' ? 'Fraca' : 'Regular';
      return `<article class="week-card ${index === focusIndex && core.currentWeekIndex(item.weeks) >= 0 ? 'current' : ''}">
        <div class="week-top"><div><h3>${weekName}</h3><div class="week-dates">${shortDate.format(dateValue(week.start))} – ${shortDate.format(dateValue(week.end))} · ${week.days} ${week.days === 1 ? 'dia' : 'dias'}</div></div><span class="pill ${kind}">${kindText}</span></div>
        <div class="week-numbers"><div class="week-number"><span>Plano inicial</span><b>${formatMoney(totals.total)}</b></div><div class="week-number"><span>Já saiu</span><b>${formatMoney(spent)}</b></div><div class="week-number"><span>Disponível</span><b>${formatMoney(available)}</b></div></div>
        <div class="progress-track" aria-label="${Math.round(percent)}% do orçamento usado"><span style="width:${percent}%"></span></div>
        <div class="week-details"><div class="week-detail"><span>Ritmo diário</span><b>${formatMoney(daily)} / dia</b></div><div class="week-detail"><span>Dias restantes</span><b>${daysOpen}</b></div><div class="week-detail"><span>Conta corrente prevista</span><b>${formatMoney(range.opening)} → ${formatMoney(range.closing)}</b></div>${categories}</div>
        ${index === focusIndex && core.currentWeekIndex(item.weeks) >= 0 ? '<span class="current-note">Você está nesta semana</span>' : ''}
      </article>`;
    }).join('');
  }

  function renderExpenses(item) {
    const categories = new Map(item.categories.map((category) => [category.id, category.label]));
    const expenses = [...(item.expenses || [])].sort((a, b) => b.date.localeCompare(a.date) || b.id.localeCompare(a.id)).slice(0, 8);
    $('expenseList').innerHTML = expenses.length ? expenses.map((expense) => `<div class="expense-row"><div><div class="expense-title">${html(expense.description || categories.get(expense.categoryId) || 'Gasto')}</div><div class="expense-meta">${html(categories.get(expense.categoryId) || 'Categoria removida')} · ${shortDate.format(dateValue(expense.date))}</div></div><div class="expense-amount">− ${formatMoney(expense.amount)}</div><button class="delete-expense" data-expense-id="${html(expense.id)}" aria-label="Excluir lançamento" title="Excluir">×</button></div>`).join('') : '<p class="empty-inline">Nenhum gasto planejado lançado ainda.</p>';
  }

  function renderCategories(item, planned) {
    const rows = item.categories.map((category) => {
      const total = category.weekly.reduce((sum, value) => sum + Number(value || 0), 0);
      const spent = (item.expenses || []).filter((expense) => expense.categoryId === category.id).reduce((sum, expense) => sum + Number(expense.amount), 0);
      return `<div class="category-row"><span class="category-name">${html(category.label)}</span><span class="category-amount">${formatMoney(total - spent)}</span><span class="category-hint">${category.freeSpending ? 'Planejado · sem lançamentos individuais' : `${formatMoney(spent)} gastos de ${formatMoney(total)}`}</span></div>`;
    }).join('');
    $('categoryList').innerHTML = rows || '<p class="empty-inline">Sem categorias.</p>';
  }

  function dateForInput(date = new Date()) { return core.dateKey(date); }
  function getWorkingMonthlyAmount(category) { return category.weekly.reduce((sum, amount) => sum + Number(amount || 0), 0); }

  function startBudgetDialog() {
    const date = dateForInput();
    $('budgetDate').value = date;
    $('salary').value = '';
    $('checkingBalance').value = '';
    $('weekRule').value = state.preferences.weekRule;
    workingBudget = { startDate: date, weeks: core.generateWeeks(date, state.preferences.weekRule), categories: state.preferences.categories.map((category) => ({ id: category.id, label: category.label, freeSpending: category.freeSpending, weekly: core.seedWeeklyAmounts(category.defaultAmount, core.generateWeeks(date, state.preferences.weekRule)) })), kind: [] };
    renderAllocationTable();
    showDialog('budgetDialog');
  }

  function updateWorkingDate() {
    if (!workingBudget) return;
    const startDate = $('budgetDate').value;
    if (!startDate) return;
    const monthly = workingBudget.categories.map((category) => getWorkingMonthlyAmount(category));
    workingBudget.startDate = startDate;
    workingBudget.weeks = core.generateWeeks(startDate, $('weekRule').value);
    workingBudget.categories.forEach((category, index) => { category.weekly = core.seedWeeklyAmounts(monthly[index], workingBudget.weeks); });
    renderAllocationTable();
  }

  function renderAllocationTable() {
    if (!workingBudget) return;
    const headers = workingBudget.weeks.map((week, index) => {
      const weekNo = index + 1;
      const start = shortDate.format(dateValue(week.start));
      const end = shortDate.format(dateValue(week.end));
      return `<th><div>Semana ${weekNo}</div><small>${start}–${end} · ${week.days}d</small><select class="kind-select" data-week-kind="${index}" aria-label="Classificação da semana ${weekNo}"><option value="normal" ${week.kind === 'normal' ? 'selected' : ''}>Regular</option><option value="strong" ${week.kind === 'strong' ? 'selected' : ''}>Forte</option><option value="weak" ${week.kind === 'weak' ? 'selected' : ''}>Fraca</option></select></th>`;
    }).join('');
    const rows = workingBudget.categories.map((category) => `<tr><td><div class="category-cell"><input class="category-name-input" data-category-label="${html(category.id)}" value="${html(category.label)}" aria-label="Nome da categoria"><span class="free-flag">${category.freeSpending ? 'livre' : ''}</span>${category.freeSpending ? '' : `<button type="button" class="row-remove" data-remove-budget-category="${html(category.id)}" aria-label="Remover categoria">×</button>`}</div></td>${workingBudget.weeks.map((week, index) => `<td><input type="number" min="0" step="0.01" data-amount-category="${html(category.id)}" data-amount-week="${index}" value="${Number(category.weekly[index] || 0).toFixed(2)}" aria-label="${html(category.label)} na semana ${index + 1}"></td>`).join('')}</tr>`).join('');
    const totals = workingBudget.weeks.map((week) => workingBudget.categories.reduce((sum, category) => sum + Number(category.weekly[week.index] || 0), 0));
    const totalRow = `<tr><td><strong>Total da semana</strong></td>${totals.map((total) => `<td><strong>${formatMoney(total)}</strong></td>`).join('')}</tr>`;
    $('allocationTable').innerHTML = `<table class="allocation-table"><thead><tr><th>Categoria</th>${headers}</tr></thead><tbody>${rows}${totalRow}</tbody></table>`;
    const sum = totals.reduce((total, value) => total + value, 0);
    const salary = Number($('salary').value) || 0;
    const difference = salary - sum;
    $('salaryCheck').textContent = `Distribuído: ${formatMoney(sum)} · ${difference >= 0 ? `Restante: ${formatMoney(difference)}` : `Acima do salário em ${formatMoney(Math.abs(difference))}`}`;
    $('salaryCheck').classList.toggle('danger-hint', difference < 0);
  }

  function openSettings() {
    $('defaultRule').value = state.preferences.weekRule;
    renderSettingsCategories();
    showDialog('settingsDialog');
  }
  function renderSettingsCategories() {
    $('settingsCategoryRows').innerHTML = state.preferences.categories.map((category) => `<div class="default-row" data-default-row="${html(category.id)}"><input data-default-label="${html(category.id)}" value="${html(category.label)}" aria-label="Nome da categoria padrão"><input data-default-amount="${html(category.id)}" type="number" min="0" step="0.01" value="${Number(category.defaultAmount || 0).toFixed(2)}" aria-label="Valor padrão"><label class="free-setting"><input data-default-free="${html(category.id)}" type="checkbox" ${category.freeSpending ? 'checked' : ''}> Livre</label><button class="row-remove" type="button" data-delete-default="${html(category.id)}" aria-label="Excluir categoria padrão">×</button></div>`).join('');
  }

  function openExpenseDialog() {
    const item = budget();
    const categories = item.categories.filter((category) => !category.freeSpending);
    $('expenseCategory').innerHTML = categories.map((category) => `<option value="${html(category.id)}">${html(category.label)}</option>`).join('');
    $('expenseDate').value = core.todayKey();
    $('expenseAmount').value = '';
    $('expenseDescription').value = '';
    $('expenseError').textContent = '';
    $('expenseError').classList.remove('danger-hint');
    if (!categories.length) {
      $('expenseError').textContent = 'Adicione uma categoria planejada nas configurações antes de registrar gastos.';
      $('expenseError').classList.add('danger-hint');
      return;
    }
    showDialog('expenseDialog');
  }

  $('monthSelect').addEventListener('change', () => { state.selectedBudgetId = $('monthSelect').value; saveState(); render(); });
  $('firstBudgetButton').addEventListener('click', startBudgetDialog);
  $('newBudgetButton').addEventListener('click', startBudgetDialog);
  $('settingsButton').addEventListener('click', openSettings);
  $('expenseButton').addEventListener('click', openExpenseDialog);
  $('budgetDate').addEventListener('change', updateWorkingDate);
  $('weekRule').addEventListener('change', updateWorkingDate);
  $('salary').addEventListener('change', renderAllocationTable);
  $('addBudgetCategory').addEventListener('click', () => showDialog('categoryDialog'));

  $('allocationTable').addEventListener('input', (event) => {
    const target = event.target;
    const named = workingBudget?.categories.find((item) => item.id === target.dataset.categoryLabel);
    if (named) named.label = target.value;
  });
  $('allocationTable').addEventListener('change', (event) => {
    const target = event.target;
    const category = workingBudget?.categories.find((item) => item.id === target.dataset.amountCategory);
    if (category) { category.weekly[Number(target.dataset.amountWeek)] = Math.max(0, Number(target.value) || 0); renderAllocationTable(); }
    if (target.dataset.weekKind !== undefined && workingBudget) { workingBudget.weeks[Number(target.dataset.weekKind)].kind = target.value; }
  });
  $('allocationTable').addEventListener('click', (event) => {
    const button = event.target.closest('[data-remove-budget-category]');
    if (button && workingBudget) { workingBudget.categories = workingBudget.categories.filter((category) => category.id !== button.dataset.removeBudgetCategory); renderAllocationTable(); }
  });

  $('budgetForm').addEventListener('submit', (event) => {
    event.preventDefault();
    if (!workingBudget) return;
    const startDate = $('budgetDate').value;
    const monthId = startDate.slice(0, 7);
    if (state.budgets.some((item) => item.id === monthId)) { toast('Já existe um orçamento para esse mês.'); return; }
    const categories = workingBudget.categories.map((category) => ({ ...category, label: category.label.trim(), weekly: category.weekly.map((value) => Math.max(0, Number(value) || 0)) }));
    if (categories.some((category) => !category.label)) { toast('Dê um nome para todas as categorias.'); return; }
    const total = allPlan(categories, workingBudget.weeks).reduce((sum, week) => sum + week.total, 0);
    const salary = Number($('salary').value);
    if (!Number.isFinite(salary) || salary <= 0) { toast('Informe o valor do salário recebido.'); return; }
    if (total > salary + 0.005) { toast('A distribuição não pode ultrapassar o salário.'); return; }
    const saved = { id: monthId, startDate, salary, checkingBalance: Number($('checkingBalance').value) || 0, rule: $('weekRule').value, weeks: workingBudget.weeks.map((week) => ({ ...week })), categories: core.categoryTotals(categories, workingBudget.weeks), expenses: [] };
    state.budgets.push(saved);
    state.selectedBudgetId = saved.id;
    saveState();
    closeDialog('budgetDialog');
    workingBudget = null;
    render();
    toast('Orçamento iniciado. Seu plano ficou salvo neste navegador.');
  });

  $('settingsForm').addEventListener('submit', (event) => {
    event.preventDefault();
    const categories = state.preferences.categories.map((category) => ({
      ...category,
      label: document.querySelector(`[data-default-label="${CSS.escape(category.id)}"]`)?.value.trim() || category.label,
      defaultAmount: Math.max(0, Number(document.querySelector(`[data-default-amount="${CSS.escape(category.id)}"]`)?.value) || 0),
      freeSpending: Boolean(document.querySelector(`[data-default-free="${CSS.escape(category.id)}"]`)?.checked),
    })).filter((category) => category.label);
    if (!categories.some((category) => category.freeSpending)) { toast('Mantenha pelo menos uma categoria de gastos livres.'); return; }
    state.preferences = { weekRule: $('defaultRule').value, categories };
    saveState(); closeDialog('settingsDialog'); toast('Preferências salvas para os próximos meses.');
  });
  $('addDefaultCategory').addEventListener('click', () => {
    state.preferences.categories.push({ id: id(), label: 'Nova categoria', defaultAmount: 0, freeSpending: false });
    renderSettingsCategories();
  });
  $('settingsCategoryRows').addEventListener('click', (event) => {
    const button = event.target.closest('[data-delete-default]');
    if (button) { state.preferences.categories = state.preferences.categories.filter((category) => category.id !== button.dataset.deleteDefault); renderSettingsCategories(); }
  });

  $('categoryForm').addEventListener('submit', (event) => {
    event.preventDefault();
    if (!workingBudget) return;
    const label = $('newCategoryName').value.trim();
    if (!label) return;
    const category = { id: id(), label, freeSpending: false, weekly: Array(workingBudget.weeks.length).fill(0) };
    workingBudget.categories.push(category);
    if ($('saveAsDefault').checked) { state.preferences.categories.push({ id: category.id, label, defaultAmount: 0, freeSpending: false }); saveState(); }
    $('newCategoryName').value = ''; $('saveAsDefault').checked = false;
    closeDialog('categoryDialog'); renderAllocationTable();
  });

  $('expenseForm').addEventListener('submit', (event) => {
    event.preventDefault();
    const item = budget();
    const amount = Number($('expenseAmount').value);
    const categoryId = $('expenseCategory').value;
    if (!item || !categoryId || !Number.isFinite(amount) || amount <= 0) return;
    if (!item.categories.some((category) => category.id === categoryId && !category.freeSpending)) { $('expenseError').textContent = 'Escolha uma categoria planejada.'; return; }
    item.expenses ||= [];
    item.expenses.push({ id: id(), categoryId, amount, date: $('expenseDate').value, description: $('expenseDescription').value.trim() });
    saveState(); closeDialog('expenseDialog'); render(); toast('Gasto registrado.');
  });
  $('expenseList').addEventListener('click', (event) => {
    const button = event.target.closest('[data-expense-id]');
    if (!button) return;
    const item = budget();
    item.expenses = item.expenses.filter((expense) => expense.id !== button.dataset.expenseId);
    saveState(); render(); toast('Lançamento removido.');
  });

  $('exportButton').addEventListener('click', () => {
    const blob = new Blob([JSON.stringify(state, null, 2)], { type: 'application/json' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = `meu-orcamento-${core.todayKey()}.json`;
    link.click();
    URL.revokeObjectURL(link.href);
    toast('Cópia dos dados baixada.');
  });
  document.querySelectorAll('[data-close]').forEach((button) => button.addEventListener('click', () => closeDialog(button.dataset.close)));
  document.querySelectorAll('dialog').forEach((dialog) => dialog.addEventListener('click', (event) => { if (event.target === dialog) dialog.close(); }));
  render();
})();
