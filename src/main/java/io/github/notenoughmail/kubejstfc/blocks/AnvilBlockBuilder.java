package io.github.notenoughmail.kubejstfc.blocks;

import dev.latvian.mods.kubejs.client.VariantBlockStateGenerator;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.registry.ModelledBuilderBase;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import io.github.notenoughmail.kubejstfc.KubeJSTFC;
import io.github.notenoughmail.kubejstfc.builders.block.ExtendedPropertiesBlockBuilder;
import io.github.notenoughmail.kubejstfc.implementation.custom.block.KubeAnvilBlock;
import io.github.notenoughmail.kubejstfc.registry.BuilderRefs;
import io.github.notenoughmail.kubejstfc.util.Assistant;
import io.github.notenoughmail.kubejstfc.util.ModelUtil;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.devices.AnvilBlock;
import net.dries007.tfc.common.blocks.rock.RockAnvilBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;

@ReturnsSelf
@SuppressWarnings("unused")
public class AnvilBlockBuilder extends ExtendedPropertiesBlockBuilder {

    public transient int tier;
    public transient boolean rockAnvil;
    public transient float itemOffset;

    public AnvilBlockBuilder(ResourceLocation i) {
        super(i);
        tier = 0;
        rockAnvil = false;
        itemOffset = 11f / 16f;
        BuilderRefs.hackBlockEntity(TFCBlockEntities.ANVIL, this);
        Assistant.singleTag(this, TFCTags.Items.ANVILS);
    }

    @Override
    public ModelledBuilderBase<Block> texture(String tex) {
        return texture(ModelUtil.PARTICLE_ALL_TEXTURE_KEYS, tex);
    }

    @Info("Sets the tier of recipes the anvil can perform")
    public AnvilBlockBuilder tier(int i) {
        tier = i;
        return this;
    }

    @Info("The height of the item, in the range [0, 1], the rendered items sits on the block")
    public AnvilBlockBuilder itemHeight(float height) {
        itemOffset = Mth.clamp(height, 0, 1);
        return this;
    }

    @Info("Adjusts the item height and hitbox to that of rock anvils")
    public AnvilBlockBuilder rockAnvil() {
        rockAnvil = true;
        return itemHeight(14f / 16f);
    }

    @Override
    public ExtendedProperties createExtendedProperties() {
        return super.createExtendedProperties()
                .blockEntity(TFCBlockEntities.ANVIL);
    }

    @Override
    public Block createObject() {
        return new KubeAnvilBlock(
                createExtendedProperties(),
                tier,
                itemOffset,
                rockAnvil ?
                        RockAnvilBlock.SHAPE :
                        Assistant.shape(this, AnvilBlock.SHAPE_X),
                rockAnvil ?
                        RockAnvilBlock.SHAPE :
                        customShape.isEmpty() ?
                                AnvilBlock.SHAPE_Z :
                                null
        );
    }

    @Override
    protected void generateBlockState(VariantBlockStateGenerator bs) {
        final ResourceLocation m = ModelUtil.plainModel(this);
        bs.variant("facing=north", v -> v.model(m).y(90));
        bs.variant("facing=east", v -> v.model(m).y(180));
        bs.variant("facing=south", v -> v.model(m).y(270));
        bs.simpleVariant("facing=west", m);
    }

    @Override
    protected void generateBlockModels(KubeAssetGenerator generator) {
        ModelUtil.ifNotDefined(generator, this, m -> {
            m.parent(KubeJSTFC.tfc(rockAnvil ? "block/rock/anvil" : "block/anvil"));
            m.textures(textures);
        });
    }
}
