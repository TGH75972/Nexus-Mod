package com.mod.nexus.handler;
import com.mod.nexus.networking.NexusNetworking;
import com.mod.nexus.networking.SenseResultPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class NexusSenseHandler{
public static final Map<BlockPos, Integer> HIGHLIGHTED_BLOCKS = new HashMap<>();
public static final List<Integer> HIGHLIGHTED_ENTITIES = new ArrayList<>();
public static long scanStartTime = 0;
public static long lastScanTime = 0;
public static BlockPos scanOrigin = null;
public static final int SCAN_DURATION = 5000;
public static final int COOLDOWN_DURATION = 5000;
public static final int SCAN_RADIUS = 10;
public static boolean isActive = false;
public static void triggerScan(MinecraftClient client){
if (client.player == null || client.world == null)
return;
long currentTime = System.currentTimeMillis();
if(currentTime - lastScanTime < COOLDOWN_DURATION)
return;
lastScanTime = currentTime;
client.player.playSound(SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, 1.0f, 1.2f);
NexusNetworking.sendSensePacket();
  }
public static void receiveSenseResults(SenseResultPayload payload){
scanStartTime = System.currentTimeMillis();
scanOrigin = payload.origin();
isActive = true;
HIGHLIGHTED_BLOCKS.clear();
HIGHLIGHTED_BLOCKS.putAll(payload.blocks());
HIGHLIGHTED_ENTITIES.clear();
HIGHLIGHTED_ENTITIES.addAll(payload.entities());
 }
public static void clientTick(MinecraftClient client){
if(!isActive)
return;
long elapsed = System.currentTimeMillis() - scanStartTime;
if(elapsed > SCAN_DURATION){
isActive = false;
HIGHLIGHTED_BLOCKS.clear();
HIGHLIGHTED_ENTITIES.clear();
  }
 }
}