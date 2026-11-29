package daamky.ua.api.module.impl.visual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** Client-side particles and sounds for World Tweaks (seasons, wind, storm). Cheap by design: a few particles per tick. */
public final class WorldTweaksEffects {
   private static final int[] AUTUMN_LEAF_COLORS = new int[]{0xFFD2762A, 0xFFB5481E, 0xFFE0A030, 0xFF9C3B1A};
   private static final double RADIUS = 14.0;
   private static boolean failed;
   private static int thunderCooldown = 200;

   private WorldTweaksEffects() {
   }

   public static void reset() {
      failed = false;
      thunderCooldown = 200;
   }

   public static void tick(
      Minecraft mc,
      WorldSeason season,
      boolean leaves,
      boolean fireflies,
      boolean pollen,
      float density,
      float windX,
      float windZ,
      String weather,
      boolean storm,
      long dayTime,
      boolean precipitating
   ) {
      ClientLevel level = mc.level;
      if (failed || level == null || mc.player == null || mc.isPaused()) {
         return;
      }

      try {
         RandomSource random = level.getRandom();
         double px = mc.player.getX();
         double py = mc.player.getY();
         double pz = mc.player.getZ();
         if (season != null) {
            if (leaves) {
               spawnSeasonLeaves(level, random, season, px, py, pz, density, windX, windZ, precipitating);
            }

            if (pollen && (season == WorldSeason.SPRING || season == WorldSeason.SUMMER) && !precipitating) {
               for (int i = roll(random, 0.8F * density); i > 0; i--) {
                  double x = px + (random.nextDouble() - 0.5) * 2.0 * RADIUS;
                  double z = pz + (random.nextDouble() - 0.5) * 2.0 * RADIUS;
                  double y = py + random.nextDouble() * 4.0;
                  if (level.canSeeSky(BlockPos.containing(x, y, z))) {
                     level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, windX * 0.5, -0.005, windZ * 0.5);
                  }
               }
            }

            long timeOfDay = dayTime % 24000L;
            boolean night = timeOfDay >= 12500L && timeOfDay <= 23500L;
            if (fireflies && season == WorldSeason.SUMMER && night && !precipitating) {
               for (int i = roll(random, 0.5F * density); i > 0; i--) {
                  double x = px + (random.nextDouble() - 0.5) * 2.0 * 10.0;
                  double z = pz + (random.nextDouble() - 0.5) * 2.0 * 10.0;
                  double y = py + random.nextDouble() * 3.0;
                  level.addParticle(
                     ParticleTypes.FIREFLY, x, y, z, (random.nextDouble() - 0.5) * 0.02, (random.nextDouble() - 0.5) * 0.01, (random.nextDouble() - 0.5) * 0.02
                  );
               }
            }
         }

         if (storm && "Thunder".equals(weather)) {
            if (--thunderCooldown <= 0) {
               thunderCooldown = 160 + random.nextInt(400);
               double angle = random.nextDouble() * Math.PI * 2.0;
               double distance = 40.0 + random.nextDouble() * 60.0;
               level.playLocalSound(
                  px + Math.cos(angle) * distance,
                  py,
                  pz + Math.sin(angle) * distance,
                  SoundEvents.LIGHTNING_BOLT_THUNDER,
                  SoundSource.WEATHER,
                  3.0F,
                  0.8F + random.nextFloat() * 0.3F,
                  false
               );
            }
         }
      } catch (RuntimeException var24) {
         failed = true;
      }
   }

   private static void spawnSeasonLeaves(
      ClientLevel level,
      RandomSource random,
      WorldSeason season,
      double px,
      double py,
      double pz,
      float density,
      float windX,
      float windZ,
      boolean precipitating
   ) {
      float perTick = switch (season) {
         case AUTUMN -> 3.0F;
         case SPRING -> 2.0F;
         case WINTER -> precipitating ? 0.0F : 2.0F;
         default -> 0.0F;
      };
      for (int i = roll(random, perTick * density); i > 0; i--) {
         double x = px + (random.nextDouble() - 0.5) * 2.0 * RADIUS;
         double z = pz + (random.nextDouble() - 0.5) * 2.0 * RADIUS;
         double y = py + 3.0 + random.nextDouble() * 6.0;
         if (level.canSeeSky(BlockPos.containing(x, y, z))) {
            ParticleOptions options = switch (season) {
               case AUTUMN -> ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, AUTUMN_LEAF_COLORS[random.nextInt(AUTUMN_LEAF_COLORS.length)]);
               case SPRING -> ParticleTypes.CHERRY_LEAVES;
               default -> ParticleTypes.SNOWFLAKE;
            };
            level.addParticle(options, x, y, z, windX, -0.02, windZ);
         }
      }
   }

   private static int roll(RandomSource random, float perTick) {
      int whole = (int)perTick;
      return whole + (random.nextFloat() < perTick - (float)whole ? 1 : 0);
   }
}
