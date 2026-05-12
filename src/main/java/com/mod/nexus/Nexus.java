package com.mod.nexus;
import com.mod.nexus.networking.PingPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
public class Nexus implements ModInitializer{
@Override
public void onInitialize(){
PayloadTypeRegistry.playC2S().register(PingPayload.ID, PingPayload.CODEC);
PayloadTypeRegistry.playS2C().register(PingPayload.ID, PingPayload.CODEC);
ServerPlayNetworking.registerGlobalReceiver(PingPayload.ID, (payload, context)->{
context.server().execute(()->{
String sender = context.player().getName().getString();
Text message = Text.literal("◆ " + sender + " pinged: " + payload.name()).formatted(Formatting.AQUA);
for(ServerPlayerEntity player : context.server().getPlayerManager().getPlayerList()){
player.sendMessage(message, true);
ServerPlayNetworking.send(player, payload);
  }
 });
});
  }
}