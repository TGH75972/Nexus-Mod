package com.mod.nexus.rendering;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import java.util.HashMap;
import java.util.Map;
public class NexusGlyphRenderer{
public static final Map<Integer, Integer> PLAYER_STATES = new HashMap<>();
public static void render(WorldRenderContext context){
MinecraftClient client = MinecraftClient.getInstance();
if(client.world == null)
return;
for(PlayerEntity player : client.world.getPlayers()){
if(player == client.player)
continue;
Integer state = PLAYER_STATES.get(player.getId());
if(state == null || state == 0)
continue;
renderIcon(context, player, state);
 }
   }
private static void renderIcon(WorldRenderContext context, PlayerEntity player, int state){
MatrixStack matrices = context.matrixStack();
matrices.push();
double x = player.prevX + (player.getX() - player.prevX) * context.tickCounter().getTickDelta(true) - context.camera().getPos().x;
double y = player.prevY + (player.getY() - player.prevY) * context.tickCounter().getTickDelta(true) - context.camera().getPos().y + player.getHeight() + 0.3;
double z = player.prevZ + (player.getZ() - player.prevZ) * context.tickCounter().getTickDelta(true) - context.camera().getPos().z;
matrices.translate(x, y, z);
matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-context.camera().getYaw()));
matrices.scale(-0.025f, -0.025f, 0.025f);
String icon = switch(state){
case 1 -> "💬";
case 2 -> "🧱";
case 3 -> "📝";
case 4 -> "💤";
default -> "";
};
Matrix4f matrix = matrices.peek().getPositionMatrix();
VertexConsumerProvider consumers = context.consumers();
MinecraftClient.getInstance().textRenderer.draw(icon,-MinecraftClient.getInstance().textRenderer.getWidth(icon) / 2f,0,0xFFFFFF,true,matrix,consumers,net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL,0,15728880);
matrices.pop();
 }
}