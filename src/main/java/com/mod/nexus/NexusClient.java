package com.mod.nexus;
import com.mod.nexus.handler.NexusPingHandler;
import com.mod.nexus.networking.PingPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
public class NexusClient implements ClientModInitializer{
public static KeyBinding pingKey;
@Override
public void onInitializeClient(){
pingKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nexus.ping", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.nexus"));
NexusPingHandler.init();
ClientPlayNetworking.registerGlobalReceiver(PingPayload.ID, (payload, context)->{
context.client().execute(()->{
NexusPingHandler.receiveRemotePing(payload);
  });
 });
   }
}