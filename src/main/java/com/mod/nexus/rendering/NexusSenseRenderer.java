package com.mod.nexus.rendering;
import com.mod.nexus.handler.NexusSenseHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.util.HashMap;
import java.util.Map;
public class NexusSenseRenderer{
public static void render(WorldRenderContext context){
try{
if(NexusSenseHandler.scanOrigin == null)
return;
long elapsed = System.currentTimeMillis() - NexusSenseHandler.scanStartTime;

if(elapsed > 5000 || !NexusSenseHandler.isActive) 
return;

MinecraftClient client = MinecraftClient.getInstance();
if(client.world == null)
return;

if(elapsed < 500){
float progress = (float) elapsed / 500f;
float currentWaveRadius = progress * NexusSenseHandler.SCAN_RADIUS;
for(int i = 0; i < 32; i++){
double angle = i * (Math.PI * 2 / 32);
client.world.addParticle(ParticleTypes.FIREWORK,NexusSenseHandler.scanOrigin.getX() + 0.5 + Math.cos(angle) * currentWaveRadius,NexusSenseHandler.scanOrigin.getY() + 0.5,NexusSenseHandler.scanOrigin.getZ() + 0.5 + Math.sin(angle) * currentWaveRadius,0, 0, 0);
   }
}
Map<BlockPos, Integer> safeCopy;
synchronized(NexusSenseHandler.HIGHLIGHTED_BLOCKS){
safeCopy = new HashMap<>(NexusSenseHandler.HIGHLIGHTED_BLOCKS);
 }
if(safeCopy.isEmpty())
return;
MatrixStack matrices = context.matrixStack();
Vec3d cam = context.camera().getPos();
RenderSystem.disableDepthTest();
RenderSystem.enableBlend();
RenderSystem.setShader(GameRenderer::getPositionColorProgram);
RenderSystem.lineWidth(2.0f);
Tessellator tessellator = Tessellator.getInstance();
BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
Matrix4f mat = matrices.peek().getPositionMatrix();
for(Map.Entry<BlockPos, Integer> entry : safeCopy.entrySet()){
BlockPos pos = entry.getKey();
int color = entry.getValue();
float r = ((color >> 16) & 0xFF) / 255f;
float g = ((color >> 8) & 0xFF) / 255f;
float b = (color & 0xFF) / 255f;
drawBox(buffer,mat,(float) (pos.getX() - cam.x),(float) (pos.getY() - cam.y),(float) (pos.getZ() - cam.z),(float) (pos.getX() + 1 - cam.x),(float) (pos.getY() + 1 - cam.y),(float) (pos.getZ() + 1 - cam.z),r,g,b);
 }
BufferRenderer.drawWithGlobalProgram(buffer.end());
RenderSystem.enableDepthTest();
RenderSystem.lineWidth(1.0f);
   } 
catch(Exception e){
e.printStackTrace();
  }
}
private static void drawBox(BufferBuilder buffer,Matrix4f mat,float x1, float y1, float z1,float x2, float y2, float z2,float r, float g, float b){
buffer.vertex(mat, x1, y1, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y1, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y1, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y1, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y1, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y1, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y1, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y1, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y2, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y2, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y2, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y2, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y2, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y2, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y2, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y2, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y1, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y2, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y1, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y2, z1).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y1, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x2, y2, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y1, z2).color(r, g, b, 1.0f);
buffer.vertex(mat, x1, y2, z2).color(r, g, b, 1.0f);
}
  }