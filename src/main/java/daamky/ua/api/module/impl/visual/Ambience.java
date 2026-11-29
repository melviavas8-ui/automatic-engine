package daamky.ua.api.module.impl.visual;

import java.awt.Color;
import java.time.LocalDate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientLevel.ClientLevelData;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket.Type;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import com.mojang.blaze3d.pipeline.RenderTarget;
import daamky.ua.api.events.annotation.SubscribeEvent;
import daamky.ua.api.events.impl.PacketEvent;
import daamky.ua.api.events.impl.TickEvent;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.utils.render.post.heavenlywrath.HeavenlyWrathWorldRenderer;
import daamky.ua.utils.render.world.blackhole.BlackHoleSettings;
import daamky.ua.utils.render.world.blackhole.BlackHoleSkyRenderer;

public class Ambience extends Module {
   private static Ambience instance;
   private final ModeSetting mode = this.register(new ModeSetting("Mode", "World time mode.", "Day", "Day", "Midday", "Night", "Midnight", "Custom"));
   private final NumberSetting customTime = this.register(new NumberSetting("Time", "Custom day time.", 1000.0, 0.0, 24000.0, 100.0));
   private final ModeSetting weather = this.register(new ModeSetting("Weather", "Client weather override.", "Sunny", "Sunny", "Auto", "Rain", "Thunder", "Snow", "Fog"));
   private final NumberSetting weatherIntensity = this.register(
      new NumberSetting("Precipitation Intensity", "Controls the strength of client-side rain and snow.", 100.0, 0.0, 100.0, 5.0)
   );
   private final ModeSetting snowStyle = this.register(
      new ModeSetting("Snow Style", "Choose the snow fall profile.", "Falling", "Falling", "Blizzard")
   );
   private final NumberSetting autoInterval = this.register(
      new NumberSetting("Auto Interval", "Minutes between automatic weather changes.", 8.0, 2.0, 60.0, 1.0)
   );
   private final NumberSetting windStrength = this.register(
      new NumberSetting("Wind", "Wind strength for leaves, petals and snow.", 100.0, 0.0, 250.0, 10.0)
   );
   private final NumberSetting windDirection = this.register(new NumberSetting("Wind Direction", "Wind direction in degrees.", 315.0, 0.0, 345.0, 15.0));
   private final BooleanSetting storm = this.register(new BooleanSetting("Storm Sounds", "Distant thunder during thunderstorms.", true));
   private final NumberSetting fogRange = this.register(new NumberSetting("Fog Range", "Visibility distance in Fog weather.", 40.0, 12.0, 160.0, 4.0));
   private final NumberSetting mist = this.register(new NumberSetting("Mist", "How white the Fog weather looks.", 100.0, 0.0, 200.0, 5.0));
   private final NumberSetting haze = this.register(new NumberSetting("Haze", "Warm haze in Fog weather.", 100.0, 0.0, 200.0, 5.0));
   private final BooleanSetting seasons = this.register(
      new BooleanSetting("Seasons", "Seasonal foliage colors, particles and daylight tint.", false)
   );
   private final ModeSetting seasonMode = this.register(
      new ModeSetting("Season", "Season to display.", "Autumn", "Winter", "Spring", "Summer", "Autumn", "Calendar", "Cycle")
   );
   private final NumberSetting seasonCycle = this.register(new NumberSetting("Season Cycle", "Minutes per season in Cycle mode.", 20.0, 2.0, 120.0, 1.0));
   private final BooleanSetting seasonFoliage = this.register(new BooleanSetting("Season Foliage", "Tint grass and leaves by season.", true));
   private final BooleanSetting seasonLeaves = this.register(
      new BooleanSetting("Falling Leaves", "Falling leaves in autumn, petals in spring, snowflakes in winter.", true)
   );
   private final BooleanSetting seasonFireflies = this.register(new BooleanSetting("Fireflies", "Fireflies on summer nights.", true));
   private final BooleanSetting seasonPollen = this.register(new BooleanSetting("Pollen", "Floating pollen in spring and summer.", true));
   private final BooleanSetting seasonDaylight = this.register(new BooleanSetting("Season Daylight", "Seasonal tint of the fog and horizon.", true));
   private final NumberSetting seasonDensity = this.register(new NumberSetting("Season Density", "Amount of season particles.", 100.0, 10.0, 300.0, 10.0));
   private final BooleanSetting seasonGround = this.register(new BooleanSetting("Season Ground", "Snow cover on grass and leaves in winter.", true));
   private final NumberSetting snowCover = this.register(
      new NumberSetting("Snow Cover", "How white grass and leaves get in snow, 100 = fully white.", 70.0, 0.0, 100.0, 5.0)
   );
   private final NumberSetting saturation = this.register(new NumberSetting("Saturation", "World saturation multiplier offset.", 0.0, -1.0, 1.0, 0.05));
   private final NumberSetting brightness = this.register(new NumberSetting("Brightness", "World brightness offset.", 0.0, -1.0, 1.0, 0.05));
   private final NumberSetting light = this.register(new NumberSetting("Light", "World light boost, 0 = as in game.", 0.0, 0.0, 100.0, 5.0));
   private final NumberSetting colors = this.register(new NumberSetting("Colors", "World color strength, 100 = as in game.", 100.0, 0.0, 200.0, 5.0));
   private final BooleanSetting customFog = this.register(new BooleanSetting("Custom Fog", "Use custom fog color.", false));
   private final ColorSetting customFogColor = this.register(new ColorSetting("Fog Color", "Custom fog color.", new Color(247, 133, 255)));
   private final NumberSetting customFogDensity = this.register(new NumberSetting("Fog Density", "Custom fog thickness.", 2.0, 0.1, 8.0, 0.1));
   private final NumberSetting fogDistance = this.register(new NumberSetting("Fog Distance", "Visibility distance with Custom Fog.", 80.0, 10.0, 255.0, 5.0));
   private final BooleanSetting hideClouds = this.register(new BooleanSetting("No Clouds", "Hide vanilla clouds.", false));
   private final NumberSetting cloudDensity = this.register(new NumberSetting("Cloud Density", "Cloud opacity, 100 = as in game.", 100.0, 0.0, 100.0, 5.0));
   private final NumberSetting starBrightness = this.register(new NumberSetting("Star Brightness", "Star brightness, 100 = as in game.", 100.0, 0.0, 200.0, 5.0));
   private final BooleanSetting customSky = this.register(new BooleanSetting("Custom Sky", "Use shader sky waves.", true));
   private final ModeSetting customSkyMode = this.register(
      new ModeSetting("Sky Mode", "Custom sky shader style.", "Aurora", "Aurora", "Nebula", "Heavenly Wrath", "Black Hole")
   );
   private final ColorSetting customSkyColor = this.register(new ColorSetting("Sky Color", "Base color for shader sky waves.", new Color(174, 55, 62, 255)));
   private final NumberSetting customSkySpeed = this.register(new NumberSetting("Sky Speed", "Shader sky animation speed.", 0.45, 0.05, 2.0, 0.05));
   private final NumberSetting customSkyIntensity = this.register(
      new NumberSetting("Sky Intensity", "Shader sky brightness and contrast.", 1.0, 0.2, 2.5, 0.05)
   );
   private final BooleanSetting heavenlyWorldEffects = this.register(
      new BooleanSetting("World Lighting", "Tint terrain and cast moving cloud shadows in Heavenly Wrath mode.", true)
   );
   private final NumberSetting heavenlyShadowStrength = this.register(
      new NumberSetting("Cloud Shadows", "Strength of moving shadows on terrain.", 0.62, 0.0, 1.0, 0.02)
   );
   private final NumberSetting blackHoleOpacity = this.register(
      new NumberSetting("Black Hole Opacity", "How much of the vanilla sky is replaced.", 1.0, 0.0, 1.0, 0.02)
   );
   private final NumberSetting blackHoleSize = this.register(new NumberSetting("Black Hole Size", "Apparent size of the black hole.", 1.35, 0.35, 2.5, 0.05));
   private final NumberSetting blackHoleBearing = this.register(
      new NumberSetting("Black Hole Bearing", "Compass direction of the black hole.", 0.0, 0.0, 360.0, 1.0)
   );
   private final NumberSetting blackHoleElevation = this.register(
      new NumberSetting("Black Hole Elevation", "Height above the horizon.", 12.0, -20.0, 70.0, 1.0)
   );
   private final NumberSetting blackHoleSpin = this.register(new NumberSetting("Black Hole Spin", "Accretion disk animation speed.", 1.0, 0.0, 4.0, 0.05));
   private final NumberSetting blackHoleBrightness = this.register(
      new NumberSetting("Black Hole Brightness", "Accretion disk brightness.", 1.0, 0.2, 3.0, 0.05)
   );
   private final ColorSetting blackHoleInnerColor = this.register(new ColorSetting("Black Hole Inner", "Inner accretion disk color.", new Color(255, 246, 214)));
   private final ColorSetting blackHoleOuterColor = this.register(new ColorSetting("Black Hole Outer", "Outer accretion disk color.", new Color(255, 92, 16)));
   private final ColorSetting blackHoleSpaceColor = this.register(new ColorSetting("Black Hole Space", "Space background color.", new Color(26, 10, 24)));
   private static final long START_MILLIS = System.currentTimeMillis();
   private long autoBucket = Long.MIN_VALUE;
   private String autoWeather = "Sunny";
   private int seasonSignature = Integer.MIN_VALUE;
   private float snowLevel;
   private int snowStep;
   private boolean weatherOverrideActive;
   private boolean cachedServerRaining;
   private float cachedServerRainLevel;
   private float cachedServerThunderLevel;
   private ClientLevel weatherSnapshotLevel;

