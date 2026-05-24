package com.mod.nexus.handler;
import com.mod.nexus.networking.StatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.*;
public class NexusActionHandler{
private static int currentState = 0;
public static void clientTick(MinecraftClient client){
int newState = 0;
if(client.currentScreen != null){
Screen s = client.currentScreen;
if(s instanceof ChatScreen)
newState = 1;
else if
(s instanceof CraftingScreen)newState=2;
else if
(s instanceof AbstractFurnaceScreen)newState=3;
else if
(s instanceof SmithingScreen)newState=4;
else if 
(s instanceof EnchantmentScreen)newState=5;
  }
if(newState != currentState){
currentState = newState;
if(client.player != null){
ClientPlayNetworking.send(new StatePayload(client.player.getUuid(), newState));
  }
 }
  }
}