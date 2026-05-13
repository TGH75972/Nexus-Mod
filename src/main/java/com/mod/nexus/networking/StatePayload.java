package com.mod.nexus.networking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
public record StatePayload(int playerId, int stateId) implements CustomPayload{
public static final Id<StatePayload> ID = new Id<>(Identifier.of("nexus", "state"));
public static final PacketCodec<RegistryByteBuf, StatePayload> CODEC = PacketCodec.tuple(PacketCodecs.VAR_INT, StatePayload::playerId,PacketCodecs.VAR_INT, StatePayload::stateId,StatePayload::new);
@Override
public Id<? extends CustomPayload> getId(){
return ID;
 }
}