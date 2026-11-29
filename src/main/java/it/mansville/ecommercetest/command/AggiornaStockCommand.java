package it.mansville.ecommercetest.command;

import jakarta.validation.constraints.NotNull;

public record AggiornaStockCommand(
        @NotNull
        Integer variazione
) {}