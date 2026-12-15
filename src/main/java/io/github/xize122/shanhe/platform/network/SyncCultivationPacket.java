package io.github.xize122.shanhe.platform.network;

import io.github.xize122.shanhe.client.ClientCultivationCache;
import io.github.xize122.shanhe.rules.qi.CultivationSnapshot;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SyncCultivationPacket(CultivationSnapshot snapshot) {
    public static void encode(SyncCultivationPacket pkt, FriendlyByteBuf buf) {
        CultivationSnapshot s = pkt.snapshot;
        buf.writeVarInt(s.realmIndex());
        buf.writeVarInt(s.trueYuan());
        buf.writeVarInt(s.progressRemainder());
        buf.writeVarInt(s.personalQi());
        buf.writeVarInt(s.inductionResidualQi());
        buf.writeBoolean(s.hasCompletedInduction());
        buf.writeBoolean(s.meditating());
        buf.writeVarInt(s.settleTickAccumulator());
        buf.writeBoolean(s.foundationPillConsumed());
        buf.writeVarInt(s.breakthroughCooldownRounds());
        buf.writeVarInt(s.spiritRootCount());
        buf.writeVarInt(s.demonicDebt());
    }

    public static SyncCultivationPacket decode(FriendlyByteBuf buf) {
        return new SyncCultivationPacket(new CultivationSnapshot(
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt()
        ));
    }

    public static void handle(SyncCultivationPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                ClientCultivationCache.update(pkt.snapshot);
            }
        });
        ctx.setPacketHandled(true);
    }
}
