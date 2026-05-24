package com.mod.nexus;
import com.mod.nexus.handler.NexusActionHandler;
import com.mod.nexus.handler.NexusPingHandler;
import com.mod.nexus.handler.NexusBreadcrumbHandler;
import com.mod.nexus.handler.NexusSenseHandler;
import com.mod.nexus.gui.NexusSenseHud; 
import com.mod.nexus.networking.PingPayload;
import com.mod.nexus.networking.StatePayload;
import com.mod.nexus.networking.BreadcrumbDropPayload;
import com.mod.nexus.networking.SenseResultPayload;
import com.mod.nexus.rendering.NexusGlyphRenderer;
import com.mod.nexus.rendering.NexusBreadcrumbRenderer;
import com.mod.nexus.rendering.NexusSenseRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback; 
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
public class NexusClient implements ClientModInitializer{
public static KeyBinding pingKey;
public static KeyBinding breadcrumbToggleKey;
public static KeyBinding senseKey;
@Override
public void onInitializeClient(){
pingKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nexus.ping", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.nexus"));
breadcrumbToggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nexus.breadcrumbs", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "category.nexus"));
senseKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nexus.sense", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.nexus"));
NexusPingHandler.init();
ClientTickEvents.END_CLIENT_TICK.register(NexusActionHandler::clientTick);
ClientTickEvents.END_CLIENT_TICK.register(NexusBreadcrumbHandler::clientTick);
ClientTickEvents.END_CLIENT_TICK.register(NexusSenseHandler::clientTick); 
ClientTickEvents.END_CLIENT_TICK.register(client->{
while(senseKey.wasPressed()){
NexusSenseHandler.triggerScan(client);
  }
});
HudRenderCallback.EVENT.register(NexusSenseHud::draw);
WorldRenderEvents.AFTER_ENTITIES.register(NexusGlyphRenderer::render);
WorldRenderEvents.AFTER_ENTITIES.register(NexusBreadcrumbRenderer::render);
WorldRenderEvents.LAST.register(NexusSenseRenderer::render);
ClientPlayNetworking.registerGlobalReceiver(PingPayload.ID, (payload, context)->{
context.client().execute(()->NexusPingHandler.receiveRemotePing(payload));
  });
ClientPlayNetworking.registerGlobalReceiver(StatePayload.ID, (payload, context)->{
context.client().execute(()->{
NexusGlyphRenderer.PLAYER_STATES.put(payload.playerId(), payload.stateId());
  });
});
ClientPlayNetworking.registerGlobalReceiver(BreadcrumbDropPayload.ID, (payload, context)->{
context.client().execute(() -> NexusBreadcrumbHandler.receiveCrumb(payload));
});
ClientPlayNetworking.registerGlobalReceiver(SenseResultPayload.ID, (payload, context)->{
context.client().execute(() -> NexusSenseHandler.receiveSenseResults(payload));
  });
 }
}