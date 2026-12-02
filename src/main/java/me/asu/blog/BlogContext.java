package me.asu.blog;

import java.nio.file.Path;
import lombok.Data;

@Data
public class BlogContext {

    String baseUrl = "http://localhost:8080";

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl == null || baseUrl.isEmpty() ? "/"
                : baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    public String getBaseUrl() {
        return baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    String home;
    String baseOutputPath;
    String pandocPath;

    Path src;
    Path assets;

    Path   postSrc;
    Path   postTarget;
    String postContextPath;

    Path index;
    Path tag;
    Path archive;

    Path   wikiSrc;
    Path   wikiTarget;
    Path   wikiIndex;
    String wikiContextPath;

    Path   reprintSrc;
    Path   reprintTarget;
    Path   reprintIndex;
    String reprintContextPath;

    Path bookSrc;
    Path bookTarget;

}