   public Ambience() {
      super("World Tweaks", "Client-side weather, seasons, sky and world atmosphere.", ModuleCategory.WORLD);
      this.customTime.visibleWhen(() -> this.mode.is("Custom"));
      this.weatherIntensity.visibleWhen(() -> !this.weather.is("Sunny") && !this.weather.is("Fog"));
      this.autoInterval.visibleWhen(() -> this.weather.is("Auto"));
      this.storm.visibleWhen(() -> this.weather.is("Thunder") || this.weather.is("Auto"));
      this.fogRange.visibleWhen(() -> this.weather.is("Fog") || this.weather.is("Auto"));
      this.mist.visibleWhen(() -> this.weather.is("Fog") || this.weather.is("Auto"));
      this.haze.visibleWhen(() -> this.weather.is("Fog") || this.weather.is("Auto"));
      this.seasonMode.visibleWhen(this.seasons::getValue);
      this.seasonCycle.visibleWhen(() -> this.seasons.getValue() && this.seasonMode.is("Cycle"));
      this.seasonFoliage.visibleWhen(this.seasons::getValue);
      this.seasonLeaves.visibleWhen(this.seasons::getValue);
      this.seasonFireflies.visibleWhen(this.seasons::getValue);
      this.seasonPollen.visibleWhen(this.seasons::getValue);
      this.seasonDaylight.visibleWhen(this.seasons::getValue);
      this.seasonDensity.visibleWhen(this.seasons::getValue);
      this.seasonGround.visibleWhen(this.seasons::getValue);
      this.snowCover.visibleWhen(() -> this.seasons.getValue() || this.weather.is("Snow") || this.weather.is("Auto"));
      this.fogDistance.visibleWhen(this.customFog::getValue);
      this.snowStyle.visibleWhen(() -> this.weather.is("Snow") || this.weather.is("Auto"));
      this.customFogColor.visibleWhen(this.customFog::getValue);
      this.customFogDensity.visibleWhen(this.customFog::getValue);
      this.customSkyMode.visibleWhen(this.customSky::getValue);
      this.customSkyColor.visibleWhen(() -> this.customSky.getValue() && !this.customSkyMode.is("Black Hole"));
      this.customSkySpeed.visibleWhen(() -> this.customSky.getValue() && !this.customSkyMode.is("Black Hole"));
      this.customSkyIntensity.visibleWhen(() -> this.customSky.getValue() && !this.customSkyMode.is("Black Hole"));
      this.heavenlyWorldEffects.visibleWhen(this::isHeavenlyWrathModeSelected);
      this.heavenlyShadowStrength.visibleWhen(() -> this.isHeavenlyWrathModeSelected() && this.heavenlyWorldEffects.getValue());
      this.blackHoleOpacity.visibleWhen(this::isBlackHoleModeSelected);
      this.blackHoleSize.visibleWhen(this::isBlackHoleModeSelected);
      this.blackHoleBearing.visibleWhen(this::isBlackHoleModeSelected);
      this.blackHoleElevation.visibleWhen(this::isBlackHoleModeSelected);
      this.blackHoleSpin.visibleWhen(this::isBlackHoleModeSelected);
      this.blackHoleBrightness.visibleWhen(this::isBlackHoleModeSelected);
      this.blackHoleInnerColor.visibleWhen(this::isBlackHoleModeSelected);
      this.blackHoleOuterColor.visibleWhen(this::isBlackHoleModeSelected);
      this.blackHoleSpaceColor.visibleWhen(this::isBlackHoleModeSelected);
      instance = this;
   }

