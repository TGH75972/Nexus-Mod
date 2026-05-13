package com.mod.nexus.handler;
import com.mod.nexus.networking.StatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
public class NexusActionHandler{
private static int lastState = 0;
private static long lastInputTime = System.currentTimeMillis();
public static void clientTick(MinecraftClient client){
if(client.player == null)
return;
int currentState = 0;
long currentTime = System.currentTimeMillis();
if(client.currentScreen instanceof ChatScreen){
currentState = 1;
  } 
else if(client.currentScreen instanceof InventoryScreen){
currentState = 2;
}
else if(client.currentScreen instanceof HandledScreen){
currentState = 3;
 }
else if(currentTime - lastInputTime > 60000){
currentState = 4;
}
if(client.options.forwardKey.isPressed() || client.options.backKey.isPressed()|| client.options.leftKey.isPressed() || client.options.rightKey.isPressed() ||client.player.prevYaw != client.player.getYaw() || client.player.prevPitch != client.player.getPitch()){
lastInputTime = currentTime;
}
if(currentState != lastState){
ClientPlayNetworking.send(new StatePayload(client.player.getId(), currentState));
lastState = currentState;
  }
 }
}