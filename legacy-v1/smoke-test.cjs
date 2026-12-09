const assert = require('node:assert/strict');
const vm = require('node:vm');
const fs = require('node:fs');
const path = require('node:path');
const { webcrypto } = require('node:crypto');
require('./budget-core.js');
const core = globalThis.BudgetCore;

const grouped = core.generateWeeks('2026-12-03', 'grouped');
const separate = core.generateWeeks('2026-12-03', 'separate');
assert.deepEqual([grouped[0].start, grouped[0].end, grouped[0].days], ['2026-12-03', '2026-12-13', 11]);
assert.deepEqual([separate[0].start, separate[0].end, separate[0].days], ['2026-12-03', '2026-12-06', 4]);
assert.deepEqual([grouped.at(-1).start, grouped.at(-1).end, grouped.at(-1).days], ['2026-12-21', '2026-12-31', 11]);
assert.deepEqual([separate.at(-1).start, separate.at(-1).end, separate.at(-1).days], ['2026-12-28', '2026-12-31', 4]);

for (let year = 2024; year <= 2034; year += 1) {
  for (let month = 0; month < 12; month += 1) {
    const lastDay = new Date(year, month + 1, 0).getDate();
    for (let day = 1; day <= lastDay; day += 1) {
      const start = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
      for (const rule of ['grouped', 'separate']) {
        const weeks = core.generateWeeks(start, rule);
        assert.equal(weeks[0].start, start);
        assert.equal(weeks.at(-1).end, `${year}-${String(month + 1).padStart(2, '0')}-${String(lastDay).padStart(2, '0')}`);
        assert.equal(weeks.reduce((sum, week) => sum + week.days, 0), lastDay - day + 1);
        for (let index = 1; index < weeks.length; index += 1) {
          assert.equal(core.dateKey(core.addDays(core.parseDate(weeks[index - 1].end), 1)), weeks[index].start, `gap/overlap at ${start} (${rule})`);
        }
      }
    }
  }
}

const amounts = core.seedWeeklyAmounts(1234.56, grouped);
assert.equal(amounts.reduce((sum, value) => sum + core.cents(value), 0), core.cents(1234.56));
const planned = core.weekTotals([{ id: 'free', freeSpending: true, weekly: [100, 200, 300] }, { id: 'events', weekly: [50, 50, 50] }], grouped);
assert.deepEqual(planned.map((week) => week.total), [150, 250, 350]);
assert.deepEqual(planned.map((week) => week.free), [100, 200, 300]);
assert.equal(core.expenseTotals([{ date: grouped[0].start, categoryId: 'events', amount: 25 }], grouped[0]), 25);

class MockElement {
  constructor() {
    this.listeners = {};
    this.children = [];
    this.value = '';
    this.checked = false;
    this.hidden = false;
    this.disabled = false;
    this.open = false;
    this.classList = {
      values: new Set(),
      add: (name) => this.classList.values.add(name),
      remove: (name) => this.classList.values.delete(name),
      toggle: (name, force) => force ? this.classList.add(name) : this.classList.remove(name),
    };
  }
  addEventListener(name, callback) { (this.listeners[name] ||= []).push(callback); }
  dispatch(name, target = this) {
    const event = { target, preventDefault() {} };
    (this.listeners[name] || []).forEach((callback) => callback(event));
  }
  replaceChildren(...children) { this.children = children; }
  add(child) { this.children.push(child); }
  showModal() { this.open = true; }
  close() { this.open = false; }
  set innerHTML(value) { this._innerHTML = value; this.onInnerHTML?.(value); }
  get innerHTML() { return this._innerHTML || ''; }
}

class MockOption {
  constructor(text, value) { this.text = text; this.value = value; this.selected = false; }
}

