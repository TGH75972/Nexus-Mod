package com.mod.nexus.handler;
import com.mod.nexus.NexusClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;
public class NexusBreadcrumbHandler{
public static boolean enabled = false;
public static class Crumb{
public final Vec3d pos;
public final long timestamp;
public Crumb(Vec3d pos, long timestamp){
this.pos = pos;
this.timestamp = timestamp;
 }
}
public static final List<Crumb> CRUMBS = new ArrayList<>();
private static Vec3d lastPos = null;

public static final long LIFETIME = 1200000L; 
public static void clientTick(MinecraftClient client){
if (client.player == null) 
return;
long currentTime = System.currentTimeMillis();
while(NexusClient.breadcrumbToggleKey.wasPressed()){
enabled = !enabled;
client.player.sendMessage(Text.literal("Breadcrumbs Trailing: " + (enabled ? "ON" : "OFF")).formatted(enabled ? Formatting.GREEN : Formatting.RED), true);
 }

if(enabled){
Vec3d currentPos = client.player.getPos();
if(lastPos == null || currentPos.distanceTo(lastPos) > 2.0){
CRUMBS.add(new Crumb(currentPos.add(0, 0.1, 0), currentTime));
lastPos = currentPos;
 }
}
CRUMBS.removeIf(crumb -> (currentTime - crumb.timestamp) > LIFETIME);
  }
}