   public static Ambience getInstance() {
      return instance;
   }

   public float getBrightnessValue() {
      float boost = this.light.getFloat() / 100.0F;
      float offset = this.brightness.getFloat();
      return boost > 0.005F ? Math.max(offset, boost) : offset;
   }

   public float getSaturationFactor() {
      return Math.clamp((1.0F + this.saturation.getFloat()) * (this.colors.getFloat() / 100.0F), 0.0F, 2.0F);
   }

   public boolean hasCustomFog() {
      return this.isEnabled() && this.customFog.getValue();
   }

   public int getCustomFogColor() {
      return this.customFogColor.getValue().getRGB();
   }

   public float getCustomFogDensity() {
      return this.customFogDensity.getFloat();
   }

   public boolean shouldHideClouds() {
      return this.isEnabled() && (this.hideClouds.getValue() || this.hasBlackHoleSky());
   }

   public boolean hasCustomSky() {
      return this.isEnabled() && this.customSky.getValue() && !this.customSkyMode.is("Black Hole");
   }

   public boolean hasBlackHoleSky() {
      return this.isEnabled() && this.customSky.getValue() && this.customSkyMode.is("Black Hole") && !BlackHoleSkyRenderer.isDisabledAfterError();
   }

   public boolean shouldHideVanillaSky() {
      return this.hasBlackHoleSky() && this.blackHoleOpacity.getFloat() >= 0.999F;
   }

