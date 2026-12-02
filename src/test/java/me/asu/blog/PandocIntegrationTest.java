package me.asu.blog;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeNotNull;

public class PandocIntegrationTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    @Test public void convertsMarkdownAndOrgThroughNativeExecutable() throws Exception {
        String pandoc = System.getProperty("test.pandoc");
        assumeNotNull(pandoc);
        TemplateHelper.init("src/main/templates");
        Path dir = temp.newFolder("site with spaces").toPath();
        for (String extension : new String[]{"md", "org"}) {
            Path input = dir.resolve("hello world." + extension);
            Path output = dir.resolve(extension + "/hello.html");
            Files.write(input, "Hello **world**!".getBytes(StandardCharsets.UTF_8));
            assertEquals(0, new ArticleGenerator(pandoc).generate(input, output, "https://example.test"));
            String html = new String(Files.readAllBytes(output), StandardCharsets.UTF_8);
            assertTrue(html.contains("Hello"));
            assertTrue(html.contains("生活可以更简单"));
            assertTrue(html.contains("https://example.test/styles/font.css"));
            assertFalse(Files.exists(output.resolveSibling("hello.html.tmp")));
        }
    }
}
