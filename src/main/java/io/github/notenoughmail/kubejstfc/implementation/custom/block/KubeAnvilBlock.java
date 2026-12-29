package io.github.notenoughmail.kubejstfc.implementation.custom.block;

import io.github.notenoughmail.kubejstfc.util.Assistant;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.devices.AnvilBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class KubeAnvilBlock extends AnvilBlock {

    private final float itemOffset;
    private final VoxelShape xShape, zShape;

    public KubeAnvilBlock(ExtendedProperties properties, int tier, float itemOffset, VoxelShape xShape, @Nullable VoxelShape zShape) {
        super(properties, tier);
        this.itemOffset = itemOffset;
        this.xShape = xShape;
        this.zShape = zShape == null ? Assistant.rotateAroundY(xShape) : zShape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? xShape : zShape;
    }

    public float itemOffset() {
        return itemOffset;
    }

    private static VoxelShape rotateShape(VoxelShape shape) {
        if (shape.isEmpty())
            return Shapes.empty();

        final List<VoxelShape> parts = new ArrayList<>();
        shape.forAllBoxes((x0, y0, z0, x1, y1, z1) -> parts.add(Shapes.box(z0, y0, x0, z1, y1, x1)));
        final VoxelShape base = parts.removeFirst();
        if (parts.isEmpty())
            return base;

        return parts.stream().reduce(base, Shapes::or);
    }
}
