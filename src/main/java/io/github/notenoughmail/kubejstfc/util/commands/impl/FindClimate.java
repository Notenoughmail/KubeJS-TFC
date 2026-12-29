package io.github.notenoughmail.kubejstfc.util.commands.impl;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.notenoughmail.kubejstfc.util.Assistant;
import io.github.notenoughmail.kubejstfc.util.Printer;
import io.github.notenoughmail.kubejstfc.util.commands.KubeJSTFCCommands;
import io.github.notenoughmail.kubejstfc.util.commands.OmittableRange;
import net.dries007.tfc.world.ChunkGeneratorExtension;
import net.dries007.tfc.world.chunkdata.ChunkData;
import net.dries007.tfc.world.chunkdata.ChunkDataGenerator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public interface FindClimate {

    static int find(CommandContext<CommandSourceStack> ctx) {
        final ServerLevel level = ctx.getSource().getLevel();
        if (level.getChunkSource().getGenerator() instanceof ChunkGeneratorExtension ext) {

            final BlockPos origin = BlockPos.containing(ctx.getSource().getPosition());
            final int radius = IntegerArgumentType.getInteger(ctx, "radius");
            final Searcher searcher = new Searcher(
                    OmittableRange.get("temperature", ctx),
                    OmittableRange.get("rainfall", ctx),
                    OmittableRange.get("rain_variance", ctx),
                    OmittableRange.get("groundwater", ctx),
                    radius,
                    IntegerArgumentType.getInteger(ctx, "sample_spacing"),
                    ext.chunkDataGenerator(),
                    origin
            );
            final BlockPos.MutableBlockPos found = searcher.find();

            final Printer printer = Printer.create().newLine();
            if (found != null) {
                final BlockPos f = found.immutable();
                searcher.climateDescription(printer.appendPlain("Found "));
                printer.appendWithStyle(
                        "at [%d %d %d] (%d blocks away)".formatted(
                                f.getX(),
                                f.getY(),
                                f.getZ(),
                                Assistant.horizontalDist(f, origin)
                        ),
                        s -> s
                                .withClickEvent(new ClickEvent(
                                        ClickEvent.Action.SUGGEST_COMMAND,
                                        "/tp @s %d %d %d".formatted(f.getX(), f.getY(), f.getZ())
                                ))
                                .withHoverEvent(new HoverEvent(
                                        HoverEvent.Action.SHOW_TEXT,
                                        Component.translatable("chat.coordinates.tooltip")
                                ))
                );
                KubeJSTFCCommands.sysMsg(printer.getFormattedText(), ctx);
                return 1;
            } else {
                searcher.climateDescription(printer.appendPlain("Did not find "));
                printer.appendPlain("within %d blocks".formatted(radius));
                KubeJSTFCCommands.sysMsg(printer.getFormattedText(), ctx);
                return 0;
            }
        }
        return KubeJSTFCCommands.failMsg("Not a TFC-like world", ctx);
    }

    record Searcher(
            OmittableRange temp,
            OmittableRange rain,
            OmittableRange rainVar,
            OmittableRange gw,
            int radius,
            int sampleSpacing,
            ChunkDataGenerator generator,
            BlockPos origin
    ) {

        public boolean test(BlockPos pos) {
            final ChunkData data = generator.createAndGenerate(new ChunkPos(pos));
            return temp.checkValue(data.getAverageSeaLevelTemp(pos)) &&
                    rain.checkValue(data.getAverageRainfall(pos)) &&
                    rainVar.checkValue(data.getRainVariance(pos)) &&
                    gw.checkValue(data.getAverageGroundwater(pos));
        }

        @Nullable
        public BlockPos.MutableBlockPos find() {
            final BlockPos.MutableBlockPos cursor = origin.mutable();
            for (int r = sampleSpacing ; r < radius ; r += sampleSpacing) {
                for (int x = origin.getX() - r ; x < origin.getX() + r ; x += sampleSpacing) {
                    cursor.setX(x);
                    cursor.setZ(origin.getZ() - r);
                    if (test(cursor)) {
                        return cursor;
                    }
                    cursor.setZ(origin.getZ() + r);
                    if (test(cursor)) {
                        return cursor;
                    }
                }
                for (int z = origin.getZ() - r ; z < origin.getZ() + r ; z += sampleSpacing) {
                    cursor.setZ(z);
                    cursor.setX(origin.getX() - r);
                    if (test(cursor)) {
                        return cursor;
                    }
                    cursor.setX(origin.getX() + r);
                    if (test(cursor)) {
                        return cursor;
                    }
                }
            }
            return null;
        }

        public void climateDescription(Printer printer) {
            printer.appendPlain("climate matching").newLine();
            final Map<String, OmittableRange> desc = Map.of(
                    "Temperature", temp,
                    "Rainfall", rain,
                    "Rain Variance", rainVar,
                    "Groundwater", gw
            );
            printer.appendStream(
                    desc.entrySet().stream(),
                    (p, e) -> {
                        p.descriptor(e.getKey());
                        e.getValue().print(p);
                        p.newLine();
                    }
            );
        }
    }
}