   public void renderBlackHole(RenderTarget target, Matrix4fc projectionMatrix, Matrix4fc viewMatrix) {
      if (this.hasBlackHoleSky() && target != null && !(this.blackHoleOpacity.getFloat() <= 0.0F)) {
         BlackHoleSkyRenderer.render(target, projectionMatrix, viewMatrix, this.buildBlackHoleSettings());
      }
   }

   public int getCustomSkyColor() {
      return this.customSkyColor.getValue().getRGB();
   }

   public float getCustomSkySpeed() {
      return this.customSkySpeed.getFloat();
   }

   public float getCustomSkyIntensity() {
      return this.customSkyIntensity.getFloat();
   }

   public boolean hasHeavenlyWrathWorldEffects() {
      return this.isEnabled()
         && this.customSky.getValue()
         && this.customSkyMode.is("Heavenly Wrath")
         && this.heavenlyWorldEffects.getValue()
         && !HeavenlyWrathWorldRenderer.isDisabledAfterError();
   }

   public float getHeavenlyShadowStrength() {
      return this.heavenlyShadowStrength.getFloat();
   }

   public int getCustomSkyModeId() {
      String var1 = this.customSkyMode.getValue();

      return switch (var1) {
         case "Nebula" -> 1;
         case "Void" -> 2;
         case "Prism" -> 3;
         case "Storm" -> 4;
         case "Heavenly Wrath" -> 5;
         default -> 0;
      };
   }

