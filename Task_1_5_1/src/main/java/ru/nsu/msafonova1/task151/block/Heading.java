package ru.nsu.msafonova1.task151.block;

import java.util.List;
import ru.nsu.msafonova1.task151.Element;

/** Заголовок Markdown со знаками решётки. */
public final class Heading extends Element {
    private final int level;
    private final Element content;

    /**
     * Создаёт заголовок заданного уровня.
     *
     * @param level уровень заголовка от 1 до 6
     * @param content строчное содержимое заголовка
     */
    public Heading(int level, Element content) {
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("Heading level must be from 1 to 6");
        }
        this.level = level;
        this.content = java.util.Objects.requireNonNull(content);
    }

    @Override
    protected Object value() {
        return List.of(level, content);
    }

    @Override
    public String toString() {
        return "#".repeat(level) + " " + content;
    }
}