function bootApp(storage) {
  const elements = new Map();
  const controls = new Map();
  const document = {
    getElementById(id) { if (!elements.has(id)) elements.set(id, new MockElement()); return elements.get(id); },
    querySelector(selector) {
      const match = selector.match(/^\[data-default-(label|amount|free)="([^"]+)"\]$/);
      return match ? controls.get(`${match[1]}:${match[2]}`) || null : null;
    },
    querySelectorAll() { return []; },
  };
  document.getElementById('settingsCategoryRows').onInnerHTML = (markup) => {
    controls.clear();
    for (const match of markup.matchAll(/<input data-default-(label|amount|free)="([^"]+)"([^>]*)>/g)) {
      const [, type, categoryId, attributes] = match;
      const control = new MockElement();
      const value = attributes.match(/\bvalue="([^"]*)"/);
      control.value = value ? value[1] : '';
      control.checked = /\bchecked\b/.test(attributes);
      controls.set(`${type}:${categoryId}`, control);
    }
  };
  const context = vm.createContext({
    document,
    localStorage: storage,
    Option: MockOption,
    crypto: webcrypto,
    structuredClone,
    Intl,
    Date,
    Math,
    JSON,
    Number,
    String,
    Boolean,
    Array,
    Map,
    console,
    CSS: { escape: (value) => value },
    setTimeout: () => 1,
    clearTimeout() {},
  });
  context.window = context;
  vm.runInContext(fs.readFileSync(path.join(__dirname, 'budget-core.js'), 'utf8'), context);
  vm.runInContext(fs.readFileSync(path.join(__dirname, 'app.js'), 'utf8'), context);
  return { context, element: (id) => document.getElementById(id), query: (selector) => document.querySelector(selector) };
}

const storageData = new Map();
const storage = { getItem: (key) => storageData.get(key) || null, setItem: (key, value) => storageData.set(key, value) };
const defaults = [
  { id: 'free-spending', label: 'Gastos livres', defaultAmount: 400, freeSpending: true },
  { id: 'cheap-outings', label: 'Saídas baratas', defaultAmount: 200, freeSpending: false },
  { id: 'events', label: 'Eventos', defaultAmount: 300, freeSpending: false },
  { id: 'gifts', label: 'Presentes', defaultAmount: 100, freeSpending: false },
  { id: 'expensive-outings', label: 'Saídas caras', defaultAmount: 250, freeSpending: false },
  { id: 'purchases', label: 'Aquisições', defaultAmount: 150, freeSpending: false },
];
storage.setItem('meu-orcamento-v1', JSON.stringify({ preferences: { weekRule: 'grouped', categories: defaults }, budgets: [], selectedBudgetId: null }));
let app = bootApp(storage);
app.element('firstBudgetButton').dispatch('click');
const firstDate = app.element('budgetDate').value;
app.element('salary').value = '5000';
app.element('checkingBalance').value = '2000';
app.element('budgetForm').dispatch('submit');
let saved = JSON.parse(storage.getItem('meu-orcamento-v1'));
assert.equal(saved.budgets.length, 1, 'a month budget is saved');
assert.equal(saved.budgets[0].rule, 'grouped');
assert.equal(saved.budgets[0].categories.find((category) => category.id === 'free-spending').monthlyAmount, 400);

