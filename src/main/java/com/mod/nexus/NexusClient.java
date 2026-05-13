package com.mod.nexus;
import com.mod.nexus.handler.NexusActionHandler;
import com.mod.nexus.handler.NexusPingHandler;
import com.mod.nexus.networking.PingPayload;
import com.mod.nexus.networking.StatePayload;
import com.mod.nexus.rendering.NexusGlyphRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
public class NexusClient implements ClientModInitializer{
public static KeyBinding pingKey;
@Override
public void onInitializeClient(){
pingKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nexus.ping",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_V,"category.nexus"));
NexusPingHandler.init();
ClientTickEvents.END_CLIENT_TICK.register(NexusActionHandler::clientTick);
WorldRenderEvents.AFTER_ENTITIES.register(NexusGlyphRenderer::render);
ClientPlayNetworking.registerGlobalReceiver(PingPayload.ID, (payload, context)->{
context.client().execute(() -> NexusPingHandler.receiveRemotePing(payload));
  });
ClientPlayNetworking.registerGlobalReceiver(StatePayload.ID, (payload, context)->{
context.client().execute(()->{
NexusGlyphRenderer.PLAYER_STATES.put(payload.playerId(), payload.stateId());
   });
});
  }
}