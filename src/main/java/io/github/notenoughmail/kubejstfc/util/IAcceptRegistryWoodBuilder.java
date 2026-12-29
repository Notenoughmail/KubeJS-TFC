package io.github.notenoughmail.kubejstfc.util;

import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.util.Cast;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import io.github.notenoughmail.kubejstfc.registry.RegistryWoodBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

@ReturnsSelf
public interface IAcceptRegistryWoodBuilder {

    @Info("Makes the block use the properties of the given modifiable registry wood and associates the block with the wood with the appropriate block type")
    IAcceptRegistryWoodBuilder useRegistryWood(RegistryWoodBuilder builder);

    @Info("Makes the block apply values to the wood it is associated with")
    default IAcceptRegistryWoodBuilder useTheseValuesForWood() {
        return this;
    }

    @HideFromJS
    default <T extends IAcceptRegistryWoodBuilder> T applyValuesToWood(
            @Nullable RegistryWoodBuilder builder,
            Consumer<RegistryWoodBuilder> apply
    ) {
        if (builder == null)
            throw new IllegalArgumentException("Cannot apply values to wood before associating with a wood!");
        apply.accept(builder);
        return Cast.to(this);
    }
}
