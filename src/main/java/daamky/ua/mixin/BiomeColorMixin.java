package daamky.ua.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import daamky.ua.api.module.impl.visual.Ambience;
import daamky.ua.api.module.impl.visual.WorldSeason;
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
      if (ambience != null && ambience.isEnabled()) {
         int color = cir.getReturnValue();
         boolean changed = false;
         if (ambience.hasSeasonFoliage()) {
            color = ambience.getCurrentSeason().tintGrass(color);
            changed = true;
         }

         float snow = ambience.getSnowAmount();
         if (snow > 0.001F) {
            color = WorldSeason.blend(color, 0xF4F8FF, 0.85F * snow);
            changed = true;
         }

         if (changed) {
            cir.setReturnValue(color);
         }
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
      if (ambience != null && ambience.isEnabled()) {
         int color = cir.getReturnValue();
         boolean changed = false;
         if (ambience.hasSeasonFoliage()) {
            color = ambience.getCurrentSeason().tintFoliage(color);
            changed = true;
         }

         float snow = ambience.getSnowAmount();
         if (snow > 0.001F) {
            color = WorldSeason.blend(color, 0xEAF2FF, 0.8F * snow);
            changed = true;
         }

         if (changed) {
            cir.setReturnValue(color);
         }
      }
   }
}
