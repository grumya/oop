package ru.nsu.msafonova1.task151;

import java.util.List;
import java.util.Objects;

/** Изображение в Markdown. */
public final class Image extends Element {
    private final String text;
    private final String destination;

    /**
     * Создаёт изображение с альтернативным текстом.
     *
     * @param text альтернативный текст изображения
     * @param destination URL или относительный путь
     */
    public Image(String text, String destination) {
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
        return "![" + Text.escape(text) + "](" + Link.formatDestination(destination) + ")";
    }
}
