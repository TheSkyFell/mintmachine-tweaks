package com.alrex.parcool.api.client.gui;

public record StaminaDisplayContext(double value, double maxValue, boolean exhausted, boolean infinite,
        boolean justFilled) {
}
