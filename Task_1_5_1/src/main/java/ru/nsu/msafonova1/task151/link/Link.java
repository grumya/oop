package ru.nsu.msafonova1.task151.link;

import java.util.List;
import java.util.Objects;
import ru.nsu.msafonova1.task151.Element;
import ru.nsu.msafonova1.task151.text.Text;

/** Ссылка в Markdown. */
public final class Link extends Element {
    private final String text;
    private final String destination;

    /**
     * Создаёт ссылку с отображаемым текстом.
     *
     * @param text отображаемый текст ссылки
     * @param destination URL или относительный путь
     */
    public Link(String text, String destination) {
        this.text = Objects.requireNonNull(text);
        this.destination = Objects.requireNonNull(destination);
        if (destination.contains("\n") || destination.contains("\r")) {
            throw new IllegalArgumentException("Destination must fit on one line");
        }
    }

    @Override
    protected Object value() {
        return List.of(text, destination);
    }

    @Override
    public String toString() {
        return "[" + new Text(text) + "](" + Link.formatDestination(destination) + ")";
    }

    static String formatDestination(String destination) {
        if (destination.chars().anyMatch(character -> Character.isWhitespace(character)
                || character == '(' || character == ')' || character == '<'
                || character == '>' || character == '\\')) {
            return "<" + destination.replace("\\", "\\\\")
                    .replace("<", "\\<").replace(">", "\\>") + ">";
        }
        return destination;
    }
}
