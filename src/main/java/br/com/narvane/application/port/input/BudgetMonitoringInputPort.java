package br.com.narvane.application.port.input;

import java.time.LocalDate;
import java.util.UUID;

public interface BudgetMonitoringInputPort { void open(UUID budgetId, LocalDate asOfDate); }
