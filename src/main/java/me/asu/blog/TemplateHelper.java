package me.asu.blog;

import asu.fastm.FastEx;
import asu.fastm.FastmConfig;
import net.util.FileEncodingUtils;

public class TemplateHelper {

    public static void init(String templatesDir) {
        try {
            FileEncodingUtils.setDefaultEncoding("UTF-8");
            FastmConfig.setTemplateDir(templatesDir);
            // FastmConfig.setTemplateDir 会调用  Parser.setParserContext
//            net.fastm.Parser.setParserContext("src/main/templates");
            FastmConfig.loadFastmConfigByFilePath(templatesDir + "/fastm.xml");
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to load templates from " + templatesDir, e);
        }
    }

    public static String parse(String templateName, Object value)
    throws Exception {
        return FastEx.parse(templateName, value);
    }
}
