package com.sem3_5.elections.utils;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

/**
 * A helper-class used for traversing a directory structure which contains the Dutch election data.
 */
public class PathUtils {

    public static List<Path> findFilesToScan(String sourceLocation, String prefix) throws IOException {
        List<Path> filesToScan = new ArrayList<>();
        Files.walkFileTree(Path.of(sourceLocation), new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String fileName = file.getFileName().toString();
                if (fileName.startsWith(prefix) && fileName.endsWith(".xml"))
                    filesToScan.add(file);
                return FileVisitResult.CONTINUE;
            }
        });
        return filesToScan;
    }

    public static String getResourcePath(String resourceName) {
        // 1. Absolute path — done immediately
        if (Path.of(resourceName).toFile().isDirectory()) {
            return resourceName;
        }

        // Trim leading slashes for relative searches
        String relName = resourceName;
        while (relName.startsWith("/")) relName = relName.substring(1);

        try {
            // 2. Classpath resource — only works for file:// URIs (not jar://)
            //    When running from a fat JAR the URI scheme is "jar:" and
            //    new File(url.toURI()) would throw "URI is not hierarchical".
            URL url = PathUtils.class.getResource(resourceName);
            if (url != null && "file".equals(url.getProtocol())) {
                return new File(url.toURI()).getPath();
            }

            // 3. Known fixed locations — works in Docker (volume mounts) and
            //    on developer machines (data-files / Downloads folders).
            String[] knownRoots = {
                "/data-files",
                "/Downloads",
                System.getProperty("user.dir"),
                System.getProperty("user.home") + "/data-files",
                System.getProperty("user.home") + "/Downloads"
            };
            for (String root : knownRoots) {
                Path candidate = Path.of(root, relName);
                if (Files.isDirectory(candidate)) return candidate.toString();
            }

            // 4. Walk up from classpath root — works when running from an
            //    exploded classpath (IDE, mvn spring-boot:run).
            url = PathUtils.class.getResource("/");
            if (url != null && "file".equals(url.getProtocol())) {
                URI projectRootURI = url.toURI();
                while (projectRootURI.getPath().length() > 1) {
                    projectRootURI = projectRootURI.resolve("..");
                    Path candidate = Path.of(new File(projectRootURI.resolve("data-files/").resolve(relName)).getPath());
                    if (Files.isDirectory(candidate)) return candidate.toString();
                    candidate = Path.of(new File(projectRootURI.resolve("Downloads/").resolve(relName)).getPath());
                    if (Files.isDirectory(candidate)) return candidate.toString();
                }
            }

            return null;

        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

}
