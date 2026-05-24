package com.mod.nexus.handler;
import com.mod.nexus.NexusClient;
import com.mod.nexus.networking.PingPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public class NexusPingHandler{
private static final List<ActivePing> activePings = new ArrayList<>();
private static final Random RANDOM = new Random();
private static long lastPingTime = 0;
public static void init(){
ClientTickEvents.END_CLIENT_TICK.register(client->{
if(client.player == null || client.world == null)
return;
while(NexusClient.pingKey.wasPressed()){
Vec3d cameraPos = client.player.getCameraPosVec(1.0f);
Vec3d rot = client.player.getRotationVec(1.0f);
Vec3d end = cameraPos.add(rot.multiply(150.0));
Box box = client.player.getBoundingBox().stretch(rot.multiply(150.0)).expand(1.0);
EntityHitResult eHit = ProjectileUtil.raycast(client.player, cameraPos, end, box, e -> !e.isSpectator() && e.canHit(), 22500.0);
HitResult hit = (eHit != null) ? eHit : client.world.raycast(new RaycastContext(cameraPos, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.ANY, client.player));
if(hit != null && hit.getType() != HitResult.Type.MISS){
Vec3d pos = hit.getPos();
int entId = (hit instanceof EntityHitResult e) ? e.getEntity().getId() : -1;
String name = (entId != -1) ? ((EntityHitResult)hit).getEntity().getDisplayName().getString() : client.world.getBlockState(((BlockHitResult)hit).getBlockPos()).getBlock().getName().getString();
long currentTime = System.currentTimeMillis();
if(currentTime - lastPingTime >= 2000){
ClientPlayNetworking.send(new PingPayload(pos, entId, name));
lastPingTime = currentTime;
   }
 }
  }
activePings.removeIf(p->{
p.life--;
if(p.life <= 0)
return true;
Vec3d rPos = p.pos;
if(p.lockedEntity != null && p.lockedEntity.isAlive()){
rPos = p.lockedEntity.getPos().add(0, p.lockedEntity.getHeight() + 0.5, 0);
}
for(int i = 0; i < 2; i++){
client.world.addParticle(ParticleTypes.ELECTRIC_SPARK, rPos.x + (RANDOM.nextDouble()-0.5)*0.3, rPos.y + (RANDOM.nextDouble()-0.5)*0.3, rPos.z + (RANDOM.nextDouble()-0.5)*0.3, 0, 0.05, 0);
 }
return false;
 });
   });
}
public static void receiveRemotePing(PingPayload payload){
net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
if(client.world == null)
return;
Entity ent = (payload.entityId() != -1) ? client.world.getEntityById(payload.entityId()) : null;
activePings.add(new ActivePing(payload.pos(), ent));
client.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
}
private static class ActivePing{
Vec3d pos;
Entity lockedEntity;
int life = 100;
ActivePing(Vec3d p, Entity e){
this.pos = p;
this.lockedEntity = e;
if(e != null)
this.pos = e.getPos().add(0, e.getHeight() + 0.5, 0);
 }
  }
}