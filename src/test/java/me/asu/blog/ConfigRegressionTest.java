package me.asu.blog;

import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class ConfigRegressionTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    private Config load(Properties properties) throws Exception {
        Path file = temp.newFile().toPath();
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            properties.store(writer, null);
        }
        String previous = System.getProperty("config.file");
        try {
            System.setProperty("config.file", file.toString());
            return new Config();
        } finally {
            if (previous == null) System.clearProperty("config.file");
            else System.setProperty("config.file", previous);
        }
    }

    @Test public void expandsNestedDottedKeysAndPreservesLiteralPaths() throws Exception {
        Properties p = new Properties();
        p.setProperty("home", "C:\\sites\\$blog");
        p.setProperty("output.dir", "${home}/public");
        p.setProperty("nested", "${output.dir}/${missing}posts");
        Config config = load(p);
        assertEquals("C:\\sites\\$blog/public/posts", config.getProperty("nested"));
        assertEquals("C:\\sites\\$blog/_src/posts", config.getProperty("postSrc"));
    }

    @Test(timeout = 2000) public void rejectsCircularReferencesWithoutExiting() throws Exception {
        Properties p = new Properties();
        p.setProperty("a", "${b}");
        p.setProperty("b", "${a}");
        try {
            load(p);
            fail("Expected a configuration error");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("a"));
            assertTrue(expected.getMessage().contains("b"));
        }
    }

    @Test(timeout = 2000) public void rejectsSelfReference() throws Exception {
        Properties p = new Properties();
        p.setProperty("self", "${self}");
        try {
            load(p);
            fail("Expected a configuration error");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("self"));
        }
    }
}
