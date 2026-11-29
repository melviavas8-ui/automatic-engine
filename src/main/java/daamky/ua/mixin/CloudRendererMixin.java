package daamky.ua.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import daamky.ua.api.module.impl.visual.Ambience;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.world.phys.Vec3;

@Mixin({CloudRenderer.class})
public abstract class CloudRendererMixin {
   public CloudRendererMixin() {
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void daamky$hideAmbienceClouds(
      int color, CloudStatus cloudRenderMode, float cloudHeight, Vec3 cameraPos, long cloudTickCounter, float ticks, CallbackInfo ci
   ) {
      Ambience ambience = Ambience.getInstance();
      if (ambience != null && ambience.shouldHideClouds()) {
         ci.cancel();
      }
   }

   @ModifyVariable(
      method = {"render"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      require = 0
   )
   private int daamky$scaleCloudOpacity(int color) {
      Ambience ambience = Ambience.getInstance();
      if (ambience == null) {
         return color;
      } else {
         float opacity = ambience.getCloudOpacity();
         int alpha = color >>> 24;
         return opacity >= 0.999F || alpha == 0 ? color : (int)((float)alpha * opacity) << 24 | color & 16777215;
      }
   }
}
