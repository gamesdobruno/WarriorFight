package br.lutaanime;

import net.minecraft.network.FriendlyByteBuf;

/** Ordem: raca, estilo, skin, tom, cabelo, cor. */
public final class Aparencia {
    public static final int[] LIMITES = {4, 3, 2, 4, 4, 6};

    public static void escrever(FriendlyByteBuf buf, int[] a) {
        for (int v : a) buf.writeInt(v);
    }

    public static int[] ler(FriendlyByteBuf buf) {
        int[] a = new int[LIMITES.length];
        for (int i = 0; i < a.length; i++) a[i] = Math.floorMod(buf.readInt(), LIMITES[i]);
        return a;
    }
}