   public String getWeatherModeName() {
      return this.activeWeather();
   }

   public boolean hasSeasonFoliage() {
      return this.isEnabled() && this.seasons.getValue() && this.seasonFoliage.getValue();
   }

   public WorldSeason getCurrentSeason() {
      return switch (this.seasonMode.getValue()) {
         case "Winter" -> WorldSeason.WINTER;
         case "Spring" -> WorldSeason.SPRING;
         case "Summer" -> WorldSeason.SUMMER;
         case "Calendar" -> WorldSeason.fromMonth(LocalDate.now().getMonthValue());
         case "Cycle" -> {
            long length = Math.max(1L, (long)(this.seasonCycle.getFloat() * 60000.0F));
            yield WorldSeason.values()[(int)Math.floorMod((System.currentTimeMillis() - START_MILLIS) / length, 4L)];
         }
         default -> WorldSeason.AUTUMN;
      };
   }

   /** 0..1 white tint amount for grass and leaves (snow on the ground). */
   public float getSnowAmount() {
      return this.isEnabled() ? (float)this.snowStep / 4.0F * (this.snowCover.getFloat() / 100.0F) : 0.0F;
   }

   public float getCloudOpacity() {
      return this.isEnabled() ? Math.clamp(this.cloudDensity.getFloat() / 100.0F, 0.0F, 1.0F) : 1.0F;
   }

   public float getStarScale() {
      return this.starBrightness.getFloat() / 100.0F;
   }

   public boolean hasWeatherFog() {
      return this.isEnabled() && this.isWeather("Fog");
   }

   /** Distance cap for vanilla fog in blocks, or -1 when nothing limits it. */
   public float getVanillaFogLimit() {
      if (!this.isEnabled()) {
         return -1.0F;
      } else {
         float limit = this.hasWeatherFog() ? this.fogRange.getFloat() : -1.0F;
         if (this.customFog.getValue()) {
            float distance = this.fogDistance.getFloat();
            limit = limit < 0.0F ? distance : Math.min(limit, distance);
         }

         return limit;
      }
   }

   /** Fog color for weather fog (mist, haze) and the seasonal daylight tint. */
   public Vector4f adjustFogColor(Vector4f color) {
      if (!this.isEnabled() || color == null) {
         return color;
      } else {
         float r = color.x;
         float g = color.y;
         float b = color.z;
         if (this.hasWeatherFog()) {
            float mistAmount = Math.clamp(this.mist.getFloat() / 100.0F * 0.55F, 0.0F, 0.85F);
            r += (0.8F - r) * mistAmount;
            g += (0.82F - g) * mistAmount;
            b += (0.85F - b) * mistAmount;
            float hazeAmount = Math.clamp(this.haze.getFloat() / 100.0F * 0.22F, 0.0F, 0.5F);
            r += (1.0F - r) * hazeAmount;
            g += (0.88F - g) * hazeAmount;
            b += (0.7F - b) * hazeAmount;
         }

         if (this.seasons.getValue() && this.seasonDaylight.getValue()) {
            int tint = this.getCurrentSeason().getFogTint();
            r += ((float)(tint >> 16 & 0xFF) / 255.0F - r) * 0.1F;
            g += ((float)(tint >> 8 & 0xFF) / 255.0F - g) * 0.1F;
            b += ((float)(tint & 0xFF) / 255.0F - b) * 0.1F;
         }

         return new Vector4f(r, g, b, color.w);
      }
   }

