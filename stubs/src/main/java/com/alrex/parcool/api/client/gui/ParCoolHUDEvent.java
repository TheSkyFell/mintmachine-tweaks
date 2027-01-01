package com.alrex.parcool.api.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class ParCoolHUDEvent extends Event {
    public static class Render extends ParCoolHUDEvent {
        public Render(GuiGraphics graphics, float partialTick) {
            throw new AssertionError("stub");
        }

        public GuiGraphics getGraphics() {
            throw new AssertionError("stub");
        }

        public float getPartialTick() {
            throw new AssertionError("stub");
        }

        public static class Stamina extends Render {
            public Stamina(GuiGraphics graphics, float partialTick, StaminaDisplayContext currentContext,
                    StaminaDisplayContext oldContext) {
                super(graphics, partialTick);
            }

            public StaminaDisplayContext getCurrentContext() {
                throw new AssertionError("stub");
            }

            public StaminaDisplayContext getOldContext() {
                throw new AssertionError("stub");
            }

            public static class Pre extends Stamina implements ICancellableEvent {
                public Pre(GuiGraphics graphics, float partialTick, StaminaDisplayContext currentContext,
                        StaminaDisplayContext oldContext) {
                    super(graphics, partialTick, currentContext, oldContext);
                }
            }
        }
    }

    public static class Update extends ParCoolHUDEvent {
        public static class StatusIndicatorValue extends Update {
            public float getStatusValue() {
                throw new AssertionError("stub");
            }

            public boolean shouldShowIndicator() {
                throw new AssertionError("stub");
            }
        }
    }
}
