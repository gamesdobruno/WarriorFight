package br.lutaanime.client;

import br.lutaanime.Aparencia;
import br.lutaanime.LutaAnime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class LutaAnimeClient implements ClientModInitializer {
    public static final Map<UUID, int[]> APARENCIAS = new HashMap<>();
    private static boolean mostrarAviso = false;

    @Override
    public void onInitializeClient() {
        KeyMapping tecla = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Menu do personagem", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "Luta Anime"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (tecla.consumeClick()) {
                if (client.player != null && client.screen == null) client.setScreen(new TelaCriacao());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(LutaAnime.ESTADO, (client, handler, buf, sender) -> {
            boolean jaEscolheu = buf.readBoolean();
            client.execute(() -> mostrarAviso = !jaEscolheu);
        });

        ClientPlayNetworking.registerGlobalReceiver(LutaAnime.APARENCIA, (client, handler, buf, sender) -> {
            UUID id = buf.readUUID();
            int[] aparencia = Aparencia.ler(buf);
            client.execute(() -> APARENCIAS.put(id, aparencia));
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((tipo, renderer, helper, contexto) -> {
            if (renderer instanceof PlayerRenderer jogador) helper.register(new CamadaPecas(jogador));
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            mostrarAviso = false;
            APARENCIAS.clear();
        });

        HudRenderCallback.EVENT.register((graficos, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!mostrarAviso || mc.screen != null) return;
            graficos.drawCenteredString(mc.font, Component.literal("Aperte " + tecla.getTranslatedKeyMessage().getString() + " para começar a aventura"),
                    graficos.guiWidth() / 2, graficos.guiHeight() / 4, 0xFFD700);
        });
    }
}
