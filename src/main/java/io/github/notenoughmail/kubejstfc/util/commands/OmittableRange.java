package io.github.notenoughmail.kubejstfc.util.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.notenoughmail.kubejstfc.util.Assistant;
import io.github.notenoughmail.kubejstfc.util.Printer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import static io.github.notenoughmail.kubejstfc.util.Assistant.strPair;

public record OmittableRange(boolean any, double min, double max) {

    private static final Component ANY_DESC = Component.literal("*").withColor(Printer.numColor().getValue());

    private static final OmittableRange ANY = new OmittableRange(true, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);

    public static OmittableRange get(String name, CommandContext<CommandSourceStack> ctx) {
        return ctx.getArgument(name, OmittableRange.class);
    }

    public static Argument arg() {
        return Argument.INSTANCE;
    }

    public boolean checkValue(double value) {
        if (any) {
            return true;
        } else {
            return value <= max && value >= min;
        }
    }

    public void print(Printer printer) {
        if (any) {
            printer.append(ANY_DESC);
        } else {
            printer.appendPlain("[")
                    .appendRaw(round(min))
                    .append(Printer.MATRIX_ITEM)
                    .appendRaw(round(max))
                    .append(Printer.LIST_CLOSE);
        }
    }

    private static double round(double d) {
        return ((long) (d * 100)) / 100.0;
    }

    public enum Argument implements ArgumentType<OmittableRange> {
        INSTANCE;

        private static final Collection<String> EXAMPLES = List.of("*", "-10 10", "2 15");
        private static final Collection<Assistant.StrPair> SUGGESTIONS = List.of(
                strPair("0", "250"),
                strPair("-10", "10")
        );
        private static final Predicate<String> SUGGESTION_VALIDATOR = Commands.createValidator(INSTANCE::parse);

        @Override
        public OmittableRange parse(StringReader reader) throws CommandSyntaxException {
            if (!reader.canRead()) {
                throw Range.INVALID.createWithContext(reader);
            } else {
                int start = reader.getCursor();
                if (reader.peek() == '*') {
                    reader.setCursor(start + 1);
                    return ANY;
                } else {
                    final Range range = Range.arg().parse(reader);
                    return new OmittableRange(false, range.min(), range.max());
                }
            }
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            if (!(context.getSource() instanceof SharedSuggestionProvider)) {
                return Suggestions.empty();
            } else {
                return Range.suggest(SUGGESTIONS, builder, SUGGESTION_VALIDATOR, true);
            }
        }

        @Override
        public Collection<String> getExamples() {
            return EXAMPLES;
        }
    }
}
