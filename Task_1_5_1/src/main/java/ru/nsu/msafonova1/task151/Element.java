package ru.nsu.msafonova1.task151;

import java.util.Objects;

/** Неизменяемый элемент Markdown со сравнением по содержимому. */
public abstract class Element {
    /** Создаёт элемент. */
    protected Element() { }

    /**
     * Преобразует элемент в Markdown.
     *
     * @return представление элемента в формате Markdown
     */
    @Override
    public abstract String toString();

    /**
     * Возвращает данные для сравнения элементов.
     *
     * @return неизменяемые значения, определяющие элемент
     */
    protected abstract Object value();

    @Override
    public final boolean equals(Object other) {
        return other != null && getClass() == other.getClass()
                && value().equals(((Element) other).value());
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), value());
    }
}
