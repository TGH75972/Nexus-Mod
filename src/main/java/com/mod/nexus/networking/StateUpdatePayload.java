package com.mod.nexus.networking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StateUpdatePayload(int stateId) implements CustomPayload{
public static final Id<StateUpdatePayload> ID = new Id<>(Identifier.of("nexus", "state_update"));
public static final PacketCodec<RegistryByteBuf, StateUpdatePayload> CODEC = PacketCodec.tuple(PacketCodecs.INTEGER, StateUpdatePayload::stateId,StateUpdatePayload::new);
@Override public Id<? extends CustomPayload> getId(){
return ID; 
 }
}