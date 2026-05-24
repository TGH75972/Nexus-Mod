package com.mod.nexus.networking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record BreadcrumbTogglePayload(boolean enabled) implements CustomPayload{
public static final Id<BreadcrumbTogglePayload> ID = new Id<>(Identifier.of("nexus", "breadcrumb_toggle"));
public static final PacketCodec<RegistryByteBuf, BreadcrumbTogglePayload> CODEC = PacketCodec.tuple(PacketCodecs.BOOL, BreadcrumbTogglePayload::enabled,BreadcrumbTogglePayload::new);
@Override public Id<? extends CustomPayload> getId(){
return ID; 
 }
}