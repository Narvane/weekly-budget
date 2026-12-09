package br.com.narvane.adapters.input.controller;

import br.com.narvane.application.port.input.ListBudgetsInputPort;

public class ListBudgetsController {
    private final ListBudgetsInputPort input;
    public ListBudgetsController(ListBudgetsInputPort input) { this.input = input; }
    public void list() { input.list(); }
}
