package com.mod.nexus.networking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import java.util.UUID;
public record StatePayload(UUID playerId, int stateId) implements CustomPayload{
public static final Id<StatePayload> ID = new Id<>(Identifier.of("nexus", "state_sync"));
public static final PacketCodec<RegistryByteBuf, StatePayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, StatePayload::playerId,PacketCodecs.INTEGER, StatePayload::stateId,StatePayload::new);
@Override public Id<? extends CustomPayload> getId(){
return ID; 
  }
}