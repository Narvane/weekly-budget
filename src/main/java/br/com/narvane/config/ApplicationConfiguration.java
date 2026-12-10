package br.com.narvane.config;

import java.time.Clock;

import br.com.narvane.adapters.input.controller.CreateBudgetController;
import br.com.narvane.adapters.input.controller.DeleteBudgetController;
import br.com.narvane.adapters.input.controller.ChangeBudgetStageController;
import br.com.narvane.adapters.input.controller.BudgetPlanningController;
import br.com.narvane.adapters.input.controller.ListBudgetsController;
import br.com.narvane.adapters.input.controller.OpenBudgetController;
import br.com.narvane.adapters.input.controller.CategoryTemplateController;
import br.com.narvane.adapters.input.controller.BudgetMonitoringController;
import br.com.narvane.adapters.input.controller.BalanceUpdateController;
import br.com.narvane.adapters.input.controller.ExpenseController;
import br.com.narvane.adapters.input.view.flow.CreateBudgetFlow;
import br.com.narvane.adapters.input.view.flow.DeleteBudgetFlow;
import br.com.narvane.adapters.input.view.flow.ListBudgetsFlow;
import br.com.narvane.adapters.input.view.flow.OpenBudgetFlow;
import br.com.narvane.adapters.input.view.flow.ChangeBudgetStageFlow;
import br.com.narvane.adapters.input.view.flow.BudgetPlanningFlow;
import br.com.narvane.adapters.input.view.flow.CategoryTemplateFlow;
import br.com.narvane.adapters.input.view.flow.BudgetMonitoringFlow;
import br.com.narvane.adapters.input.view.flow.BalanceUpdateFlow;
import br.com.narvane.adapters.input.view.flow.ExpenseFlow;
import br.com.narvane.adapters.output.presenter.CreateBudgetPresenter;
import br.com.narvane.adapters.output.presenter.DeleteBudgetPresenter;
import br.com.narvane.adapters.output.presenter.ChangeBudgetStagePresenter;
import br.com.narvane.adapters.output.presenter.BudgetPlanningPresenter;
import br.com.narvane.adapters.output.presenter.ListBudgetsPresenter;
import br.com.narvane.adapters.output.presenter.OpenBudgetPresenter;
import br.com.narvane.adapters.output.presenter.CategoryTemplatePresenter;
import br.com.narvane.adapters.output.presenter.BudgetMonitoringPresenter;
import br.com.narvane.adapters.output.presenter.BalanceUpdatePresenter;
import br.com.narvane.adapters.output.presenter.ExpensePresenter;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.AccountBalanceStore;
import br.com.narvane.application.port.output.BudgetCategoryStore;
import br.com.narvane.application.port.output.CategoryTemplateStore;
import br.com.narvane.application.port.output.CurrentAccountAllocationStore;
import br.com.narvane.application.port.output.ExpenseStore;
import br.com.narvane.application.port.output.BudgetWeekStore;
import br.com.narvane.application.port.output.WeeklyAllocationStore;
import br.com.narvane.application.usecase.CreateBudgetUseCase;
import br.com.narvane.application.usecase.DeleteBudgetUseCase;
import br.com.narvane.application.usecase.ChangeBudgetStageUseCase;
import br.com.narvane.application.usecase.BudgetPlanningUseCase;
import br.com.narvane.application.usecase.ListBudgetsUseCase;
import br.com.narvane.application.usecase.OpenBudgetUseCase;
import br.com.narvane.application.usecase.CategoryTemplateUseCase;
import br.com.narvane.application.usecase.BudgetMonitoringUseCase;
import br.com.narvane.application.usecase.BalanceUpdateUseCase;
import br.com.narvane.application.usecase.ExpenseUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class ApplicationConfiguration {
    @Bean
    Clock applicationClock() {
        return Clock.systemDefaultZone();
    }

    @Bean @Scope("prototype")
    CreateBudgetFlow createBudgetFlow(BudgetStore store, Clock clock) {
        var presenter = new CreateBudgetPresenter();
        var useCase = new CreateBudgetUseCase(store, presenter, clock);
        return new CreateBudgetFlow(new CreateBudgetController(useCase), presenter);
    }

    @Bean @Scope("prototype")
    DeleteBudgetFlow deleteBudgetFlow(BudgetStore store) {
        var presenter = new DeleteBudgetPresenter();
        return new DeleteBudgetFlow(new DeleteBudgetController(new DeleteBudgetUseCase(store, presenter)), presenter);
    }

    @Bean @Scope("prototype")
    ListBudgetsFlow listBudgetsFlow(BudgetStore store) {
        var presenter = new ListBudgetsPresenter();
        var useCase = new ListBudgetsUseCase(store, presenter);
        return new ListBudgetsFlow(new ListBudgetsController(useCase), presenter);
    }

    @Bean @Scope("prototype")
    OpenBudgetFlow openBudgetFlow(BudgetStore store) {
        var presenter = new OpenBudgetPresenter();
        return new OpenBudgetFlow(new OpenBudgetController(new OpenBudgetUseCase(store, presenter)), presenter);
    }

    @Bean @Scope("prototype")
    ChangeBudgetStageFlow changeBudgetStageFlow(BudgetStore store) {
        var presenter = new ChangeBudgetStagePresenter();
        return new ChangeBudgetStageFlow(new ChangeBudgetStageController(
                new ChangeBudgetStageUseCase(store, presenter)), presenter);
    }

    @Bean @Scope("prototype")
    BudgetPlanningFlow budgetPlanningFlow(BudgetStore budgets, BudgetCategoryStore categories,
                                         BudgetWeekStore weeks, WeeklyAllocationStore allocations,
                                         CurrentAccountAllocationStore currentAccountAllocations,
                                         CategoryTemplateStore templates) {
        var presenter = new BudgetPlanningPresenter();
        var useCase = new BudgetPlanningUseCase(budgets, categories, weeks, allocations,
                currentAccountAllocations, templates, presenter);
        return new BudgetPlanningFlow(new BudgetPlanningController(useCase), presenter);
    }

    @Bean @Scope("prototype")
    CategoryTemplateFlow categoryTemplateFlow(CategoryTemplateStore templates) {
        var presenter = new CategoryTemplatePresenter();
        var useCase = new CategoryTemplateUseCase(templates, presenter);
        return new CategoryTemplateFlow(new CategoryTemplateController(useCase), presenter);
    }

    @Bean @Scope("prototype")
    BudgetMonitoringFlow budgetMonitoringFlow(BudgetStore budgets, BudgetCategoryStore categories,
                                              BudgetWeekStore weeks, WeeklyAllocationStore allocations,
                                              CurrentAccountAllocationStore currentAccountAllocations,
                                              ExpenseStore expenses, AccountBalanceStore balances) {
        var presenter = new BudgetMonitoringPresenter();
        var useCase = new BudgetMonitoringUseCase(budgets, categories, weeks, allocations,
                currentAccountAllocations, expenses, balances, presenter);
        return new BudgetMonitoringFlow(new BudgetMonitoringController(useCase), presenter);
    }

    @Bean @Scope("prototype")
    BalanceUpdateFlow balanceUpdateFlow(BudgetStore budgets, AccountBalanceStore balances, Clock clock) {
        var presenter = new BalanceUpdatePresenter();
        var useCase = new BalanceUpdateUseCase(budgets, balances, presenter, clock);
        return new BalanceUpdateFlow(new BalanceUpdateController(useCase), presenter);
    }

    @Bean @Scope("prototype")
    ExpenseFlow expenseFlow(BudgetStore budgets, BudgetCategoryStore categories, ExpenseStore expenses) {
        var presenter = new ExpensePresenter();
        var useCase = new ExpenseUseCase(budgets, categories, expenses, presenter);
        return new ExpenseFlow(new ExpenseController(useCase), presenter);
    }

}
