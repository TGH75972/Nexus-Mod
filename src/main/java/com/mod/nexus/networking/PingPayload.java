package com.mod.nexus.networking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
public record PingPayload(Vec3d pos, int entityId, String name) implements CustomPayload{
public static final CustomPayload.Id<PingPayload> ID = new CustomPayload.Id<>(Identifier.of("nexus", "ping"));
public static final PacketCodec<RegistryByteBuf, PingPayload> CODEC = PacketCodec.tuple(
PacketCodecs.VECTOR3F, (p) -> new Vector3f((float)p.pos.x, (float)p.pos.y, (float)p.pos.z),
PacketCodecs.VAR_INT, PingPayload::entityId,
PacketCodecs.STRING, PingPayload::name,
(vec, id, name) -> new PingPayload(new Vec3d(vec.x, vec.y, vec.z), id, name));
@Override
public CustomPayload.Id<? extends CustomPayload> getId(){
return ID;
  }
}