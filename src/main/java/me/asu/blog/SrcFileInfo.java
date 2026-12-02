package me.asu.blog;

import java.nio.file.Path;
import java.util.Date;
import lombok.Data;

@Data
public class SrcFileInfo {

    Path     path;
    long     lastModified;
    String[] fileTags;
    String   title;
    Date     articleDate;
    String   description;
    // 转发
    String   author;
    // 转发来源
    String   authorWebsite;
    String   project;
    String   destUrl;

    public String getTitle() {
        if (title != null && !title.isEmpty()) return title;
        if (path == null) return title;
        String name = path.getFileName().toString();
        int extension = name.lastIndexOf('.');
        return extension < 0 ? name : name.substring(0, extension);
    }

    public Path getOutputPath(Path sourceRoot) {
        Path relative = sourceRoot.relativize(path);
        String name = relative.getFileName().toString();
        if (name.endsWith(".org") || name.endsWith(".md")) {
            return relative.resolveSibling(name.substring(0, name.lastIndexOf('.')) + ".html");
        }
        return relative;
    }
}
