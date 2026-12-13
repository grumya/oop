package ru.nsu.msafonova1.task151;

import java.util.Objects;

/** Блочная цитата. */
public final class Quote extends Element {
    private final Element content;

    /**
     * Создаёт блочную цитату.
     *
     * @param content содержимое цитаты в формате Markdown
     */
    public Quote(Element content) {
        this.content = Objects.requireNonNull(content);
    }

    @Override
    protected Object value() {
        return content;
    }

    @Override
    public String toString() {
        return "> " + content.toString().replace("\n", "\n> ");
    }
}
