package io.github.notenoughmail.kubejstfc.compat.worldjs.support;

import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import io.github.notenoughmail.kubejstfc.util.Assistant;
import io.github.notenoughmail.worldjs.util.Validations;
import net.dries007.tfc.world.chunkdata.ForestType;
import net.dries007.tfc.world.placement.ClimatePlacement;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@ReturnsSelf
public record ClimatePlacementBuilder(
        @Info("The minimum temperature")
        float minTemp,
        @Info("The maximum temperature")
        float maxTemp,
        @Info("The minimum groundwater")
        float minGroundwater,
        @Info("The maximum groundwater")
        float maxGroundwater,
        @Info("The minimum rain variance value")
        float minRainVariance,
        @Info("The maximum rain variance value")
        float maxRainVariance,
        @Info("If the rain variance sign should be ignored")
        boolean absoluteRainVariance,
        @Info("If values should be evaluated fuzzily")
        boolean fuzzy,
        @Info("If values should be evaluated before river influence")
        boolean ignoreRivers,
        @Info("The minimum forest density, in the range [0,)")
        int minForestDensity,
        @Info("The maximum forest density, in the range [0,)")
        int maxForestDensity,
        @Info("The minimum y-level")
        int minElevation,
        @Info("The maximum y-level")
        int maxElevation,
        @Info("The permitted forest types to spawn in")
        List<ForestType> forestTypes
) {

    public static final ClimatePlacementBuilder DEFAULT = new ClimatePlacementBuilder(
            Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY,
            -1F, 1F,
            false, false, false,
            0, 4,
            -64, 320,
            List.of()
    );

    private static String name(@Nullable String method, String param) {
        return method == null ?
                param :
                method + "." + param;
    }

    @HideFromJS
    public ClimatePlacement build(@Nullable String methodName) {
        return Assistant.validateClimatePlacement(new ClimatePlacement(
                minTemp, maxTemp,
                minGroundwater, maxGroundwater,
                minRainVariance, maxRainVariance,
                absoluteRainVariance,
                Validations.assertNonNegative(minForestDensity, name(methodName, "minForestDensity")),
                Validations.assertNonNegative(maxForestDensity, name(methodName, "maxForestDensity")),
                forestTypes,
                minElevation, maxElevation,
                fuzzy,
                ignoreRivers
        ));
    }
}
