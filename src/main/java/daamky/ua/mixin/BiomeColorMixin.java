package daamky.ua.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import daamky.ua.api.module.impl.visual.Ambience;
import net.minecraft.world.level.biome.Biome;

/** Seasonal grass and foliage tint for World Tweaks. require = 0: silently skipped if the target is missing. */
@Mixin({Biome.class})
public abstract class BiomeColorMixin {
   public BiomeColorMixin() {
   }

   @Inject(
      method = {"getGrassColor(DD)I"},
      at = {@At("RETURN")},
      cancellable = true,
      require = 0
   )
   private void daamky$seasonGrass(double x, double z, CallbackInfoReturnable<Integer> cir) {
      Ambience ambience = Ambience.getInstance();
      if (ambience != null && ambience.hasSeasonFoliage()) {
         cir.setReturnValue(ambience.getCurrentSeason().tintGrass(cir.getReturnValue()));
      }
   }

   @Inject(
      method = {"getFoliageColor()I"},
      at = {@At("RETURN")},
      cancellable = true,
      require = 0
   )
   private void daamky$seasonFoliage(CallbackInfoReturnable<Integer> cir) {
      Ambience ambience = Ambience.getInstance();
      if (ambience != null && ambience.hasSeasonFoliage()) {
         cir.setReturnValue(ambience.getCurrentSeason().tintFoliage(cir.getReturnValue()));
      }
   }
}
