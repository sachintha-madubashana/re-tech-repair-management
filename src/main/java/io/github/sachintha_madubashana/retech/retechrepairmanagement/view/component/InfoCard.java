package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

public interface InfoCard {
    LayoutType getLayout();
    void configureLayout();

    enum LayoutType {
        LARGE,
        COMPACT
    }
}
