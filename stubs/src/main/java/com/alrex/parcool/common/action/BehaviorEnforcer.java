package com.alrex.parcool.common.action;

public class BehaviorEnforcer {
    public final Marks noFallFlyingMarks = new Marks();

    public static class Marks {
        public boolean enforce() {
            throw new AssertionError("stub");
        }
    }
}
