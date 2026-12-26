package fr.limbbylimb.platform.fabric;

import fr.limbbylimb.ModContent;
import fr.limbbylimb.client.ClientEvents;
import fr.limbbylimb.client.KeyBindings;
import fr.limbbylimb.client.LimbByLimbClient;
import fr.limbbylimb.network.GrabActionPayload;
import fr.limbbylimb.network.BlowSeenPayload;
import fr.limbbylimb.network.GrabStatePayload;
import fr.limbbylimb.network.LimbStatePayload;
import fr.limbbylimb.network.ModNetwork;
import fr.limbbylimb.network.ModPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import fr.limbbylimb.client.gore.mc26.SeveredLimbRenderer;
import net.minecraft.client.KeyMapping;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Fabric, physical client only: key bindings, sending and receiving packets, and the client events, handed to {@link ClientEvents}. */
public final class LimbByLimbFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyMapping.Category.register(KeyBindings.CATEGORY.id());
        for (KeyMapping key : KeyBindings.ALL) KeyBindingHelper.registerKeyBinding(key);
        ModNetwork.setClientTransport(new ClientTransport());
        EntityRendererRegistry.register(ModContent.severedLimb(), SeveredLimbRenderer::new);
        receive(LimbStatePayload.TYPE);
        receive(GrabStatePayload.TYPE);
        receive(BlowSeenPayload.TYPE);
        LimbByLimbClient.init();

        ClientTickEvents.START_CLIENT_TICK.register(client -> ClientEvents.onClientTickStart());
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientEvents.onClientTickEnd());
        // Since 26.1 the world's rendering is hooked by a common mixin (mc26.LevelRendererMixin), not here.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientEvents.onLoggingOut());
    }

    private static <T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> ModNetwork.handle((ModPayload) payload));
    }

    private static final class ClientTransport implements ModNetwork.ClientTransport {

        /** Any client -> server payload of the mod tells whether the server has it. */
        @Override
        public boolean serverHasMod() {
            return ClientPlayNetworking.canSend(GrabActionPayload.TYPE);
        }

        @Override
        public void send(ModPayload payload) {
            ClientPlayNetworking.send((CustomPacketPayload) payload);
        }
    }
}
