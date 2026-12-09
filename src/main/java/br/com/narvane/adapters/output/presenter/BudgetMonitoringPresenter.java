package br.com.narvane.adapters.output.presenter;

import java.util.UUID;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort;

public class BudgetMonitoringPresenter implements BudgetMonitoringOutputPort {
    private MonitoringView state;
    private String errorMessage;
    @Override public void present(MonitoringView view) { state = view; errorMessage = null; }
    @Override public void presentFailure(UUID budgetId, String message) { state = null; errorMessage = message; }
    public MonitoringView state() { return state; }
    public String errorMessage() { return errorMessage; }
}
