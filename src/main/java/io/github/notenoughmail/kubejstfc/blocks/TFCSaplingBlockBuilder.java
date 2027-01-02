package io.github.notenoughmail.kubejstfc.blocks;

import dev.latvian.mods.kubejs.block.BlockItemBuilder;
import dev.latvian.mods.kubejs.client.ModelGenerator;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import dev.latvian.mods.kubejs.registry.AdditionalObjectRegistry;
import dev.latvian.mods.kubejs.registry.ModelledBuilderBase;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.util.KubeResourceLocation;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import io.github.notenoughmail.kubejstfc.blocks.sub.PottedPlantBuilder;
import io.github.notenoughmail.kubejstfc.builders.block.ExtendedPropertiesBlockBuilder;
import io.github.notenoughmail.kubejstfc.registry.BuilderRefs;
import io.github.notenoughmail.kubejstfc.registry.RegistryWoodBuilder;
import io.github.notenoughmail.kubejstfc.util.Assistant;
import io.github.notenoughmail.kubejstfc.util.DelayedBuilder;
import io.github.notenoughmail.kubejstfc.util.IAcceptRegistryWoodBuilder;
import io.github.notenoughmail.kubejstfc.util.ModelUtil;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.wood.TFCSaplingBlock;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

// TODO: 2.1.x | Potted variant
@ReturnsSelf
public class TFCSaplingBlockBuilder extends ExtendedPropertiesBlockBuilder implements IAcceptRegistryWoodBuilder {

    private static final String[] TEXTURE_KEYS = { "particle", "cross" };

    public transient Supplier<Integer> growth;
    public transient TreeGrower treeGrower;
    public transient boolean sand;

    @Nullable
    public transient RegistryWoodBuilder wood;
    public transient final DelayedBuilder.NullCapable<PottedPlantBuilder> potted;

    public TFCSaplingBlockBuilder(ResourceLocation i) {
        super(i);
        growth = () -> 8;
        treeGrower = Wood.OAK.tree();
        sand = false;
        potted = PottedPlantBuilder.pot(this, (gen, tex) -> {
            gen.parent(PottedPlantBuilder.POT_CROSS);
            gen.textures(textures);
            gen.textures(tex);
        });
        BuilderRefs.hackBlockEntity(TFCBlockEntities.TICK_COUNTER, this);
    }

    @Override
    public ModelledBuilderBase<Block> texture(String tex) {
        return texture(TEXTURE_KEYS, tex);
    }

    @Info("Makes it so the sapling can be placed on sand")
    public TFCSaplingBlockBuilder placeableOnSand() {
        sand = true;
        return this;
    }

    @Info("Sets the number of days it takes for the sapling to grow")
    public TFCSaplingBlockBuilder growthDays(int i) {
        growth = () -> i;
        return this;
    }

    @Info("Sets the number of days, via a supplier, it takes for the sapling to grow")
    public TFCSaplingBlockBuilder growthDaysSupplier(Supplier<Integer> days) {
        growth = days;
        return this;
    }

    @Override
    public TFCSaplingBlockBuilder useRegistryWood(RegistryWoodBuilder builder) {
        builder.accept(this, Wood.BlockType.SAPLING);
        wood = builder;
        return this;
    }

    @Override
    public TFCSaplingBlockBuilder useTheseValuesForWood() {
        return applyValuesToWood(
                wood,
                w -> w
                        .treeGrower(treeGrower)
                        .ticksToGrowSupplier(growth)
        );
    }

    public TFCSaplingBlockBuilder potted(@Nullable Consumer<PottedPlantBuilder> pot) {
        return potted(null, pot);
    }

    public TFCSaplingBlockBuilder potted(@Nullable KubeResourceLocation id, @Nullable Consumer<PottedPlantBuilder> pot) {
        potted.accept(id, pot);
        return this;
    }

    @Info("Sets the tree feature of the sapling")
    public TFCSaplingBlockBuilder trees(
            float secondaryChance,
            @Nullable ResourceKey<ConfiguredFeature<?, ?>> tree,
            @Nullable ResourceKey<ConfiguredFeature<?, ?>> secondaryTree,
            @Nullable ResourceKey<ConfiguredFeature<?, ?>> megaTree,
            @Nullable ResourceKey<ConfiguredFeature<?, ?>> secondaryMegaTree,
            @Nullable ResourceKey<ConfiguredFeature<?, ?>> flowers,
            @Nullable ResourceKey<ConfiguredFeature<?, ?>> secondaryFlowers
    ) {
        treeGrower = new TreeGrower(
                id.toString(),
                secondaryChance,
                Optional.ofNullable(megaTree),
                Optional.ofNullable(secondaryMegaTree),
                Optional.ofNullable(tree),
                Optional.ofNullable(secondaryTree),
                Optional.ofNullable(flowers),
                Optional.ofNullable(secondaryFlowers)
        );
        return this;
    }

    @Info("Sets the singular tree feature of the sapling")
    public TFCSaplingBlockBuilder tree(ResourceKey<ConfiguredFeature<?, ?>> tree) {
        return trees(0.0F, tree, null, null, null, null, null);
    }

    @Override
    public Block createObject() {
        return new TFCSaplingBlock(
                wood == null ?
                        treeGrower :
                        wood.tree(),
                createExtendedProperties(),
                wood == null ?
                        growth :
                        wood.ticksToGrow(),
                sand
        );
    }

    @Override
    public void createAdditionalObjects(AdditionalObjectRegistry registry) {
        super.createAdditionalObjects(registry);
        Assistant.addBlock(registry, potted);
    }

    @Override
    protected ItemBuilder getOrCreateItemBuilder() {
        return this.itemBuilder == null ? (this.itemBuilder = new BlockItemBuilder(this.id) {
            @Override
            public Item createObject() {
                return new TFCSaplingBlock.TFCSaplingBlockItem(TFCSaplingBlockBuilder.this.get(), createItemProperties());
            }
        }) : this.itemBuilder;
    }

    @Override
    public ExtendedProperties createExtendedProperties() {
        return super.createExtendedProperties()
                .randomTicks()
                .blockEntity(TFCBlockEntities.TICK_COUNTER);
    }

    @Override
    protected void generateBlockModels(KubeAssetGenerator generator) {
        ModelUtil.ifNotDefined(generator, this, m -> {
            m.parent(ModelUtil.CROSS);
            m.textures(textures);
        });
    }

    @Override
    protected void generateItemModel(ModelGenerator m) {
        ModelUtil.basicItemModelGen(this, m);
    }
}