   public long getInternalTime() {
      if (this.mode.is("Day")) {
         return 1000L;
      } else if (this.mode.is("Midday")) {
         return 6000L;
      } else if (this.mode.is("Night")) {
         return 13000L;
      } else {
         return this.mode.is("Midnight") ? 18000L : (long)this.customTime.getValue().doubleValue();
      }
   }

   public void syncWeather(ClientLevel level, ClientLevelData levelData) {
      if (level != null && levelData != null) {
         if (this.weatherSnapshotLevel != level) {
            this.clearWeatherSnapshot();
         }

         if (!this.weatherOverrideActive) {
            this.cachedServerRaining = levelData.isRaining();
            this.cachedServerRainLevel = level.getRainLevel(1.0F);
            this.cachedServerThunderLevel = level.getThunderLevel(1.0F);
            this.weatherOverrideActive = true;
            this.weatherSnapshotLevel = level;
         }

         float intensity = this.getEffectivePrecipitationIntensity();
         boolean raining = this.shouldForcePrecipitation() && intensity > 0.0F;
         levelData.setRaining(raining);
         level.setRainLevel(raining ? intensity : 0.0F);
         level.setThunderLevel(this.isWeather("Thunder") ? Math.min(1.0F, intensity) : 0.0F);
      } else {
         this.clearWeatherSnapshot();
      }
   }

   public Precipitation getForcedPrecipitation() {
      if (!this.isEnabled()) {
         return null;
      } else if (this.getEffectivePrecipitationIntensity() <= 0.0F || this.isWeather("Sunny") || this.isWeather("Fog")) {
         return Precipitation.NONE;
      } else if (this.isWeather("Snow")) {
         return Precipitation.SNOW;
      } else {
         return !this.isWeather("Rain") && !this.isWeather("Thunder") ? Precipitation.NONE : Precipitation.RAIN;
      }
   }

   public boolean shouldForceSnow() {
      return this.getForcedPrecipitation() == Precipitation.SNOW;
   }

   @Override
   protected void onDisable() {
      boolean hadSnow = this.snowStep != 0;
      this.snowLevel = 0.0F;
      this.snowStep = 0;
      if (hadSnow || this.seasonSignature != -1 && this.seasonSignature != Integer.MIN_VALUE) {
         this.seasonSignature = Integer.MIN_VALUE;
         this.rebuildChunks();
      }

      BlackHoleSkyRenderer.clear();
      HeavenlyWrathWorldRenderer.clear();
      ClientLevel var2 = mc.level;
      if (var2 instanceof ClientLevel) {
         this.restoreWeather(var2, var2.getLevelData());
      } else {
         this.clearWeatherSnapshot();
      }
   }

   @SubscribeEvent
   private void onPacket(PacketEvent event) {
      if (event.isReceive()) {
         if (event.getPacket() instanceof ClientboundSetTimePacket && this.isEnabled()) {
            event.cancel();
         } else if (event.getPacket() instanceof ClientboundGameEventPacket packet) {
            Type type = packet.getEvent();
            if (isWeatherPacket(type)) {
               this.updateCachedWeather(packet);
               if (this.isEnabled()) {
                  event.cancel();
               }
            }
         }
      }
   }

   private boolean isWeather(String name) {
      return this.activeWeather().equals(name);
   }

   private String activeWeather() {
      String selected = this.weather.getValue();
      if (!"Auto".equals(selected)) {
         return selected;
      } else {
         long interval = Math.max(1L, (long)(this.autoInterval.getFloat() * 60000.0F));
         long bucket = (System.currentTimeMillis() - START_MILLIS) / interval;
         if (bucket != this.autoBucket) {
            this.autoBucket = bucket;
            this.autoWeather = this.pickAutoWeather(bucket);
         }

         return this.autoWeather;
      }
   }

