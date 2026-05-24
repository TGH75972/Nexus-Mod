package com.mod.nexus.rendering;
import com.mod.nexus.handler.NexusBreadcrumbHandler;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
public class NexusBreadcrumbRenderer{
public static void render(WorldRenderContext context){
if(NexusBreadcrumbHandler.CRUMBS.isEmpty())
return;
MinecraftClient client = MinecraftClient.getInstance();
MatrixStack matrices = context.matrixStack();
VertexConsumerProvider consumers = context.consumers();
Vec3d cameraPos = context.camera().getPos();
long currentTime = System.currentTimeMillis();
for(NexusBreadcrumbHandler.Crumb crumb : NexusBreadcrumbHandler.CRUMBS){
long age = currentTime - crumb.timestamp;
if(age > NexusBreadcrumbHandler.LIFETIME)
continue;
long remainingTime = NexusBreadcrumbHandler.LIFETIME - age;
int alpha = (int) ((remainingTime * 255) / NexusBreadcrumbHandler.LIFETIME);
alpha = Math.max(0, Math.min(255, alpha)); 
int rgb = crumb.color;
int color = (alpha << 24) | (rgb & 0xFFFFFF);

matrices.push();
matrices.translate(crumb.pos.x - cameraPos.x, crumb.pos.y - cameraPos.y, crumb.pos.z - cameraPos.z);
matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-context.camera().getYaw()));
matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(context.camera().getPitch()));
matrices.scale(-0.025f, -0.025f, 0.025f);
Matrix4f matrix = matrices.peek().getPositionMatrix();
String dot = "•";
client.textRenderer.draw(dot, -client.textRenderer.getWidth(dot) / 2f, 0, color, true, matrix, consumers, net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0, 15728880);
matrices.pop();
  }
 }
}