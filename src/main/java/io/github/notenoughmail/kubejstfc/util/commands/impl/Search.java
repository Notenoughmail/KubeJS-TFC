package io.github.notenoughmail.kubejstfc.util.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.notenoughmail.kubejstfc.implementation.DataTypes;
import io.github.notenoughmail.kubejstfc.util.Printer;
import io.github.notenoughmail.kubejstfc.util.commands.DataType;
import io.github.notenoughmail.kubejstfc.util.commands.KubeJSTFCCommands;
import net.minecraft.commands.CommandSourceStack;

import java.util.Set;

import static io.github.notenoughmail.kubejstfc.util.commands.KubeJSTFCCommands.sysMsg;

public interface Search {

    static <T> int search(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        final DataType<T> dataType = DataType.get("data_type", ctx);
        final String value = StringArgumentType.getString(ctx, "value");
        final Set<String> search = dataType.search(value);

        if (search.isEmpty()) {
            return KubeJSTFCCommands.failMsg("There are no %s objects matching %s".formatted(DataTypes.nameOf(dataType), value), ctx);
        }

        final Printer printer = Printer.createWithHeader(
                search.size() == 1 ?
                        "Found 1 %s object matching %s".formatted(DataTypes.nameOf(dataType), value) :
                        "Found %d %s objects matching %s".formatted(search.size(), DataTypes.nameOf(dataType), value)
        ).iterate(
                search,
                (p, val) -> p.appendPlain("- ")
                        .appendWithStyle(val, KubeJSTFCCommands.describeClickEvent(dataType, val)),
                (p, $) -> p.newLine()
        );
        sysMsg(printer.getFormattedText(), ctx);

        return search.size();
    }
}
