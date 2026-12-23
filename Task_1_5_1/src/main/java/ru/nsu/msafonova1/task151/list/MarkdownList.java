package ru.nsu.msafonova1.task151.list;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import ru.nsu.msafonova1.task151.Element;

/** Нумерованный или маркированный список Markdown. */
public final class MarkdownList extends Element {
    private final boolean ordered;
    private final List<Element> items;

    private MarkdownList(Builder builder) {
        ordered = builder.ordered;
        items = List.copyOf(builder.items);
    }

    @Override
    protected Object value() {
        return List.of(ordered, items);
    }

    @Override
    public String toString() {
        StringJoiner result = new StringJoiner("\n");
        for (int index = 0; index < items.size(); index++) {
            Element item = items.get(index);
            String marker = ordered ? (index + 1) + ". " : "- ";
            String content = item.toString();
            if (item instanceof Task) {
                content = content.substring(2).replace("\n  ", "\n");
            }
            result.add(marker + content.replace("\n", "\n" + " ".repeat(marker.length())));
        }
        return result.toString();
    }

    /** Собирает список из отдельных элементов. */
    public static final class Builder {
        private final boolean ordered;
        private final List<Element> items = new ArrayList<>();

        /**
         * Создаёт построитель списка заданного вида.
         *
         * @param ordered нужно ли нумеровать пункты
         */
        public Builder(boolean ordered) {
            this.ordered = ordered;
        }

        /**
         * Добавляет пункт в список.
         *
         * @param item следующий пункт списка
         * @return текущий построитель
         */
        public Builder addItem(Element item) {
            items.add(java.util.Objects.requireNonNull(item));
            return this;
        }

        /**
         * Создаёт список из добавленных пунктов.
         *
         * @return неизменяемый список
         */
        public MarkdownList build() {
            return new MarkdownList(this);
        }
    }
}
