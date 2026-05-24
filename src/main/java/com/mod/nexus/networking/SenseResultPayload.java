package com.mod.nexus.networking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import java.util.HashMap;
import java.util.Map;
public record SenseResultPayload(Map<BlockPos, Integer> blocks, BlockPos origin) implements CustomPayload{
public static final Id<SenseResultPayload> ID = new Id<>(Identifier.of("nexus", "sense_result"));
public static final PacketCodec<RegistryByteBuf, SenseResultPayload> CODEC = PacketCodec.tuple(PacketCodecs.map(HashMap::new, BlockPos.PACKET_CODEC, PacketCodecs.INTEGER), SenseResultPayload::blocks,BlockPos.PACKET_CODEC, SenseResultPayload::origin,SenseResultPayload::new);
@Override public Id<? extends CustomPayload> getId(){
return ID; 
 }
}