package com.mod.nexus.networking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public record SenseResultPayload(BlockPos origin, Map<BlockPos, Integer> blocks, List<Integer> entities) implements CustomPayload{
public static final CustomPayload.Id<SenseResultPayload> ID = new CustomPayload.Id<>(Identifier.of("nexus", "sense_result"));
public static final PacketCodec<RegistryByteBuf, SenseResultPayload> CODEC = PacketCodec.of(
(value, buf)->{
buf.writeBlockPos(value.origin());
buf.writeVarInt(value.blocks().size());
for(Map.Entry<BlockPos, Integer> entry : value.blocks().entrySet()){
buf.writeBlockPos(entry.getKey());
buf.writeInt(entry.getValue());
}
buf.writeVarInt(value.entities().size());
for(int entityId : value.entities()){
buf.writeVarInt(entityId);
  }
},
buf->{
BlockPos origin = buf.readBlockPos();
int blockSize = buf.readVarInt();
Map<BlockPos, Integer> blocks = new HashMap<>();
for(int i = 0; i < blockSize; i++){
blocks.put(buf.readBlockPos(), buf.readInt());
}
int entitySize = buf.readVarInt();
List<Integer> entities = new ArrayList<>();
for(int i = 0; i < entitySize; i++){
entities.add(buf.readVarInt());
}
return new SenseResultPayload(origin, blocks, entities);
  }
);
@Override
public CustomPayload.Id<? extends CustomPayload> getId(){
return ID;
   }
}