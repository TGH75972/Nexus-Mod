package com.mod.nexus.rendering;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
public class NexusGlyphRenderer{
public static final Map<UUID, Integer> PLAYER_STATES = new ConcurrentHashMap<>();
public static void render(WorldRenderContext context){
if(PLAYER_STATES.isEmpty())
return;
MinecraftClient client = MinecraftClient.getInstance();
if(client.world == null || client.player == null)
return;
MatrixStack matrices = context.matrixStack();
VertexConsumerProvider consumers = context.consumers();
Vec3d cameraPos = context.camera().getPos();
for(PlayerEntity player : client.world.getPlayers()){
if(player == client.player && client.options.getPerspective().isFirstPerson())
continue;
int state = PLAYER_STATES.getOrDefault(player.getUuid(), 0);
if(state == 0)
continue;
String glyph = "";
int color = 0xFFFFFF;
switch(state){
case 1: 
glyph = "💬"; color = 0xFFFFFF; 
break;
case 2: 
glyph = "🪚"; color = 0xFFAA00; 
break;
case 3: 
glyph = "🔥"; color = 0xFF5555; 
break;
case 4: 
glyph = "🔨"; color = 0x55FFFF; 
break;
case 5: 
glyph = "📖"; color = 0xAA00AA; 
break;
}
double x = player.prevX + (player.getX() - player.prevX) * context.tickCounter().getTickDelta(true) - cameraPos.x;
double y = player.prevY + (player.getY() - player.prevY) * context.tickCounter().getTickDelta(true) + player.getHeight() + 0.75 - cameraPos.y;
double z = player.prevZ + (player.getZ() - player.prevZ) * context.tickCounter().getTickDelta(true) - cameraPos.z;
matrices.push();
matrices.translate(x, y, z);
matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-context.camera().getYaw()));
matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(context.camera().getPitch()));
matrices.scale(-0.025f, -0.025f, 0.025f);
Matrix4f matrix = matrices.peek().getPositionMatrix();
client.textRenderer.draw(glyph, -client.textRenderer.getWidth(glyph) / 2f, 0, color, false, matrix, consumers, net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0, 15728880);
matrices.pop();
  }
   }
}