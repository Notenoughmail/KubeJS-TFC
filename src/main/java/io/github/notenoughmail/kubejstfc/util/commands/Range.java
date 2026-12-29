package io.github.notenoughmail.kubejstfc.util.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.notenoughmail.kubejstfc.util.Assistant;
import joptsimple.internal.Strings;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import static io.github.notenoughmail.kubejstfc.util.Assistant.strPair;

// Vanilla's range does not require both ends, nor gives access to their values
public record Range(double min, double max) {

    public static final SimpleCommandExceptionType INVALID = new SimpleCommandExceptionType(Component.literal("Range must have two different values"));

    public double range() {
        return max - min;
    }

    public double step(int range) {
        return range() / range;
    }

    public static Range get(String name, CommandContext<CommandSourceStack> ctx) {
        return ctx.getArgument(name, Range.class);
    }

    public static Argument arg() {
        return Argument.INSTANCE;
    }

    public enum Argument implements ArgumentType<Range> {
        INSTANCE;

        private static final Collection<String> EXAMPLES = List.of("0 0.1", "1.2 79", "100000 5");
        private static final Collection<Assistant.StrPair> SUGGESTIONS = List.of(strPair("-1", "1"));
        private static final Predicate<String> SUGGESTION_VALIDATOR = Commands.createValidator(INSTANCE::parse);

        @Override
        public Range parse(StringReader reader) throws CommandSyntaxException {
            if (!reader.canRead()) {
                throw INVALID.createWithContext(reader);
            } else {
                int start = reader.getCursor();
                final double a = reader.readDouble();
                reader.skipWhitespace();
                if (reader.canRead() && StringReader.isAllowedNumber(reader.peek())) {
                    final double b = reader.readDouble();
                    if (a == b) {
                        reader.setCursor(start);
                        throw INVALID.createWithContext(reader);
                    }
                    return new Range(
                            Math.min(a, b),
                            Math.max(a, b)
                    );
                } else {
                    reader.setCursor(start);
                    throw INVALID.createWithContext(reader);
                }
            }
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            if (!(context.getSource() instanceof SharedSuggestionProvider)) {
                return Suggestions.empty();
            } else {
                return suggest(SUGGESTIONS, builder, SUGGESTION_VALIDATOR, false);
            }
        }

        @Override
        public Collection<String> getExamples() {
            return EXAMPLES;
        }
    }

    public static CompletableFuture<Suggestions> suggest(
            Collection<Assistant.StrPair> coordinates,
            SuggestionsBuilder builder,
            Predicate<String> validator,
            boolean suggestWildCard
    ) {
        final String remaining = builder.getRemaining();
        final List<String> list = new ArrayList<>();
        if (suggestWildCard) {
            list.add("*");
        }
        if (Strings.isNullOrEmpty(remaining)) {
            for (Assistant.StrPair pair : coordinates) {
                final String suggest = pair.left() + " " + pair.right();
                if (validator.test(suggest)) {
                    list.add(pair.left());
                    list.add(suggest);
                }
            }
        } else {
            final String[] parts = remaining.split(" ");
            if (parts.length == 1) {
                for (Assistant.StrPair pair : coordinates) {
                    final String suggest = parts[0] + " " + pair.right();
                    if (validator.test(suggest)) {
                        list.add(suggest);
                    }
                }
            }
        }
        return SharedSuggestionProvider.suggest(list, builder);
    }
}
