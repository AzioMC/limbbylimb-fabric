package fr.limbbylimb.client.render;

import net.minecraft.client.Minecraft;

/** The frame's partial tick (of the game's time, frozen while paused), as each version asks for it. */
public final class ClientTime {

    private ClientTime() {}

    public static float partialTick() {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }
}