   private String pickAutoWeather(long bucket) {
      // weights: Sunny, Rain, Thunder, Snow, Fog
      int[] weights = switch (this.seasonForAuto()) {
         case WINTER -> new int[]{35, 10, 0, 45, 10};
         case SPRING -> new int[]{40, 40, 10, 0, 10};
         case SUMMER -> new int[]{60, 15, 15, 0, 10};
         case AUTUMN -> new int[]{30, 40, 10, 0, 20};
      };
      String[] names = new String[]{"Sunny", "Rain", "Thunder", "Snow", "Fog"};
      java.util.Random random = new java.util.Random(bucket * -7046029254386353131L ^ 118049640925L);
      int total = 0;
      for (int weight : weights) {
         total += weight;
      }

      int roll = random.nextInt(Math.max(total, 1));
      for (int i = 0; i < weights.length; i++) {
         roll -= weights[i];
         if (roll < 0) {
            return names[i];
         }
      }

      return "Sunny";
   }

   private WorldSeason seasonForAuto() {
      return this.seasons.getValue() ? this.getCurrentSeason() : WorldSeason.fromMonth(LocalDate.now().getMonthValue());
   }

   private void rebuildChunks() {
      if (mc.levelRenderer != null && mc.level != null) {
         mc.levelRenderer.allChanged();
      }
   }

   @Override
   protected void onEnable() {
      super.onEnable();
      WorldTweaksEffects.reset();
      this.seasonSignature = Integer.MIN_VALUE;
      this.snowLevel = 0.0F;
      this.snowStep = 0;
   }

   @SubscribeEvent
   private void onTick(TickEvent.Post event) {
      if (this.isEnabled() && mc.level != null && mc.player != null) {
         boolean seasonsOn = this.seasons.getValue();
         WorldSeason season = seasonsOn ? this.getCurrentSeason() : null;
         int signature = season == null ? -1 : season.ordinal() * 2 + (this.seasonFoliage.getValue() ? 1 : 0);
         if (signature != this.seasonSignature) {
            this.seasonSignature = signature;
            this.rebuildChunks();
         }

         boolean winterGround = season == WorldSeason.WINTER && this.seasonGround.getValue();
         if (winterGround) {
            this.snowLevel = 1.0F;
         } else {
            this.snowLevel = Math.clamp(this.snowLevel + (this.isWeather("Snow") ? 0.0011F : -0.00055F), 0.0F, 1.0F);
         }

         int snowStepNow = Math.round(this.snowLevel * 4.0F);
         if (snowStepNow != this.snowStep) {
            this.snowStep = snowStepNow;
            this.rebuildChunks();
         }

         float windScale = this.windStrength.getFloat() / 100.0F * 0.035F;
         double windAngle = Math.toRadians(this.windDirection.getValue());
         String activeWeather = this.activeWeather();
         WorldTweaksEffects.tick(
            mc,
            season,
            this.seasonLeaves.getValue(),
            this.seasonFireflies.getValue(),
            this.seasonPollen.getValue(),
            this.seasonDensity.getFloat() / 100.0F,
            (float)(-Math.sin(windAngle)) * windScale,
            (float)Math.cos(windAngle) * windScale,
            activeWeather,
            this.storm.getValue(),
            this.getInternalTime(),
            this.shouldForcePrecipitation() && this.getEffectivePrecipitationIntensity() > 0.0F
         );
      }
   }

   private boolean shouldForcePrecipitation() {
      return this.isWeather("Rain") || this.isWeather("Thunder") || this.isWeather("Snow");
   }

