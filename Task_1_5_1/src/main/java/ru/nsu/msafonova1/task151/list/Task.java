package ru.nsu.msafonova1.task151.list;

import java.util.List;
import java.util.Objects;
import ru.nsu.msafonova1.task151.Element;

/** Пункт списка задач с флажком. */
public final class Task extends Element {
    private final boolean checked;
    private final Element content;

    /**
     * Создаёт пункт списка задач.
     *
     * @param checked выполнена ли задача
     * @param content описание задачи
     */
    public Task(boolean checked, Element content) {
        this.checked = checked;
        this.content = Objects.requireNonNull(content);
    }

    @Override
    protected Object value() {
        return List.of(checked, content);
    }

    @Override
    public String toString() {
        return "- [" + (checked ? "x" : " ") + "] "
                + content.toString().replace("\n", "\n  ");
    }
}
