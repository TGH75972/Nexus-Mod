package com.mod.nexus.handler;
import com.mod.nexus.networking.NexusNetworking;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import java.util.HashMap;
import java.util.Map;

public class NexusSenseHandler{
public static final Map<BlockPos, Integer> HIGHLIGHTED_BLOCKS =new HashMap<>();
public static long scanStartTime = 0;
public static long lastScanTime = 0;
public static BlockPos scanOrigin = null;
public static final int SCAN_DURATION = 5000;
public static final int COOLDOWN_DURATION = 5000;
public static final int SCAN_RADIUS = 10;
public static boolean isActive = false;
public static void triggerScan(MinecraftClient client){
if(client.player == null || client.world == null)
return;
long currentTime = System.currentTimeMillis();
if(currentTime - lastScanTime < COOLDOWN_DURATION)
return;
lastScanTime = currentTime;
scanStartTime = currentTime;
scanOrigin = client.player.getBlockPos();
isActive = true;
HIGHLIGHTED_BLOCKS.clear();
client.player.playSound(SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL,1.0f,1.2f);
BlockPos.Mutable mutable = new BlockPos.Mutable();
int minY = client.world.getBottomY();
int maxY = client.world.getTopY();

for(int x = -SCAN_RADIUS; x <= SCAN_RADIUS; x++){
for(int y = -SCAN_RADIUS; y <= SCAN_RADIUS; y++){
for(int z = -SCAN_RADIUS; z <= SCAN_RADIUS; z++){
int px = scanOrigin.getX() + x;
int py = scanOrigin.getY() + y;
int pz = scanOrigin.getZ() + z;
if(py < minY || py >= maxY){
continue;
 }
int chunkX = px >> 4;
int chunkZ = pz >> 4;
if(!client.world.getChunkManager().isChunkLoaded(chunkX, chunkZ)){
continue;
  } 

try{
mutable.set(px, py, pz);
Block block=client.world.getBlockState(mutable).getBlock();
String name=block.getTranslationKey().toLowerCase();
if(name.contains("chest")|| name.contains("barrel")|| name.contains("shulker")|| name.contains("ore")|| name.contains("debris")){
HIGHLIGHTED_BLOCKS.put(mutable.toImmutable(),(name.contains("ore")|| name.contains("debris"))? 0x00FFFF: 0xFFD700);
 }
  } 
catch(Exception ignored){
   }
 }
   }
}
NexusNetworking.sendSensePacket();
}
public static void clientTick(MinecraftClient client){
if(!isActive)
return;
long elapsed=System.currentTimeMillis()-scanStartTime;
if(elapsed > SCAN_DURATION){
isActive = false;
HIGHLIGHTED_BLOCKS.clear();
  }
 }
}