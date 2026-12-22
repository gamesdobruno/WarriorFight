package br.lutaanime;

import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class LutaAnime implements ModInitializer {
    public static final ResourceLocation ESCOLHER = new ResourceLocation("lutaanime", "escolher");
    public static final ResourceLocation ESTADO = new ResourceLocation("lutaanime", "estado");

    private static final UUID ID_VIDA = UUID.fromString("7f1b0c1e-1111-4a5b-9c01-000000000001");
    private static final UUID ID_DANO = UUID.fromString("7f1b0c1e-1111-4a5b-9c01-000000000002");
    private static final UUID ID_VEL = UUID.fromString("7f1b0c1e-1111-4a5b-9c01-000000000003");

    @Override
    public void onInitialize() {
        ServerPlayNetworking.registerGlobalReceiver(ESCOLHER, (server, player, handler, buf, sender) -> {
            int raca = buf.readInt();
            int estilo = buf.readInt();
            server.execute(() -> {
                if (raca < 0 || raca >= Raca.values().length) return;
                if (estilo < 0 || estilo >= Estilo.values().length) return;
                Dados.de(server).definir(player.getUUID(), raca, estilo);
                aplicar(player);
                player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
                enviarEstado(player);
            });
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            aplicar(handler.getPlayer());
            enviarEstado(handler.getPlayer());
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((antigo, novo, vivo) -> {
            aplicar(novo);
            if (!vivo) novo.setHealth(novo.getMaxHealth());
        });
    }

    private static void enviarEstado(ServerPlayer player) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(Dados.de(player.server).pegar(player.getUUID()) != null);
        ServerPlayNetworking.send(player, ESTADO, buf);
    }

    private static void aplicar(ServerPlayer player) {
        int[] escolha = Dados.de(player.server).pegar(player.getUUID());
        if (escolha == null) return;
        Raca r = Raca.values()[escolha[0]];
        Estilo e = Estilo.values()[escolha[1]];
        mudar(player, Attributes.MAX_HEALTH, ID_VIDA, r.vida + e.vida, AttributeModifier.Operation.ADDITION);
        mudar(player, Attributes.ATTACK_DAMAGE, ID_DANO, r.dano + e.dano, AttributeModifier.Operation.ADDITION);
        mudar(player, Attributes.MOVEMENT_SPEED, ID_VEL, r.velocidade + e.velocidade, AttributeModifier.Operation.MULTIPLY_BASE);
    }

    private static void mudar(ServerPlayer player, Attribute atributo, UUID id, double valor, AttributeModifier.Operation op) {
        AttributeInstance instancia = player.getAttribute(atributo);
        if (instancia == null) return;
        instancia.removeModifier(id);
        instancia.addPermanentModifier(new AttributeModifier(id, "lutaanime", valor, op));
    }
}
