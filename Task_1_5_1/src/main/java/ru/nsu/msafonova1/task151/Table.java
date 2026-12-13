package ru.nsu.msafonova1.task151;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Таблица Markdown с заголовком и выравниванием столбцов. */
public final class Table extends Element {
    /** Варианты выравнивания столбцов. */
    public enum Alignment {
        /** Выравнивание по умолчанию. */
        DEFAULT("---"),
        /** Выравнивание по левому краю. */
        LEFT(":---"),
        /** Выравнивание по центру. */
        CENTER(":---:"),
        /** Выравнивание по правому краю. */
        RIGHT("---:");

        private final String marker;

        Alignment(String marker) {
            this.marker = marker;
        }
    }

    /** Выравнивает столбец по левому краю. */
    public static final Alignment ALIGN_LEFT = Alignment.LEFT;
    /** Выравнивает столбец по центру. */
    public static final Alignment ALIGN_CENTER = Alignment.CENTER;
    /** Выравнивает столбец по правому краю. */
    public static final Alignment ALIGN_RIGHT = Alignment.RIGHT;

    private final List<List<Element>> rows;
    private final List<Alignment> alignments;

    private Table(List<List<Element>> rows, List<Alignment> alignments) {
        this.rows = List.copyOf(rows);
        this.alignments = alignments;
    }

    @Override
    protected Object value() {
        return List.of(rows, alignments);
    }

    @Override
    public String toString() {
        List<String> lines = rows.stream().map(row -> row.stream()
                .map(Table::formatCell).collect(Collectors.joining(" | ", "| ", " |")))
                .collect(Collectors.toList());
        lines.add(1, alignments.stream().map(alignment -> alignment.marker)
                .collect(Collectors.joining(" | ", "| ", " |")));
        return String.join("\n", lines);
    }

    private static String formatCell(Element cell) {
        String markdown = cell.toString().replace("\r\n", "<br>")
                .replace("\n", "<br>").replace("\r", "<br>");
        StringBuilder escaped = new StringBuilder();
        int backslashes = 0;
        for (char character : markdown.toCharArray()) {
            if (character == '|' && backslashes % 2 == 0) {
                escaped.append('\\');
            }
            escaped.append(character);
            backslashes = character == '\\' ? backslashes + 1 : 0;
        }
        return escaped.toString();
    }

    /** Собирает строки и настройки для неизменяемой таблицы. */
    public static final class Builder {
        private final List<List<Element>> rows = new ArrayList<>();
        private List<Alignment> alignments = List.of();
        private int rowLimit = Integer.MAX_VALUE;

        /** Создаёт пустой построитель таблицы. */
        public Builder() { }

        /**
         * Задаёт выравнивание столбцов.
         *
         * @param alignments выравнивание каждого столбца. Без аргументов используется
         *     выравнивание по умолчанию
         * @return текущий построитель
         */
        public Builder withAlignments(Alignment... alignments) {
            this.alignments = List.of(alignments);
            return this;
        }

        /**
         * Ограничивает число строк.
         *
         * @param rowLimit максимальное число строк с учётом заголовка
         * @return текущий построитель
         */
        public Builder withRowLimit(int rowLimit) {
            if (rowLimit < 1 || rowLimit < rows.size()) {
                throw new IllegalArgumentException(
                        "Row limit must accommodate the header and existing rows");
            }
            this.rowLimit = rowLimit;
            return this;
        }

        /**
         * Добавляет строку в таблицу.
         *
         * @param cells значения ячеек. Элементы сохраняют своё форматирование
         * @return текущий построитель
         */
        public Builder addRow(Object... cells) {
            if (rows.size() == rowLimit) {
                throw new IllegalStateException("Row limit reached");
            }
            if (cells.length == 0 || (!rows.isEmpty() && cells.length != rows.get(0).size())) {
                throw new IllegalArgumentException("Every row must have the same nonzero width");
            }
            List<Element> row = Arrays.stream(cells)
                    .map(cell -> cell instanceof Element ? (Element) cell
                            : new Text(Objects.requireNonNull(cell).toString()))
                    .collect(Collectors.toList());
            rows.add(List.copyOf(row));
            return this;
        }

        /**
         * Создаёт таблицу из добавленных строк.
         *
         * @return неизменяемая таблица из текущих строк и настроек
         */
        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException("A table requires a header");
            }
            int width = rows.get(0).size();
            if (!alignments.isEmpty() && alignments.size() != width) {
                throw new IllegalStateException("Specify an alignment for every column");
            }
            List<Alignment> resolved = alignments.isEmpty()
                    ? java.util.Collections.nCopies(width, Alignment.DEFAULT) : alignments;
            return new Table(rows, resolved);
        }
    }
}
