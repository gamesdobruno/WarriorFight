package br.lutaanime.client;

import br.lutaanime.Aparencia;
import br.lutaanime.Estilo;
import br.lutaanime.LutaAnime;
import br.lutaanime.Raca;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import org.joml.Quaternionf;

public class TelaCriacao extends Screen {
    private static final String[] ROTULOS = {"Raça", "Estilo", "Skin", "Tom", "Cabelo", "Cor"};
    private static final String[] CABELOS = {"Curto", "Espetado", "Longo", "Careca"};
    private static final String[] CORES = {"Preto", "Castanho", "Loiro", "Prata", "Vermelho", "Azul"};

    private int[] rascunho;
    private int[] salvo;
    private float angulo = 20F;

    public TelaCriacao() {
        super(Component.literal("CRIE SEU GUERREIRO"));
    }

    private int esquerda() { return width / 2 - 155; }
    private int topo() { return height / 2 - 110; }

    @Override
    protected void init() {
        if (rascunho == null) {
            salvo = LutaAnimeClient.APARENCIAS.get(minecraft.player.getUUID());
            rascunho = salvo == null ? new int[Aparencia.LIMITES.length] : salvo.clone();
        }
        LutaAnimeClient.APARENCIAS.put(minecraft.player.getUUID(), rascunho);

        for (int i = 0; i < ROTULOS.length; i++) {
            final int linha = i;
            int y = topo() + 30 + i * 22;
            addRenderableWidget(Button.builder(Component.literal("<"), b -> mudar(linha, -1))
                    .bounds(esquerda() + 120, y, 20, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"), b -> mudar(linha, 1))
                    .bounds(esquerda() + 280, y, 20, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("✦ Começar aventura ✦"), b -> {
            FriendlyByteBuf buf = PacketByteBufs.create();
            Aparencia.escrever(buf, rascunho);
            ClientPlayNetworking.send(LutaAnime.ESCOLHER, buf);
            salvo = rascunho.clone();
            onClose();
        }).bounds(esquerda() + 120, topo() + 192, 180, 20).build());
    }

    private void mudar(int linha, int passo) {
        rascunho[linha] = Math.floorMod(rascunho[linha] + passo, Aparencia.LIMITES[linha]);
    }

    private String valor(int i) {
        int v = rascunho[i];
        return switch (i) {
            case 0 -> Raca.values()[v].nome;
            case 1 -> Estilo.values()[v].nome;
            case 2 -> v == 0 ? "Minha skin" : "Skin do mod";
            case 3 -> rascunho[2] == 0 ? "(só na do mod)" : "Tom " + (v + 1);
            case 4 -> CABELOS[v];
            default -> CORES[v];
        };
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g);
        int x = esquerda();
        int y = topo();
        g.fill(x - 2, y - 2, x + 312, y + 222, 0xFFE0A526);
        g.fillGradient(x, y, x + 310, y + 220, 0xF01B1F3A, 0xF00B0D18);
        g.fillGradient(x + 6, y + 28, x + 108, y + 200, 0xFF2A3566, 0xFF10142A);
        g.drawCenteredString(font, title, x + 155, y + 10, 0xFFD700);

        for (int i = 0; i < ROTULOS.length; i++) {
            int ly = y + 30 + i * 22;
            g.fill(x + 142, ly, x + 278, ly + 20, 0x80000000);
            g.drawCenteredString(font, ROTULOS[i] + ": " + valor(i), x + 210, ly + 6, 0xFFFFFF);
        }

        Raca r = Raca.values()[rascunho[0]];
        Estilo e = Estilo.values()[rascunho[1]];
        g.drawCenteredString(font, "Vida +" + (int) (r.vida + e.vida) + "  Dano +" + (int) (r.dano + e.dano)
                + "  Vel. +" + Math.round((r.velocidade + e.velocidade) * 100) + "%", x + 210, y + 170, 0x8CFF9B);
        g.drawCenteredString(font, "Arraste para girar", x + 57, y + 206, 0xAAAAAA);

        desenharBoneco(g, x + 57, y + 180);
        super.render(g, mouseX, mouseY, delta);
    }

    private void desenharBoneco(GuiGraphics g, int x, int y) {
        LocalPlayer p = minecraft.player;
        float corpo = p.yBodyRot, yaw = p.getYRot(), pitch = p.getXRot(), cabeca = p.yHeadRot, cabecaAntes = p.yHeadRotO;
        p.yBodyRot = 180F + angulo;
        p.setYRot(180F + angulo);
        p.setXRot(0F);
        p.yHeadRot = p.getYRot();
        p.yHeadRotO = p.getYRot();
        InventoryScreen.renderEntityInInventory(g, x, y, 55, new Quaternionf().rotateZ((float) Math.PI), null, p);
        p.yBodyRot = corpo;
        p.setYRot(yaw);
        p.setXRot(pitch);
        p.yHeadRot = cabeca;
        p.yHeadRotO = cabecaAntes;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int botao, double dx, double dy) {
        angulo += (float) dx * 3F;
        return true;
    }

    @Override
    public void removed() {
        if (minecraft.player == null) return;
        if (salvo == null) LutaAnimeClient.APARENCIAS.remove(minecraft.player.getUUID());
        else LutaAnimeClient.APARENCIAS.put(minecraft.player.getUUID(), salvo);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
