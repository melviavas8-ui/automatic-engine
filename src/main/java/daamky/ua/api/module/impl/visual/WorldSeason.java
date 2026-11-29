package daamky.ua.api.module.impl.visual;

/** Seasons used by the World Tweaks module (Seasons section). */
public enum WorldSeason {
   WINTER("Winter", 0xBFD8C8, 0.60F, 0xA9C4B8, 0.55F, 0xCFE3FF),
   SPRING("Spring", 0x7FD65C, 0.30F, 0x8FE070, 0.25F, 0xFFE8F4),
   SUMMER("Summer", 0x4FB02E, 0.25F, 0x3FA028, 0.25F, 0xFFF1C9),
   AUTUMN("Autumn", 0xB6A33A, 0.55F, 0xD2762A, 0.70F, 0xFFD9A8);

   private final String displayName;
   private final int grassTint;
   private final float grassBlend;
   private final int foliageTint;
   private final float foliageBlend;
   private final int fogTint;

   WorldSeason(String displayName, int grassTint, float grassBlend, int foliageTint, float foliageBlend, int fogTint) {
      this.displayName = displayName;
      this.grassTint = grassTint;
      this.grassBlend = grassBlend;
      this.foliageTint = foliageTint;
      this.foliageBlend = foliageBlend;
      this.fogTint = fogTint;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public int getFogTint() {
      return this.fogTint;
   }

   public int tintGrass(int base) {
      return blend(base, this.grassTint, this.grassBlend);
   }

   public int tintFoliage(int base) {
      return blend(base, this.foliageTint, this.foliageBlend);
   }

   public static WorldSeason fromMonth(int month) {
      if (month == 12 || month <= 2) {
         return WINTER;
      } else if (month <= 5) {
         return SPRING;
      } else {
         return month <= 8 ? SUMMER : AUTUMN;
      }
   }

   public static int blend(int base, int tint, float amount) {
      int r = (int)((float)(base >> 16 & 0xFF) * (1.0F - amount) + (float)(tint >> 16 & 0xFF) * amount);
      int g = (int)((float)(base >> 8 & 0xFF) * (1.0F - amount) + (float)(tint >> 8 & 0xFF) * amount);
      int b = (int)((float)(base & 0xFF) * (1.0F - amount) + (float)(tint & 0xFF) * amount);
      return base & 0xFF000000 | r << 16 | g << 8 | b;
   }
}