app = bootApp(storage);
assert.equal(app.element('dashboard').hidden, false, 'saved budget reopens in the dashboard');
assert.ok(app.element('budgetTitle').innerHTML || app.element('budgetTitle').textContent, 'reopened budget displays its month');
app.element('settingsButton').dispatch('click');
app.element('addDefaultCategory').dispatch('click');
const newDefaultId = [...saved.preferences.categories.map((category) => category.id), ...[...app.element('settingsCategoryRows').innerHTML.matchAll(/data-default-label="([^"]+)"/g)].map((match) => match[1])].at(-1);
app.query('[data-default-amount="cheap-outings"]').value = '650';
app.query(`[data-default-label="${newDefaultId}"]`).value = 'Viagens';
app.query(`[data-default-amount="${newDefaultId}"]`).value = '50';
app.element('settingsForm').dispatch('submit');
saved = JSON.parse(storage.getItem('meu-orcamento-v1'));
assert.ok(saved.preferences.categories.some((category) => category.label === 'Viagens'), 'a default category can be created');
assert.equal(saved.preferences.categories.find((category) => category.id === 'cheap-outings').defaultAmount, 650, 'default category values can be updated');
assert.equal(saved.budgets[0].categories.find((category) => category.id === 'cheap-outings').monthlyAmount, 200, 'saved budget keeps its category snapshot');

app = bootApp(storage);
app.element('newBudgetButton').dispatch('click');
app.element('weekRule').value = 'separate';
app.element('weekRule').dispatch('change');
const nextDateObject = core.addDays(core.monthEnd(core.parseDate(firstDate)), 1);
const nextDate = core.dateKey(nextDateObject);
app.element('budgetDate').value = nextDate;
app.element('budgetDate').dispatch('change');
app.element('salary').value = '5000';
app.element('allocationTable').dispatch('change', { dataset: { amountCategory: 'cheap-outings', amountWeek: '0' }, value: '350' });
app.element('allocationTable').dispatch('change', { dataset: { weekKind: '0' }, value: 'strong' });
app.element('addBudgetCategory').dispatch('click');
app.element('newCategoryName').value = 'Férias';
app.element('categoryForm').dispatch('submit');
app.element('budgetForm').dispatch('submit');
saved = JSON.parse(storage.getItem('meu-orcamento-v1'));
assert.equal(saved.budgets.length, 2, 'a separate budget is kept for the next month');
assert.equal(saved.budgets[1].rule, 'separate', 'the selected week rule is saved with the month');
assert.equal(saved.budgets[1].weeks[0].kind, 'strong', 'weekly classifications are saved in the plan');
assert.equal(saved.budgets[0].categories.find((category) => category.id === 'cheap-outings').monthlyAmount, 200, 'existing budget keeps its category snapshot');
assert.ok(saved.budgets[1].categories.find((category) => category.id === 'cheap-outings').monthlyAmount > 350, 'new budget accepts its own weekly category allocation');
assert.equal(saved.budgets[1].categories.find((category) => category.label === 'Viagens').monthlyAmount, 50, 'new budget uses the updated default');
assert.ok(saved.budgets[1].categories.some((category) => category.label === 'Férias'), 'a category can be added to one month');

app = bootApp(storage);
app.element('settingsButton').dispatch('click');
saved = JSON.parse(storage.getItem('meu-orcamento-v1'));
const tripCategoryId = saved.preferences.categories.find((category) => category.label === 'Viagens').id;
app.element('settingsCategoryRows').dispatch('click', { closest: () => ({ dataset: { deleteDefault: tripCategoryId } }) });
app.element('settingsForm').dispatch('submit');
saved = JSON.parse(storage.getItem('meu-orcamento-v1'));
assert.ok(!saved.preferences.categories.some((category) => category.id === tripCategoryId), 'a default category can be deleted');
assert.ok(saved.budgets[1].categories.some((category) => category.id === tripCategoryId), 'deleting a default does not rewrite a saved month');

app = bootApp(storage);
assert.ok(app.element('weeksGrid').innerHTML.includes('Ritmo diário'), 'weekly view shows a daily pace');
assert.ok(app.element('weeksGrid').innerHTML.includes('Conta corrente prevista'), 'weekly view shows the planned checking range');
app.element('expenseButton').dispatch('click');
assert.ok(!app.element('expenseCategory').innerHTML.includes('Gastos livres'), 'free spending is not available for individual entries');
app.element('expenseCategory').value = 'cheap-outings';
app.element('expenseAmount').value = '35.50';
app.element('expenseDate').value = nextDate;
app.element('expenseDescription').value = 'Cinema';
app.element('expenseForm').dispatch('submit');
saved = JSON.parse(storage.getItem('meu-orcamento-v1'));
assert.equal(saved.budgets[1].expenses.length, 1, 'planned spending is saved to its month');
assert.equal(saved.budgets[1].expenses[0].amount, 35.5);
assert.equal(saved.budgets[1].expenses[0].categoryId, 'cheap-outings');
assert.equal(saved.budgets[0].expenses.length, 0, 'monthly expense records stay independent');
assert.ok(app.element('weeksGrid').innerHTML.includes('35,50'), 'expense entry updates the weekly balance');
assert.ok(app.element('categoryList').innerHTML.includes('35,50'), 'expense entry updates its category balance');
console.log('Smoke checks passed: week boundaries, month coverage, allocations, and expense totals.');
console.log('App flow passed: create, reload, independent month snapshots, and expense entry.');
