package com.mod.nexus.handler;
import com.mod.nexus.NexusClient;
import com.mod.nexus.networking.BreadcrumbDropPayload;
import com.mod.nexus.networking.BreadcrumbTogglePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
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
public final int color;
public final long timestamp;
public Crumb(Vec3d pos, int color, long timestamp){
this.pos = pos;
this.color = color;
this.timestamp = timestamp;
  }
}
public static final List<Crumb> CRUMBS = new ArrayList<>();
public static final long LIFETIME = 1200000L; 
public static void clientTick(MinecraftClient client){
if(client.player == null) 
return;
long currentTime = System.currentTimeMillis();
while(NexusClient.breadcrumbToggleKey.wasPressed()){
enabled = !enabled;
client.player.sendMessage(Text.literal("Breadcrumbs Trailing: " + (enabled ? "ON" : "OFF")).formatted(enabled ? Formatting.GREEN : Formatting.RED), true);
ClientPlayNetworking.send(new BreadcrumbTogglePayload(enabled));
  }

CRUMBS.removeIf(crumb -> (currentTime - crumb.timestamp) > LIFETIME);
}
public static void receiveCrumb(BreadcrumbDropPayload payload){
CRUMBS.add(new Crumb(payload.pos(), payload.color(), System.currentTimeMillis()));
  }
}