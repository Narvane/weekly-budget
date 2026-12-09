(function (root) {
  const DAY_MS = 24 * 60 * 60 * 1000;
  const CENT = 100;

  function parseDate(value) {
    const [year, month, day] = String(value).split('-').map(Number);
    return new Date(year, month - 1, day, 12);
  }

  function dateKey(date) {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
  }

  function addDays(date, count) {
    const result = new Date(date);
    result.setDate(result.getDate() + count);
    return result;
  }

  function daysBetween(start, end) {
    return Math.round((Date.UTC(end.getFullYear(), end.getMonth(), end.getDate()) - Date.UTC(start.getFullYear(), start.getMonth(), start.getDate())) / DAY_MS) + 1;
  }

  function monthEnd(date) {
    return new Date(date.getFullYear(), date.getMonth() + 1, 0, 12);
  }

  function generateWeeks(startValue, rule = 'grouped') {
    const start = typeof startValue === 'string' ? parseDate(startValue) : new Date(startValue);
    const endOfMonth = monthEnd(start);
    const firstSunday = addDays(start, (7 - start.getDay()) % 7);
    const isShortFirstWeek = daysBetween(start, firstSunday) < 7;
    let firstEnd = firstSunday > endOfMonth ? endOfMonth : firstSunday;

    if (rule === 'grouped' && isShortFirstWeek && firstSunday < endOfMonth) {
      firstEnd = addDays(firstSunday, 7);
      if (firstEnd > endOfMonth) firstEnd = endOfMonth;
    }

    const weeks = [{ start: dateKey(start), end: dateKey(firstEnd), days: daysBetween(start, firstEnd) }];
    let cursor = addDays(firstEnd, 1);
    while (cursor <= endOfMonth) {
      const end = addDays(cursor, 6);
      const boundedEnd = end > endOfMonth ? endOfMonth : end;
      weeks.push({ start: dateKey(cursor), end: dateKey(boundedEnd), days: daysBetween(cursor, boundedEnd) });
      cursor = addDays(boundedEnd, 1);
    }

    if (rule === 'grouped' && weeks.length > 1 && weeks[weeks.length - 1].days < 7) {
      const tail = weeks.pop();
      const previous = weeks[weeks.length - 1];
      previous.end = tail.end;
      previous.days += tail.days;
    }
    return weeks.map((week, index) => ({ ...week, index, kind: 'normal' }));
  }

  function money(value) {
    const number = Number(value);
    return Number.isFinite(number) ? number : 0;
  }

  function cents(value) {
    return Math.round(money(value) * CENT);
  }

  function fromCents(value) {
    return value / CENT;
  }

  function seedWeeklyAmounts(monthlyAmount, weeks) {
    const total = cents(monthlyAmount);
    const totalDays = weeks.reduce((sum, week) => sum + week.days, 0);
    let assigned = 0;
    return weeks.map((week, index) => {
      const value = index === weeks.length - 1 ? total - assigned : Math.round(total * week.days / totalDays);
      assigned += value;
      return fromCents(value);
    });
  }

  function categoryTotals(categories, weeks) {
    return categories.map((category) => ({
      ...category,
      monthlyAmount: fromCents(weeks.reduce((sum, week) => sum + cents(category.weekly[week.index] || 0), 0)),
    }));
  }

  function weekTotals(categories, weeks) {
    return weeks.map((week) => ({
      ...week,
      total: fromCents(categories.reduce((sum, category) => sum + cents(category.weekly[week.index] || 0), 0)),
      free: fromCents(categories.filter((category) => category.freeSpending).reduce((sum, category) => sum + cents(category.weekly[week.index] || 0), 0)),
    }));
  }

  function accountRanges(startingBalance, totals) {
    let balance = money(startingBalance);
    return totals.map((week) => {
      const opening = balance;
      balance -= week.free;
      return { opening, closing: balance };
    });
  }

  function todayKey() {
    return dateKey(new Date());
  }

  function currentWeekIndex(weeks, dateValue = todayKey()) {
    return weeks.findIndex((week) => dateValue >= week.start && dateValue <= week.end);
  }

  function expenseTotals(expenses, week, categoryId) {
    return expenses.filter((expense) => expense.date >= week.start && expense.date <= week.end && (!categoryId || expense.categoryId === categoryId))
      .reduce((sum, expense) => sum + cents(expense.amount), 0) / CENT;
  }

  root.BudgetCore = { parseDate, dateKey, addDays, daysBetween, monthEnd, generateWeeks, money, cents, fromCents, seedWeeklyAmounts, categoryTotals, weekTotals, accountRanges, todayKey, currentWeekIndex, expenseTotals };
})(globalThis);
