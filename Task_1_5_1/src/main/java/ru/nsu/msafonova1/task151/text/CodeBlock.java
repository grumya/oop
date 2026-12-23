package ru.nsu.msafonova1.task151.text;

import java.util.List;
import java.util.Objects;
import ru.nsu.msafonova1.task151.Element;

/** Блок кода, ограниченный обратными кавычками. */
public final class CodeBlock extends Element {
    private final String code;
    private final String language;

    /**
     * Создаёт блок кода.
     *
     * @param code содержимое блока
     */
    public CodeBlock(String code) {
        this(code, "");
    }

    /**
     * Создаёт блок кода с указанием языка.
     *
     * @param code содержимое блока
     * @param language идентификатор языка или пустая строка
     */
    public CodeBlock(String code, String language) {
        this.code = Objects.requireNonNull(code);
        this.language = Objects.requireNonNull(language);
        if (!language.matches("[a-zA-Z0-9_+#.-]*")) {
            throw new IllegalArgumentException("Invalid language tag");
        }
    }

    @Override
    protected Object value() {
        return List.of(code, language);
    }

    @Override
    public String toString() {
        String fence = "`".repeat(Math.max(3, Text.longestBacktickRun(code) + 1));
        String newline = code.isEmpty() || code.endsWith("\n") ? "" : "\n";
        return fence + language + "\n" + code + newline + fence;
    }
}