   private float getEffectivePrecipitationIntensity() {
      float intensity = this.weatherIntensity.getFloat() / 100.0F;
      if (this.isWeather("Snow") && this.snowStyle.is("Blizzard")) {
         intensity *= 1.5F;
      }
      return Math.clamp(intensity, 0.0F, 1.0F);
   }

   private boolean isBlackHoleModeSelected() {
      return this.customSky.getValue() && this.customSkyMode.is("Black Hole");
   }

   private boolean isHeavenlyWrathModeSelected() {
      return this.customSky.getValue() && this.customSkyMode.is("Heavenly Wrath");
   }

   private BlackHoleSettings buildBlackHoleSettings() {
      double yaw = Math.toRadians(this.blackHoleBearing.getValue());
      double pitch = Math.toRadians(this.blackHoleElevation.getValue());
      float directionX = (float)(-Math.sin(yaw) * Math.cos(pitch));
      float directionY = (float)Math.sin(pitch);
      float directionZ = (float)(Math.cos(yaw) * Math.cos(pitch));
      float cameraDistance = (float)(22.0 / Math.max(0.2, this.blackHoleSize.getValue()));
      Color hot = this.blackHoleInnerColor.getValue();
      Color cold = this.blackHoleOuterColor.getValue();
      Color space = this.blackHoleSpaceColor.getValue();
      return new BlackHoleSettings(
         directionX,
         directionY,
         directionZ,
         cameraDistance,
         (float)hot.getRed() / 255.0F,
         (float)hot.getGreen() / 255.0F,
         (float)hot.getBlue() / 255.0F,
         2.7F,
         (float)cold.getRed() / 255.0F,
         (float)cold.getGreen() / 255.0F,
         (float)cold.getBlue() / 255.0F,
         13.0F,
         1.0F,
         0.69F,
         0.29F,
         1.0F,
         (float)space.getRed() / 255.0F,
         (float)space.getGreen() / 255.0F,
         (float)space.getBlue() / 255.0F,
         0.55F,
         this.blackHoleSpin.getFloat(),
         0.6F,
         (float)Math.toRadians(1.0),
         this.blackHoleOpacity.getFloat(),
         120.0F,
         this.blackHoleBrightness.getFloat(),
         0.35F,
         0.14F,
         1.0F,
         1.15F
      );
   }

   private void restoreWeather(ClientLevel level, ClientLevelData levelData) {
      if (this.weatherOverrideActive) {
         levelData.setRaining(this.cachedServerRaining);
         level.setRainLevel(this.cachedServerRainLevel);
         level.setThunderLevel(this.cachedServerThunderLevel);
         this.clearWeatherSnapshot();
      }
   }

   private void clearWeatherSnapshot() {
      this.weatherOverrideActive = false;
      this.weatherSnapshotLevel = null;
   }

   private void updateCachedWeather(ClientboundGameEventPacket packet) {
      Type type = packet.getEvent();
      if (type == ClientboundGameEventPacket.START_RAINING) {
         this.cachedServerRaining = true;
         this.cachedServerRainLevel = Math.max(this.cachedServerRainLevel, 1.0F);
      } else if (type == ClientboundGameEventPacket.STOP_RAINING) {
         this.cachedServerRaining = false;
         this.cachedServerRainLevel = 0.0F;
         this.cachedServerThunderLevel = 0.0F;
      } else if (type == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE) {
         this.cachedServerRainLevel = Math.clamp(packet.getParam(), 0.0F, 1.0F);
         this.cachedServerRaining = this.cachedServerRainLevel > 1.0E-4F;
      } else {
         if (type == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE) {
            this.cachedServerThunderLevel = Math.clamp(packet.getParam(), 0.0F, 1.0F);
         }
      }
   }

   private static boolean isWeatherPacket(Type type) {
      return type == ClientboundGameEventPacket.START_RAINING
         || type == ClientboundGameEventPacket.STOP_RAINING
         || type == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE
         || type == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE;
   }
}
