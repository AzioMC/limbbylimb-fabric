package fr.limbbylimb.network;

import fr.limbbylimb.LimbByLimb;
import fr.limbbylimb.limb.Limb;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server -> client: the limbs a player (or a mob) is missing ({@link Limb#toMask}, 0 when whole), and whether those
 * newly missing were torn off just now ({@code torn}: the clients show the tear) rather than only synced.
 * Sent to that player and to the others who may see them, on each change, when another player starts
 * tracking them, when they join or respawn, and (whole) when a mob leaves its world ({@code server.EntityLimbs}).
 * Bodies are named by UUID, which outlives the entity: respawning or changing dimension makes a new entity
 * on the client.
 */
public record LimbStatePayload(UUID player, int missingMask, boolean torn)
        implements ModPayload
        , CustomPacketPayload
{

    public static final Identifier ID = LimbByLimb.id("limb_state");

    public LimbStatePayload(UUID player, Set<Limb> missing, boolean torn) {
        this(player, Limb.toMask(missing), torn);
    }

    public EnumSet<Limb> missing() {
        return Limb.fromMask(missingMask);
    }

    @Override
    public Identifier payloadId() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeUUID(player);
        buf.writeByte(missingMask);
        buf.writeBoolean(torn);
    }

    public static LimbStatePayload read(FriendlyByteBuf buf) {
        return new LimbStatePayload(buf.readUUID(), buf.readUnsignedByte(), buf.readBoolean());
    }

    public static final Type<LimbStatePayload> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, LimbStatePayload> STREAM_CODEC =
            CustomPacketPayload.codec(LimbStatePayload::write, LimbStatePayload::read);

    @Override
    public Type<LimbStatePayload> type() {
        return TYPE;
    }
}
