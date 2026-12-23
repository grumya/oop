package ru.nsu.msafonova1.task151;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.msafonova1.task151.block.Heading;
import ru.nsu.msafonova1.task151.block.Quote;
import ru.nsu.msafonova1.task151.link.Image;
import ru.nsu.msafonova1.task151.link.Link;
import ru.nsu.msafonova1.task151.list.MarkdownList;
import ru.nsu.msafonova1.task151.list.Task;
import ru.nsu.msafonova1.task151.table.Alignment;
import ru.nsu.msafonova1.task151.table.Table;
import ru.nsu.msafonova1.task151.text.CodeBlock;
import ru.nsu.msafonova1.task151.text.Text;

class MarkdownTest {
    @Test
    void formatsPlainAndStyledText() {
        assertEquals("a\\*b", new Text("a*b").toString());
        assertEquals("**важно**", new Text.Bold("важно").toString());
        assertEquals("*курсив*", new Text.Italic("курсив").toString());
        assertEquals("~~устарело~~", new Text.Strikethrough("устарело").toString());
        assertEquals("`sum()`", new Text.Code("sum()").toString());
        assertEquals("`` `word` ``", new Text.Code("`word`").toString());
        assertEquals("`  word  `", new Text.Code(" word ").toString());
        assertThrows(IllegalArgumentException.class, () -> new Text.Code(""));
        assertThrows(IllegalArgumentException.class, () -> new Text.Code("a\nb"));
    }

    @Test
    void formatsHeadingsAndQuotes() {
        assertEquals("## Заголовок", new Heading(2, new Text("Заголовок")).toString());
        assertEquals("> первая\n> вторая", new Quote(new Text("первая\nвторая")).toString());
        assertThrows(IllegalArgumentException.class, () -> new Heading(0, new Text("Заголовок")));
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, new Text("Заголовок")));
    }

    @Test
    void formatsLinksAndImages() {
        assertEquals("[ссылка](docs/page.md)", new Link("ссылка", "docs/page.md").toString());
        assertEquals("![схема](<figures/plot (1).png>)",
                new Image("схема", "figures/plot (1).png").toString());
        assertThrows(IllegalArgumentException.class, () -> new Link("ссылка", "one\ntwo"));
        assertThrows(IllegalArgumentException.class, () -> new Image("схема", "one\rtwo"));
    }

    @Test
    void formatsListsAndTasks() {
        Task completed = new Task(true, new Text("готово"));
        Task pending = new Task(false, new Text("сделать\nпозже"));
        assertEquals("- [x] готово", completed.toString());
        assertEquals("- [ ] сделать\n  позже", pending.toString());

        MarkdownList.Builder builder = new MarkdownList.Builder(true).addItem(new Text("первый"));
        MarkdownList previous = builder.build();
        MarkdownList ordered = builder.addItem(pending).build();
        assertEquals("1. первый", previous.toString());
        assertEquals("1. первый\n2. [ ] сделать\n   позже", ordered.toString());
        assertEquals("- [x] готово",
                new MarkdownList.Builder(false).addItem(completed).build().toString());
    }

    @Test
    void formatsCodeBlocks() {
        assertEquals("```java\nreturn 1;\n```", new CodeBlock("return 1;", "java").toString());
        assertEquals("````\n```\n````", new CodeBlock("```\n").toString());
        assertEquals("```\n```", new CodeBlock("").toString());
        assertThrows(IllegalArgumentException.class, () -> new CodeBlock("code", "a\nb"));
    }

    @Test
    void formatsTableUsingAssignmentExample() {
        Table.Builder builder = new Table.Builder()
                .withAlignments(Alignment.RIGHT, Alignment.LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random");

        Table headerOnly = builder.build();
        Table table = builder.addRow(1, new Text.Bold("8")).build();

        assertEquals("| Index | Random |\n| ---: | :--- |", headerOnly.toString());
        assertEquals("| Index | Random |\n| ---: | :--- |\n| 1 | **8** |", table.toString());
    }

    @Test
    void escapesTableSeparatorsAndKeepsRowsOnOneLine() {
        Table table = new Table.Builder()
                .addRow("Name", "Code")
                .addRow("A|B\nC", new Text.Code("a|b"))
                .build();

        assertEquals("| Name | Code |\n| --- | --- |\n| A\\|B<br>C | `a\\|b` |", table.toString());
    }

    @Test
    void rejectsInvalidTables() {
        assertThrows(IllegalStateException.class, () -> new Table.Builder().build());
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().addRow());
        assertThrows(IllegalArgumentException.class,
                () -> new Table.Builder().addRow("Name").addRow("A", "B"));
        assertThrows(IllegalArgumentException.class, () -> new Table.Builder().withRowLimit(0));
        assertThrows(IllegalArgumentException.class,
                () -> new Table.Builder().addRow("Name").addRow("A").withRowLimit(1));
        assertThrows(IllegalStateException.class,
                () -> new Table.Builder().withRowLimit(1).addRow("Name").addRow("A"));
        assertThrows(IllegalStateException.class,
                () -> new Table.Builder().withAlignments(Alignment.CENTER)
                        .addRow("Name", "Code").build());
    }

    @Test
    void comparesElementsByTypeAndContents() {
        Element text = new Text("слово");
        assertNotEquals(text, null);
        assertNotEquals(text, new Text.Bold("слово"));
        assertNotEquals(text, new Text("другое"));
        assertNotEquals(new Heading(1, text), new Heading(2, text));
        assertNotEquals(new Task(true, text), new Task(false, text));
        assertNotEquals(new Link("слово", "one.md"), new Link("слово", "two.md"));

        assertEqualValues(new Text.Italic("слово"), new Text.Italic("слово"));
        assertEqualValues(new Heading(1, text), new Heading(1, new Text("слово")));
        assertEqualValues(new Quote(text), new Quote(new Text("слово")));
        assertEqualValues(new Link("сайт", "site.md"), new Link("сайт", "site.md"));
        assertEqualValues(new Image("схема", "plot.png"), new Image("схема", "plot.png"));
        assertEqualValues(new Task(true, text), new Task(true, new Text("слово")));
        assertEqualValues(new MarkdownList.Builder(false).addItem(text).build(),
                new MarkdownList.Builder(false).addItem(new Text("слово")).build());
        assertEqualValues(new CodeBlock("code"), new CodeBlock("code", ""));
        assertEqualValues(new Table.Builder().addRow("Name").build(),
                new Table.Builder().addRow(new Text("Name")).build());
    }

    private static void assertEqualValues(Element expected, Element actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }
}
