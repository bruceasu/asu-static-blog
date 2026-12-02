package me.asu.blog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class GenerationRegressionTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();
    private BlogContext ctx;

    @Before public void setup() throws Exception {
        TemplateHelper.init("src/main/templates");
        ctx = new BlogContext();
        ctx.setBaseUrl("https://example.test/blog");
        ctx.setPostSrc(temp.newFolder("posts").toPath());
        ctx.setWikiSrc(temp.newFolder("wiki").toPath());
        ctx.setReprintSrc(temp.newFolder("reprint").toPath());
        Path output = temp.newFolder("out").toPath();
        ctx.setIndex(output.resolve("index.html"));
        ctx.setWikiIndex(output.resolve("wiki/index.html"));
        ctx.setReprintIndex(output.resolve("reprint/index.html"));
        ctx.setTag(output.resolve("tags.html"));
        ctx.setPostContextPath("posts");
        ctx.setWikiContextPath("wiki");
        ctx.setReprintContextPath("reprint");
    }

    private Path write(Path path, String value) throws Exception {
        Files.createDirectories(path.getParent());
        return Files.write(path, value.getBytes(StandardCharsets.UTF_8));
    }

    private String read(Path path) throws Exception {
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    @Test public void copiesNestedAssetsWithoutAnArticleCreatingTheDirectory() throws Exception {
        Path input = temp.newFolder("input").toPath();
        Path output = temp.newFolder("output").toPath();
        write(input.resolve("images/nested/logo.svg"), "<svg/>");
        new DirGenerator(new ArticleGenerator(null)).generate(input, output, "/");
        assertEquals("<svg/>", read(output.resolve("images/nested/logo.svg")));
    }

    @Test public void propagatesConversionFailure() throws Exception {
        Path input = temp.newFolder("input").toPath();
        Path output = temp.newFolder("output").toPath();
        write(input.resolve("failed.md"), "# Failed");
        ArticleGenerator failing = new ArticleGenerator(null) {
            @Override public int generate(Path in, Path out, String url) { return 23; }
        };
        try {
            new DirGenerator(failing).generate(input, output, "/");
            fail("Failed conversion must fail directory generation");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("failed.md"));
        }
    }

    @Test public void failedConverterPreservesOutputAndCleansTemporaryFile() throws Exception {
        Path input = write(temp.getRoot().toPath().resolve("input.md"), "# Article");
        Path output = write(temp.getRoot().toPath().resolve("output.html"), "Previous page");
        Path temporary = write(temp.getRoot().toPath().resolve("output.html.tmp"), "Partial page");
        // The Java launcher rejects Pandoc's -f option, providing a portable failed native process.
        Path executable = Paths.get(System.getProperty("java.home"), "bin",
                OsUtils.isWindows() ? "java.exe" : "java");
        assertNotEquals(0, new ArticleGenerator(executable.toString()).generate(input, output, "/"));
        assertEquals("Previous page", read(output));
        assertFalse(Files.exists(temporary));
    }

    @Test public void missingTitleUsesFilenameInIndexAndArchive() throws Exception {
        write(ctx.getPostSrc().resolve("untitled.md"), "Body without metadata\n");
        ctx.setArchive(ctx.getIndex().resolveSibling("archive.html"));
        new IndexGenerator().generate(ctx);
        new ArchiveGenerator().generate(ctx);
        assertTrue(read(ctx.getIndex()).contains(">untitled</a>"));
        assertTrue(read(ctx.getArchive()).contains(">untitled</a>"));
    }

    @Test public void extractsHtmlMetadataAndPreservesHtmLinks() throws Exception {
        String html = "<title>HTML article</title>\n"
                + "<meta name=\"date\" content=\"2020-01-02\">\n"
                + "<meta name=\"keywords\" content=\"Java\">\n"
                + "<meta name=\"description\" content=\"Summary\">\n"
                + "<meta name=\"author\" content=\"Author\">\n";
        write(ctx.getPostSrc().resolve("article.htm"), html);
        write(ctx.getWikiSrc().resolve("article.htm"), html);
        write(ctx.getReprintSrc().resolve("article.htm"), html);
        GetSrcFileInfoVisitor visitor = new GetSrcFileInfoVisitor(StandardCharsets.UTF_8, "posts");
        Files.walkFileTree(ctx.getPostSrc(), visitor);
        List<SrcFileInfo> files = visitor.getFileInfoList();
        assertEquals(1, files.size());
        assertEquals("HTML article", files.get(0).getTitle());
        assertEquals("Summary", files.get(0).getDescription());
        assertEquals("Author", files.get(0).getAuthor());
        assertEquals("2020-01-02", DateUtils.formatDate(files.get(0).getArticleDate()));
        new IndexGenerator().generate(ctx);
        new WikiIndexGenerator().generate(ctx);
        new ReprintIndexGenerator().generate(ctx);
        new TagGenerator().generate(ctx);
        assertTrue(read(ctx.getIndex()).contains("https://example.test/blog/posts/article.htm"));
        assertTrue(read(ctx.getWikiIndex()).contains("https://example.test/blog/wiki/article.htm"));
        assertTrue(read(ctx.getReprintIndex()).contains("https://example.test/blog/reprint/article.htm"));
        assertTrue(read(ctx.getTag()).contains("https://example.test/blog/posts/article.htm"));
        assertTrue(read(ctx.getIndex()).contains("tags.html#java"));
        assertTrue(read(ctx.getWikiIndex()).contains("https://example.test/blog/js/template-web.js"));
        assertTrue(read(ctx.getIndex()).contains("生活可以更简单"));
        assertTrue(read(ctx.getTag()).contains("生活可以更简单"));
    }

    @Test public void groupsCaseVariantsOnceAndUsesLocaleIndependentAnchors() throws Exception {
        write(ctx.getPostSrc().resolve("first.org"), "#+TITLE: First\n#+FILETAGS: JAVA java INDEX\n");
        write(ctx.getWikiSrc().resolve("second.md"), "[//]: # (TITLE: Second)\n[//]: # (FILETAGS: Java)\n");
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("tr", "TR"));
            new TagGenerator().generate(ctx);
            new IndexGenerator().generate(ctx);
        } finally {
            Locale.setDefault(previous);
        }
        String tags = read(ctx.getTag());
        assertEquals(1, occurrences(tags, "id=\"java\""));
        assertEquals(2, occurrences(tags, ">First</a>")); // Once under each distinct tag.
        assertEquals(1, occurrences(tags, ">Second</a>"));
        assertTrue(tags.contains("id=\"index\""));
        assertTrue(read(ctx.getIndex()).contains("tags.html#index"));
    }

    private int occurrences(String value, String needle) {
        return (value.length() - value.replace(needle, "").length()) / needle.length();
    }
}
