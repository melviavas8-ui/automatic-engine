package daamky.ua.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import daamky.ua.api.module.impl.visual.Ambience;
import net.minecraft.client.multiplayer.ClientLevel;

/** Star brightness scale for World Tweaks. require = 0: silently skipped if the target is missing. */
@Mixin({ClientLevel.class})
public abstract class ClientLevelStarsMixin {
   public ClientLevelStarsMixin() {
   }

   @Inject(
      method = {"getStarBrightness(F)F"},
      at = {@At("RETURN")},
      cancellable = true,
      require = 0
   )
   private void daamky$starBrightness(float partialTick, CallbackInfoReturnable<Float> cir) {
      Ambience ambience = Ambience.getInstance();
      if (ambience != null && ambience.isEnabled()) {
         cir.setReturnValue(Math.clamp(cir.getReturnValue() * ambience.getStarScale(), 0.0F, 1.0F));
      }
   }
}
