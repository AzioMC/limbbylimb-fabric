package fr.limbbylimb.platform.fabric;

import fr.limbbylimb.network.BlowPayload;
import fr.limbbylimb.network.BlowSeenPayload;
import fr.limbbylimb.network.GrabActionPayload;
import fr.limbbylimb.network.GrabStatePayload;
import fr.limbbylimb.network.LimbStatePayload;
import fr.limbbylimb.network.ModNetwork;
import fr.limbbylimb.network.ModPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * The mod's packets on Fabric. A server or client without the mod never gets one ({@code canSend}).
 * Handlers run on the game thread: since 1.20.5 Fabric API calls them there, before that they are
 * handed over to it. The client -> server ones are received here; the server -> client ones are
 * registered here, and received by {@link LimbByLimbFabricClient}.
 */
final class FabricNetwork {

    private FabricNetwork() {}

    static void register() {
        toServer(GrabActionPayload.TYPE, GrabActionPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(LimbStatePayload.TYPE, LimbStatePayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(GrabStatePayload.TYPE, GrabStatePayload.STREAM_CODEC);
        toServer(BlowPayload.TYPE, BlowPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(BlowSeenPayload.TYPE, BlowSeenPayload.STREAM_CODEC);
        ModNetwork.setTransport(new Transport());
    }

    private static <T extends CustomPacketPayload> void toServer(CustomPacketPayload.Type<T> type,
                                                                 StreamCodec<RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.playC2S().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> ModNetwork.handle(context.player(), (ModPayload) payload));
    }

    private static final class Transport implements ModNetwork.Transport {

        /** Any server -> client payload of the mod tells whether the client has it. */
        @Override
        public boolean hasMod(ServerPlayer player) {
            return ServerPlayNetworking.canSend(player, LimbStatePayload.TYPE);
        }

        @Override
        public void send(ServerPlayer player, ModPayload payload) {
            ServerPlayNetworking.send(player, (CustomPacketPayload) payload);
        }
    }
}
