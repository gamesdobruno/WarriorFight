package br.lutaanime;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Guarda a escolha de cada jogador dentro do mundo. */
public class Dados extends SavedData {
    private final Map<UUID, int[]> escolhas = new HashMap<>();

    public static Dados de(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Dados::carregar, Dados::new, "lutaanime");
    }

    public int[] pegar(UUID id) {
        return escolhas.get(id);
    }

    public void definir(UUID id, int[] aparencia) {
        escolhas.put(id, aparencia);
        setDirty();
    }

    private static Dados carregar(CompoundTag tag) {
        Dados dados = new Dados();
        for (String chave : tag.getAllKeys()) {
            int[] valor = tag.getIntArray(chave);
            if (valor.length == Aparencia.LIMITES.length) dados.escolhas.put(UUID.fromString(chave), valor);
        }
        return dados;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        escolhas.forEach((id, valor) -> tag.putIntArray(id.toString(), valor));
        return tag;
    }
}
