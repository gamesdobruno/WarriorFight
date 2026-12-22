package br.lutaanime.client.mixin;

import br.lutaanime.client.LutaAnimeClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class SkinMixin {
    @Inject(method = "getSkinTextureLocation", at = @At("HEAD"), cancellable = true)
    private void lutaanime$skin(CallbackInfoReturnable<ResourceLocation> info) {
        int[] a = LutaAnimeClient.APARENCIAS.get(((AbstractClientPlayer) (Object) this).getUUID());
        if (a != null && a[2] == 1) {
            info.setReturnValue(new ResourceLocation("lutaanime", "textures/skin/" + a[0] + "_" + a[3] + ".png"));
        }
    }
}
