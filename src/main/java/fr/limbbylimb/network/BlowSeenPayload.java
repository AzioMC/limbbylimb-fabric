package fr.limbbylimb.network;

import fr.limbbylimb.LimbByLimb;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: another player has struck what is left of a body ({@code client.blow.Blows}). */
public record BlowSeenPayload(Struck struck)
        implements ModPayload
        , CustomPacketPayload
{

    public static final Identifier ID = LimbByLimb.id("blow_seen");

    @Override
    public Identifier payloadId() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        struck.write(buf);
    }

    public static BlowSeenPayload read(FriendlyByteBuf buf) {
        return new BlowSeenPayload(Struck.read(buf));
    }

    public static final Type<BlowSeenPayload> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, BlowSeenPayload> STREAM_CODEC =
            CustomPacketPayload.codec(BlowSeenPayload::write, BlowSeenPayload::read);

    @Override
    public Type<BlowSeenPayload> type() {
        return TYPE;
    }
}
