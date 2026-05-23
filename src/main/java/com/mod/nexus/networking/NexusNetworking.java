package com.mod.nexus.networking;
import com.mod.nexus.handler.NexusSenseHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
public class NexusNetworking{
public record SensePayload() implements CustomPayload{
public static final Id<SensePayload> ID = new Id<>(Identifier.of("nexus", "sense"));
public static final PacketCodec<RegistryByteBuf, SensePayload> CODEC = PacketCodec.unit(new SensePayload());
@Override
public Id<? extends CustomPayload> getId(){
return ID; 
}
  }
private static final Map<UUID, RegistryKey<World>> ENTITY_WORLD_MAP = new ConcurrentHashMap<>();
private static final Map<UUID, Integer> GLOW_TIMERS = new ConcurrentHashMap<>();
public static void register(){
PayloadTypeRegistry.playC2S().register(SensePayload.ID, SensePayload.CODEC);
ServerPlayNetworking.registerGlobalReceiver(SensePayload.ID, (payload, context)->{
ServerPlayerEntity player = context.player();
player.getServer().execute(()->{
ServerWorld world = player.getServerWorld();
RegistryKey<World> worldKey = world.getRegistryKey();
for(Entity entity : world.getOtherEntities(player, new Box(player.getBlockPos()).expand(NexusSenseHandler.SCAN_RADIUS))){
if(entity instanceof HostileEntity hostile){
hostile.setGlowing(true);
UUID uuid = hostile.getUuid();
ENTITY_WORLD_MAP.put(uuid, worldKey);
GLOW_TIMERS.put(uuid, 100);
 }
   }
 });
    });
ServerTickEvents.END_SERVER_TICK.register(server->{
if(GLOW_TIMERS.isEmpty())
return;
for(UUID uuid : GLOW_TIMERS.keySet()){
int ticks = GLOW_TIMERS.get(uuid) - 1;
if(ticks <= 0){
RegistryKey<World> worldKey = ENTITY_WORLD_MAP.remove(uuid);
GLOW_TIMERS.remove(uuid);
if(worldKey != null){
ServerWorld world = server.getWorld(worldKey);
if(world != null){
Entity entity = world.getEntity(uuid);
if(entity != null)
entity.setGlowing(false);
  }
 }
  } 
else{
GLOW_TIMERS.put(uuid, ticks);
}
   }
 });
}
public static void sendSensePacket(){
ClientPlayNetworking.send(new SensePayload());
  }
}