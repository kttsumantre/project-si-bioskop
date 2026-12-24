package com.bioskop.bioskop_app.controller;

public abstract class PageController<S extends ShellController> {
    protected S shell;

    void attach(S shell) {
        this.shell = shell;
        Ui.guard(this::onShow);
    }
    protected abstract void onShow();
}
