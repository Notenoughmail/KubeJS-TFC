package io.github.notenoughmail.kubejstfc.util.commands.impl;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.notenoughmail.kubejstfc.util.Printer;
import io.github.notenoughmail.kubejstfc.util.commands.KubeJSTFCCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;

import java.util.Arrays;

public interface CheckSpawn {

    static int check(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        final Holder<EntityType<?>> holder = ResourceArgument.getEntityType(ctx, "entity_type");
        final EntityType<?> entityType = holder.value();
        final ServerLevel level = ctx.getSource().getLevel();

        final BlockPos.MutableBlockPos pos = BlockPos.containing(ctx.getSource().getPosition()).mutable();
        while (!SpawnPlacements.isSpawnPositionOk(entityType, level, pos)) {
            pos.move(0, -1, 0);
        }

        final Printer printer = Printer
                .createWithHeader(
                        "Spawn check for %s at [%s, %s, %s]:".formatted(
                                holder.unwrapKey().orElseThrow().location(),
                                pos.getX(), pos.getY(), pos.getZ()
                        )
                )
                .appendStream(
                        Arrays.stream(MobSpawnType.values()),
                        (p, type) -> p.append(
                                type.name(),
                                SpawnPlacements.checkSpawnRules(entityType, level, type, pos, level.getRandom())
                        )
                )
                .newLine()
                .appendPlain("Note: Faunas that are fuzzy can cause spurious ")
                .appendRaw(false)
                .appendPlain(" values due to randomness");

        KubeJSTFCCommands.sysMsg(printer.getFormattedText(), ctx);
        return 1;
    }
}
