package com.mod.nexus.gui;
import com.mod.nexus.handler.NexusSenseHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
public class NexusSenseHud{
public static void draw(DrawContext context, RenderTickCounter tickCounter){
if(!NexusSenseHandler.isActive)
return;
MinecraftClient client = MinecraftClient.getInstance();
if(client.player == null)
return;
int x = 10;
int y = 10; 
int width = 160;
int oreCount = 0;
int containerCount = 0;
for(int color : NexusSenseHandler.HIGHLIGHTED_BLOCKS.values()){
if(color == 0x00FFFF){
oreCount++;
} 
else if(color == 0xFFD700){
containerCount++;
 }
}
context.drawText(client.textRenderer, "Ores & Debris: " + oreCount, x, y, 0x00FFFF, true);
context.drawText(client.textRenderer, "Containers: " + containerCount, x, y + 12, 0xFFD700, true);
context.drawText(client.textRenderer, "Mobs: " + NexusSenseHandler.HIGHLIGHTED_ENTITIES.size(), x, y + 24, 0xFF4444, true);
long elapsed = System.currentTimeMillis() - NexusSenseHandler.scanStartTime;
float progress = Math.max(0f, Math.min(1f, (float)(NexusSenseHandler.SCAN_DURATION - elapsed) / NexusSenseHandler.SCAN_DURATION));
int barWidth = (int) (width * progress);
int barY = y + 38;
context.fill(x, barY, x + width, barY + 3, 0x88222430); 
context.fill(x, barY, x + barWidth, barY + 3, 0xFF00FFCC); 
  } 
}