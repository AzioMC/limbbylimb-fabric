package fr.limbbylimb.network;

import fr.limbbylimb.LimbByLimb;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: the player has struck what is left of a body; the server checks it ({@code server.Blows}). */
public record BlowPayload(Struck struck)
        implements ModPayload
        , CustomPacketPayload
{

    public static final Identifier ID = LimbByLimb.id("blow");

    @Override
    public Identifier payloadId() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        struck.write(buf);
    }

    public static BlowPayload read(FriendlyByteBuf buf) {
        return new BlowPayload(Struck.read(buf));
    }

    public static final Type<BlowPayload> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BlowPayload> STREAM_CODEC =
            CustomPacketPayload.codec(BlowPayload::write, BlowPayload::read);

    @Override
    public Type<BlowPayload> type() {
        return TYPE;
    }
}
