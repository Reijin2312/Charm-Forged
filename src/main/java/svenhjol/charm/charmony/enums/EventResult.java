package svenhjol.charm.charmony.enums;

import net.minecraft.world.InteractionResult;

public enum EventResult {
    NONE,
    PASS,
    CANCEL,
    SUCCESS,
    CONSUME;

    public InteractionResult asInteractionResult() {
        return asInteractionResult(false);
    }

    public InteractionResult asInteractionResult(boolean isClient) {
        return switch (this) {
            case CONSUME -> InteractionResult.CONSUME;
            case CANCEL -> InteractionResult.FAIL;
            case SUCCESS -> (isClient ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            case NONE, PASS -> InteractionResult.PASS;
        };
    }

    public InteractionResult asItemInteractionResult(boolean isClient) {
        return switch (this) {
            case CONSUME -> InteractionResult.CONSUME;
            case CANCEL -> InteractionResult.FAIL;
            case SUCCESS -> (isClient ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            case NONE, PASS -> InteractionResult.TRY_WITH_EMPTY_HAND;
        };
    }

    public InteractionResult asItemInteractionResult() {
        return switch (this) {
            case CONSUME -> InteractionResult.CONSUME;
            case CANCEL -> InteractionResult.FAIL;
            case SUCCESS -> InteractionResult.SUCCESS;
            case NONE, PASS -> InteractionResult.TRY_WITH_EMPTY_HAND;
        };
    }
}
