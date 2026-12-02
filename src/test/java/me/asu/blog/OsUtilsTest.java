package me.asu.blog;

import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class OsUtilsTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    @Test public void preservesPlusSignsAndSpacesInApplicationPath() throws Exception {
        Path classes = temp.newFolder("classes + spaces").toPath();
        Path target = classes.resolve("me/asu/blog/OsUtils.class");
        Files.createDirectories(target.getParent());
        try (InputStream input = OsUtils.class.getResourceAsStream("OsUtils.class")) {
            Files.copy(input, target);
        }
        try (URLClassLoader loader = new URLClassLoader(new URL[]{classes.toUri().toURL()}, null)) {
            Class<?> isolated = Class.forName("me.asu.blog.OsUtils", true, loader);
            assertEquals(classes.toString(), OsUtils.getMainPath(isolated));
        }
    }
}
