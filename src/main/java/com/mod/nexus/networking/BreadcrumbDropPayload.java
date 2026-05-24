package com.mod.nexus.networking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
public record BreadcrumbDropPayload(Vec3d pos, int color) implements CustomPayload{
public static final Id<BreadcrumbDropPayload> ID = new Id<>(Identifier.of("nexus", "breadcrumb_drop"));
public static final PacketCodec<RegistryByteBuf, BreadcrumbDropPayload> CODEC = PacketCodec.tuple(PacketCodecs.VECTOR3F, (p) -> new Vector3f((float)p.pos.x, (float)p.pos.y, (float)p.pos.z),PacketCodecs.INTEGER, BreadcrumbDropPayload::color,(vec, color) -> new BreadcrumbDropPayload(new Vec3d(vec.x, vec.y, vec.z), color));
@Override public Id<? extends CustomPayload> getId(){
return ID; 
}
  } 