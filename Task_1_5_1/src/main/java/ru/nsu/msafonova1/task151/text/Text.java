package ru.nsu.msafonova1.task151.text;

import java.util.Objects;
import ru.nsu.msafonova1.task151.Element;

/** Обычный текст и варианты его строчного форматирования в Markdown. */
public class Text extends Element {
    private final String text;

    /**
     * Создаёт элемент с обычным текстом.
     *
     * @param text исходный текст
     */
    public Text(String text) {
        this.text = Objects.requireNonNull(text);
    }

    @Override
    protected final String value() {
        return text;
    }

    @Override
    public String toString() {
        return escape(text);
    }

    static String escape(String text) {
        return text.replaceAll("([\\\\`*_{}\\[\\]<>()#+.!|~>\\-])", "\\\\$1");
    }

    /** Полужирный текст. */
    public static final class Bold extends Text {
        /**
         * Создаёт элемент с полужирным текстом.
         *
         * @param text исходный текст
         */
        public Bold(String text) {
            super(text);
        }

        @Override
        public String toString() {
            return "**" + super.toString() + "**";
        }
    }

    /** Курсивный текст. */
    public static final class Italic extends Text {
        /**
         * Создаёт элемент с курсивным текстом.
         *
         * @param text исходный текст
         */
        public Italic(String text) {
            super(text);
        }

        @Override
        public String toString() {
            return "*" + super.toString() + "*";
        }
    }

    /** Зачёркнутый текст. */
    public static final class Strikethrough extends Text {
        /**
         * Создаёт элемент с зачёркнутым текстом.
         *
         * @param text исходный текст
         */
        public Strikethrough(String text) {
            super(text);
        }

        @Override
        public String toString() {
            return "~~" + super.toString() + "~~";
        }
    }

    /** Однострочный фрагмент кода. */
    public static final class Code extends Text {
        /**
         * Создаёт однострочный фрагмент кода.
         *
         * @param text код без переносов строк
         */
        public Code(String text) {
            super(text);
            if (text.isEmpty() || text.contains("\n") || text.contains("\r")) {
                throw new IllegalArgumentException("Expected nonempty single-line code");
            }
        }

        @Override
        public String toString() {
            String code = value();
            String fence = "`".repeat(longestBacktickRun(code) + 1);
            if (code.startsWith("`") || code.endsWith("`")
                    || (code.startsWith(" ") && code.endsWith(" ") && !code.isBlank())) {
                code = " " + code + " ";
            }
            return fence + code + fence;
        }
    }

    static int longestBacktickRun(String text) {
        int longest = 0;
        int current = 0;
        for (int index = 0; index < text.length(); index++) {
            current = text.charAt(index) == '`' ? current + 1 : 0;
            longest = Math.max(longest, current);
        }
        return longest;
    }
}
