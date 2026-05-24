package com.mod.nexus;
import com.mod.nexus.networking.NexusNetworking;
import com.mod.nexus.networking.PingPayload;
import com.mod.nexus.networking.StatePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
public class Nexus implements ModInitializer{
public static final Identifier PLOP_ID = Identifier.of("nexus", "plop");
public static final SoundEvent PLOP_SOUND = SoundEvent.of(PLOP_ID);
@Override
public void onInitialize(){
NexusNetworking.registerCommon();
Registry.register(Registries.SOUND_EVENT, PLOP_ID, PLOP_SOUND);
PayloadTypeRegistry.playC2S().register(PingPayload.ID, PingPayload.CODEC);
PayloadTypeRegistry.playS2C().register(PingPayload.ID, PingPayload.CODEC);
PayloadTypeRegistry.playC2S().register(StatePayload.ID, StatePayload.CODEC);
PayloadTypeRegistry.playS2C().register(StatePayload.ID, StatePayload.CODEC);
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
ServerPlayNetworking.registerGlobalReceiver(StatePayload.ID, (payload, context)->{
ServerPlayerEntity sender = context.player();
int state = payload.stateId();
context.server().execute(()->{
if(state == 1){
sender.getWorld().playSound(sender, sender.getX(), sender.getY(), sender.getZ(), PLOP_SOUND, SoundCategory.PLAYERS, 1.0f, 1.0f);
 }
for(ServerPlayerEntity player : context.server().getPlayerManager().getPlayerList()){
ServerPlayNetworking.send(player, new StatePayload(sender.getUuid(), state));
  }
    });
});
  }
}