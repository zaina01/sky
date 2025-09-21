package com.sky.job.utils;

import java.io.IOException;
import java.net.URI;
import java.nio.file.*;
import java.util.Collections;

public class JarFileSystemReader {
    public static String readJsonFromJar(Path jarPath, String resourcePath) throws IOException {
        try (FileSystem fs = FileSystems.newFileSystem(jarPath, Collections.emptyMap())) {
            Path path = fs.getPath(resourcePath);
            return new String(Files.readAllBytes(path));
        }
    }
}
