package br.lutaanime.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

/** Cabelos e peças de cada raça, feitos de blocos 3D. */
public class CamadaPecas extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation BRANCO = new ResourceLocation("lutaanime", "textures/branco.png");
    public static final int[] CORES = {0x1B1B22, 0x6B3F1F, 0xE8C34A, 0xD9D9E3, 0xC23B3B, 0x3B6FD1};

    private record Peca(ModelPart parte, int cor) {}

    public CamadaPecas(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> pai) {
        super(pai);
    }

    private static Peca caixa(int cor, float px, float py, float pz, float rx, float ry, float rz,
                              float x, float y, float z, float l, float a, float p) {
        MeshDefinition malha = new MeshDefinition();
        malha.getRoot().addOrReplaceChild("c", CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, l, a, p),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
        return new Peca(LayerDefinition.create(malha, 64, 64).bakeRoot().getChild("c"), cor);
    }

    private static int sombra(int cor, float f) {
        int r = Math.min(255, (int) (((cor >> 16) & 255) * f));
        int g = Math.min(255, (int) (((cor >> 8) & 255) * f));
        int b = Math.min(255, (int) ((cor & 255) * f));
        return (r << 16) | (g << 8) | b;
    }

    private static List<Peca> cabelo(int estilo, int cor) {
        List<Peca> l = new ArrayList<>();
        if (estilo == 3) return l;
        l.add(caixa(cor, 0, 0, 0, 0, 0, 0, -4.4F, -8.8F, -4.4F, 8.8F, 2F, 8.8F));
        l.add(caixa(sombra(cor, 0.8F), 0, 0, 0, 0, 0, 0, -4.4F, -7F, 3.4F, 8.8F, 5F, 1.2F));
        for (int i = 0; i < 4; i++) {
            l.add(caixa(sombra(cor, i % 2 == 0 ? 1.2F : 0.9F), -3 + i * 2, -8, -4, -0.2F, 0, (i - 1.5F) * 0.15F,
                    -1F, -0.5F, -0.8F, 2F, 2.5F + (i % 2), 1F));
        }
        if (estilo == 1) {
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 3; j++) {
                    float rz = (i - 1.5F) * 0.4F;
                    float rx = (1 - j) * 0.45F;
                    int tom = sombra(cor, (i + j) % 2 == 0 ? 1.15F : 0.85F);
                    float px = -3 + i * 2;
                    float pz = -2.5F + j * 2.5F;
                    l.add(caixa(tom, px, -8.5F, pz, rx, 0, rz, -1.2F, -3F, -1.2F, 2.4F, 3F, 2.4F));
                    l.add(caixa(tom, px, -8.5F, pz, rx, 0, rz, -0.6F, -5F, -0.6F, 1.2F, 2F, 1.2F));
                }
            }
        }
        if (estilo == 2) {
            for (int i = 0; i < 4; i++) {
                l.add(caixa(sombra(cor, i % 2 == 0 ? 1.1F : 0.85F), -3 + i * 2, -7, 4.2F, 0.12F, 0, 0,
                        -1F, 0, 0, 2F, 13F - (i % 2) * 2, 1.2F));
            }
            l.add(caixa(cor, 0, 0, 0, 0, 0, 0, -5F, -7F, -2F, 1F, 9F, 5F));
            l.add(caixa(cor, 0, 0, 0, 0, 0, 0, 4F, -7F, -2F, 1F, 9F, 5F));
        }
        return l;
    }

    private static List<Peca> pecasCabeca(int raca) {
        List<Peca> l = new ArrayList<>();
        if (raca == 0) {
            for (int i = 0; i < 12; i++) {
                float ang = (float) (i * Math.PI / 6);
                l.add(caixa(0xFFE27A, 0, -15, 0, 0, ang, 0, -1.3F, 0, 4.6F, 2.6F, 0.7F, 0.7F));
            }
        }
        if (raca == 1) {
            for (int s = -1; s <= 1; s += 2) {
                l.add(caixa(0x58C9B0, s * 2.5F, -8, -1, 0.3F, 0, s * 0.5F, -0.5F, -5F, -0.5F, 1F, 5F, 1F));
                l.add(caixa(0xB9FFF0, s * 2.5F, -8, -1, 0.3F, 0, s * 0.5F, -1F, -7F, -1F, 2F, 2F, 2F));
            }
        }
        return l;
    }

    private static List<Peca> pecasCorpo(int raca, float tempo) {
        List<Peca> l = new ArrayList<>();
        float bate = (float) Math.sin(tempo * 0.12F) * 0.15F;
        if (raca == 2) {
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 4; i++) {
                    l.add(caixa(i % 2 == 0 ? 0x2E4A6B : 0x8FB8D8, s * 1.5F, 2 + i, 2.5F, 0, -s * (0.5F + bate), -s * (0.5F - i * 0.28F),
                            s > 0 ? 0 : -(12F - i * 2), -1F, 0, 12F - i * 2, 2F, 0.6F));
                }
            }
            for (int i = 0; i < 6; i++) {
                float t = 2.4F - i * 0.22F;
                l.add(caixa(i % 2 == 0 ? 0x2E4A6B : 0x8FB8D8, bate * i * 2, 10 + i * 1.3F - i * i * 0.2F, 2 + i * 2F, i * 0.15F, 0, 0,
                        -t / 2, -t / 2, 0, t, t, 2.4F));
            }
        }
        if (raca == 3) {
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < 3; i++) {
                    l.add(caixa(i == 1 ? 0xE6FBFF : 0x86D5F2, s * (4 + i * 1.5F), 0, 0, 0, 0, s * (0.2F + i * 0.3F),
                            -0.8F, -5F + i, -0.8F, 1.6F, 5F - i, 1.6F));
                }
            }
        }
        return l;
    }

    private static void desenhar(List<Peca> pecas, PoseStack pose, VertexConsumer vc, int luz) {
        for (Peca p : pecas) {
            p.parte().render(pose, vc, luz, OverlayTexture.NO_OVERLAY,
                    ((p.cor() >> 16) & 255) / 255F, ((p.cor() >> 8) & 255) / 255F, (p.cor() & 255) / 255F, 1F);
        }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int luz, AbstractClientPlayer jogador, float balanco,
                       float forca, float parcial, float idade, float giro, float inclinacao) {
        int[] a = LutaAnimeClient.APARENCIAS.get(jogador.getUUID());
        if (a == null || jogador.isInvisible()) return;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(BRANCO));

        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        if (jogador.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) desenhar(cabelo(a[4], CORES[a[5]]), pose, vc, luz);
        desenhar(pecasCabeca(a[0]), pose, vc, luz);
        pose.popPose();

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        desenhar(pecasCorpo(a[0], idade), pose, vc, luz);
        pose.popPose();
    }
}
