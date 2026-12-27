package dev.kitteh.factions.command;

import dev.kitteh.factions.config.Confs;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.caption.Caption;
import org.incendo.cloud.caption.CaptionProvider;
import org.incendo.cloud.exception.ArgumentParseException;
import org.incendo.cloud.exception.handling.ExceptionContext;
import org.incendo.cloud.exception.handling.ExceptionHandler;
import org.incendo.cloud.exception.parsing.ParserException;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

@ApiStatus.Internal
@NullMarked
public final class Captioner implements CaptionProvider<Sender> {
    public static final Caption NO_FACTION_FOUND = Caption.of("argument.parse.failure.faction");
    public static final Caption NO_PLAYER_FOUND = Caption.of("argument.parse.failure.fplayer");

    @Override
    public @Nullable String provide(Caption caption, Sender sender) {
        if (caption.equals(NO_FACTION_FOUND)) {
            return Confs.tl().commands().generic().getNoFactionFound();
        }
        if (caption.equals(NO_PLAYER_FOUND)) {
            return Confs.tl().commands().generic().getNoPlayerFound();
        }
        return null;
    }

    /// Sends our own parse failures as the full MiniMessage messages they are. Cloud's default handler would
    /// send them as plain text, tags included, inside its "Invalid command argument" sentence.
    static void registerFailureHandler(CommandManager<Sender> manager) {
        manager.exceptionController()
                .registerHandler(ArgumentParseException.class, ExceptionHandler.unwrappingHandler(cause ->
                        cause instanceof FactionParser.FactionParseException || cause instanceof FPlayerParser.FPlayerParseException))
                .registerHandler(FactionParser.FactionParseException.class, ctx -> sendFailure(manager, ctx))
                .registerHandler(FPlayerParser.FPlayerParseException.class, ctx -> sendFailure(manager, ctx));
    }

    private static void sendFailure(CommandManager<Sender> manager, ExceptionContext<Sender, ? extends ParserException> ctx) {
        Sender sender = ctx.context().sender();
        sender.sendRichMessage(
                manager.captionRegistry().caption(ctx.exception().errorCaption(), sender),
                Arrays.stream(ctx.exception().captionVariables())
                        .map(variable -> Placeholder.unparsed(variable.key(), variable.value()))
                        .toArray(TagResolver[]::new)
        );
    }
}
