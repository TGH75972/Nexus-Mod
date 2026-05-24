package com.mod.nexus.networking;
import com.mod.nexus.handler.NexusSenseHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
public static final Map<UUID, Boolean> TRAILING_PLAYERS = new ConcurrentHashMap<>();
public static final Map<UUID, Vec3d> LAST_CRUMB_POS = new ConcurrentHashMap<>();
private static int getPlayerColor(UUID uuid){
int hash = uuid.hashCode();
int r = (hash & 0xFF0000) >> 16;
int g = (hash & 0x00FF00) >> 8;
int b = 255;
return (r << 16) | (g << 8) | b;
}
public static void registerCommon(){
PayloadTypeRegistry.playC2S().register(SensePayload.ID, SensePayload.CODEC);
PayloadTypeRegistry.playC2S().register(BreadcrumbTogglePayload.ID, BreadcrumbTogglePayload.CODEC);
PayloadTypeRegistry.playS2C().register(BreadcrumbDropPayload.ID, BreadcrumbDropPayload.CODEC);
PayloadTypeRegistry.playS2C().register(SenseResultPayload.ID, SenseResultPayload.CODEC);
ServerPlayNetworking.registerGlobalReceiver(BreadcrumbTogglePayload.ID, (payload, context)->{
ServerPlayerEntity player = context.player();
TRAILING_PLAYERS.put(player.getUuid(), payload.enabled());
});
ServerPlayNetworking.registerGlobalReceiver(SensePayload.ID, (payload, context)->{
ServerPlayerEntity player = context.player();
player.getServer().execute(()->{
ServerWorld world = player.getServerWorld();
RegistryKey<World> worldKey = world.getRegistryKey();
BlockPos origin = player.getBlockPos();
Map<BlockPos, Integer> foundBlocks = new HashMap<>();
List<Integer> foundEntities = new ArrayList<>();
for(Entity entity : world.getOtherEntities(player, new Box(origin).expand(NexusSenseHandler.SCAN_RADIUS))){
if(entity instanceof LivingEntity){
entity.setGlowing(true);
UUID uuid = entity.getUuid();
ENTITY_WORLD_MAP.put(uuid, worldKey);
GLOW_TIMERS.put(uuid, 100);
foundEntities.add(entity.getId());
 }
}
BlockPos.Mutable mutable = new BlockPos.Mutable();
int radius = NexusSenseHandler.SCAN_RADIUS;
for(int x = -radius; x <= radius; x++){
for(int y = -radius; y <= radius; y++){
for(int z = -radius; z <= radius; z++){
mutable.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
if(world.isOutOfHeightLimit(mutable.getY()))
continue;
net.minecraft.block.Block block = world.getBlockState(mutable).getBlock();
String name = block.getTranslationKey().toLowerCase();
if(name.contains("chest") || name.contains("barrel") || name.contains("shulker") || name.contains("ore") || name.contains("debris")){
foundBlocks.put(mutable.toImmutable(), (name.contains("ore") || name.contains("debris")) ? 0x00FFFF : 0xFFD700);
 }
   }
 }
    }
ServerPlayNetworking.send(player, new SenseResultPayload(origin, foundBlocks, foundEntities));
  });
});
ServerTickEvents.END_SERVER_TICK.register(server->{
if(!GLOW_TIMERS.isEmpty()){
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
   }
for(ServerPlayerEntity player : server.getPlayerManager().getPlayerList()){
if(TRAILING_PLAYERS.getOrDefault(player.getUuid(), false)){
Vec3d currentPos = player.getPos();
Vec3d lastPos = LAST_CRUMB_POS.get(player.getUuid());
if(lastPos == null || currentPos.distanceTo(lastPos) > 2.0){
Vec3d crumbPos = currentPos.add(0, 0.1, 0);
LAST_CRUMB_POS.put(player.getUuid(), currentPos);
int color = getPlayerColor(player.getUuid());
BreadcrumbDropPayload dropPayload = new BreadcrumbDropPayload(crumbPos, color);
for(ServerPlayerEntity trackingPlayer : player.getServerWorld().getPlayers()){
ServerPlayNetworking.send(trackingPlayer, dropPayload);
  }
}
   }
 }
  });
 }
public static void registerClient(){
ClientPlayNetworking.registerGlobalReceiver(SenseResultPayload.ID, (payload, context)->{
context.client().execute(()->{
NexusSenseHandler.receiveSenseResults(payload);
  });
 });
}
public static void sendSensePacket(){
ClientPlayNetworking.send(new SensePayload());
}
 }