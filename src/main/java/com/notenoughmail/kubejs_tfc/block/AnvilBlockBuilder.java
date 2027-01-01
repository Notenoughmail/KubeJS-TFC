package com.notenoughmail.kubejs_tfc.block;

import com.notenoughmail.kubejs_tfc.block.internal.ExtendedPropertiesBlockBuilder;
import com.notenoughmail.kubejs_tfc.util.RegistryUtils;
import com.notenoughmail.kubejs_tfc.util.ResourceUtils;
import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.client.VariantBlockStateGenerator;
import dev.latvian.mods.kubejs.generator.AssetJsonGenerator;
import dev.latvian.mods.kubejs.typings.Info;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.devices.AnvilBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("unused")
public class AnvilBlockBuilder extends ExtendedPropertiesBlockBuilder {

    public transient int tier;
    public transient Component inventoryName;
    public transient float itemOffset;

    public AnvilBlockBuilder(ResourceLocation i) {
        super(i);
        tier = 0;
        itemOffset = 11f / 16f;
        RegistryUtils.hackBlockEntity(TFCBlockEntities.ANVIL, this);
        tag(TFCTags.Items.ANVILS.location());
    }

    @Override
    public BlockBuilder textureAll(String tex) {
        texture("particle", tex);
        return texture("all", tex);
    }

    @Info("Sets the tier of recipes the anvil can perform")
    public AnvilBlockBuilder tier(int i) {
        tier = i;
        return this;
    }

    @Info("The vertical offset to render in-world items at")
    public AnvilBlockBuilder itemHeight(float height) {
        itemOffset = Mth.clamp(height, 0, 1);
        return this;
    }

    @Info("Sets the default name of the anvil screen")
    public AnvilBlockBuilder defaultName(Component name) {
        inventoryName = name;
        return this;
    }

    @Override
    public ExtendedProperties createExtendedProperties() {
        return super.createExtendedProperties()
                .blockEntity(TFCBlockEntities.ANVIL);
    }

    @Override
    public Block createObject() {
        return new AnvilBlockJS(createExtendedProperties(), tier, inventoryName, itemOffset);
    }

    @Override
    protected void generateBlockModelJsons(AssetJsonGenerator generator) {
        ResourceUtils.ifModelEmpty(generator, this, m -> {
            m.parent("tfc:block/anvil");
            m.textures(textures);
        });
    }

    @Override
    protected void generateBlockStateJson(VariantBlockStateGenerator bs) {
        final String m = ResourceUtils.plainModel(this);
        bs.variant("facing=north", v -> v.model(m).y(90));
        bs.variant("facing=east", v -> v.model(m).y(180));
        bs.variant("facing=south", v -> v.model(m).y(270));
        bs.simpleVariant("facing=west", m);
    }

    public static class AnvilBlockJS extends AnvilBlock {

        @Nullable
        private final Component defaultName;
        private final float itemOffset;

        public AnvilBlockJS(ExtendedProperties properties, int tier, @Nullable Component defaultName, float itemOffset) {
            super(properties, tier);
            this.defaultName = defaultName;
            this.itemOffset = itemOffset;
        }

        @Nullable
        public Component getDefaultName() {
            return defaultName;
        }

        public float getItemOffset() {
            return itemOffset;
        }
    }
}
