package br.lutaanime.client;

import br.lutaanime.Estilo;
import br.lutaanime.LutaAnime;
import br.lutaanime.Raca;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

public class TelaCriacao extends Screen {
    private int raca = 0;
    private int estilo = 0;

    public TelaCriacao() {
        super(Component.literal("Crie seu guerreiro"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 50;

        addRenderableWidget(Button.builder(textoRaca(), botao -> {
            raca = (raca + 1) % Raca.values().length;
            botao.setMessage(textoRaca());
        }).bounds(x, y, 200, 20).build());

        addRenderableWidget(Button.builder(textoEstilo(), botao -> {
            estilo = (estilo + 1) % Estilo.values().length;
            botao.setMessage(textoEstilo());
        }).bounds(x, y + 26, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Começar aventura"), botao -> {
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeInt(raca);
            buf.writeInt(estilo);
            ClientPlayNetworking.send(LutaAnime.ESCOLHER, buf);
            onClose();
        }).bounds(x, y + 68, 200, 20).build());
    }

    private Component textoRaca() {
        return Component.literal("Raça: " + Raca.values()[raca].nome);
    }

    private Component textoEstilo() {
        return Component.literal("Estilo: " + Estilo.values()[estilo].nome);
    }

    @Override
    public void render(GuiGraphics graficos, int mouseX, int mouseY, float delta) {
        renderBackground(graficos);
        graficos.drawCenteredString(font, title, width / 2, height / 2 - 75, 0xFFD700);
        super.render(graficos, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
