package io.github.notenoughmail.kubejstfc.blocks.sub;

import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.client.ModelGenerator;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.util.Cast;
import io.github.notenoughmail.kubejstfc.KubeJSTFC;
import io.github.notenoughmail.kubejstfc.util.DelayedBuilder;
import io.github.notenoughmail.kubejstfc.util.LootUtil;
import io.github.notenoughmail.kubejstfc.util.ModelUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.BiConsumer;

// TODO: Test
public class PottedPlantBuilder extends BlockBuilder {

    public static final ResourceLocation POT_CROSS = KubeJSTFC.mc("block/flower_pot_cross");

    public static DelayedBuilder.NullCapable<PottedPlantBuilder> pot(BlockBuilder parent, BiConsumer<ModelGenerator, Map<String, String>> defModel) {
        return new DelayedBuilder.NullCapable<>(
                i -> new PottedPlantBuilder(i, parent, defModel),
                () -> parent.id.withSuffix("_pot")
        );
    }

    private static final FlowerPotBlock FLOWER_POT = Cast.to(Blocks.FLOWER_POT);

    public transient final BlockBuilder parent;
    public transient final BiConsumer<ModelGenerator, Map<String, String>> defModel;

    public PottedPlantBuilder(ResourceLocation id, BlockBuilder parent, BiConsumer<ModelGenerator, Map<String, String>> defModel) {
        super(id);
        this.parent = parent;
        this.defModel = defModel;
        itemBuilder = null;
    }

    @Override
    public Block createObject() {
        FLOWER_POT.addPlant(parent.id, this);
        return new FlowerPotBlock(() -> FLOWER_POT, parent, createProperties());
    }

    @Nullable
    @Override
    public LootTable generateLootTable(KubeDataGenerator generator) {
        return LootUtil.fullTable(drops, b -> {
            LootUtil.pool(b, p -> {
                LootUtil.survivesExplosion(p);
                p.add(LootItem.lootTableItem(Blocks.FLOWER_POT));
            });
            LootUtil.pool(b, p -> {
                LootUtil.survivesExplosion(p);
                p.add(LootItem.lootTableItem(parent.get()));
            });
        });
    }

    @Override
    protected void generateBlockModels(KubeAssetGenerator generator) {
        ModelUtil.ifNotDefined(generator, this, g -> defModel.accept(g, textures));
    }
}
