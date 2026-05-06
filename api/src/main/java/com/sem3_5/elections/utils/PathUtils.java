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

    /**
     * Starting from @{code sourceLocation} searches the folder and any folder contained in it for files with the
     * specified {@code prefix}.
     *
     * @param sourceLocation the starting point for the search.
     * @param prefix         files beginning with this prefix are included in the resulting list.
     * @return A {@link List} containing all the files with the specified {@code prefix} find in this folder or any
     * folder contained in starting folder.
     * @throws IOException in case something went wrong while traversing the folders.
     */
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

    /**
     * Transforms a {@code resourceName} into an absolute path of that resource. If it does not exist at the expected
     * location it tries to fall back to a folder called {@code data-files} or {@code Downloads}.
     *
     * @param resourceName the resource to locate.
     * @return a fully qualified absolute path to the resource.
     */
    public static String getResourcePath(String resourceName) {
        if (resourceName == null) {
            return null;
        }

        // If it is an absolute directory name, we're done
        if (Path.of(resourceName).toFile().isDirectory()) {
            return resourceName;
        }

        try {
            // Remove leading slashes for relative path resolution
            String cleanResourceName = resourceName;
            while (cleanResourceName.startsWith("/")) {
                cleanResourceName = cleanResourceName.substring(1);
            }

            // First, try to find the resource relative to the current working directory
            String cwd = System.getProperty("user.dir");
            File resourceFile = new File(cwd, cleanResourceName);
            if (resourceFile.isDirectory()) {
                return resourceFile.getAbsolutePath();
            }

            // Try one folder up
            Path parentDir = Path.of(cwd).getParent();
            if (parentDir != null) {
                resourceFile = new File(parentDir.toFile(), cleanResourceName);
                if (resourceFile.isDirectory()) {
                    return resourceFile.getAbsolutePath();
                }
            }

            // Try from the JAR location
            try {
                String jarPath = new File(PathUtils.class.getProtectionDomain()
                        .getCodeSource()
                        .getLocation()
                        .toURI()).getParent();
                if (jarPath != null) {
                    resourceFile = new File(jarPath, cleanResourceName);
                    if (resourceFile.isDirectory()) {
                        return resourceFile.getAbsolutePath();
                    }

                    resourceFile = new File(jarPath, "data-files/" + cleanResourceName);
                    if (resourceFile.isDirectory()) {
                        return resourceFile.getAbsolutePath();
                    }
                }
            } catch (Exception ignored) {
            }

            // Try in data-files or Downloads subdirectories
            String resourcePath = new File(cwd, "data-files/" + cleanResourceName).getAbsolutePath();
            if (new File(resourcePath).isDirectory()) {
                return resourcePath;
            }

            resourcePath = new File(cwd, "Downloads/" + cleanResourceName).getAbsolutePath();
            if (new File(resourcePath).isDirectory()) {
                return resourcePath;
            }

            // If not found, try from classpath as a last resort
            URL url = PathUtils.class.getResource("/" + cleanResourceName);
            if (url != null && !"jar".equals(url.getProtocol()) && !"nested".equals(url.getProtocol())) {
                try {
                    return new File(url.toURI()).getAbsolutePath();
                } catch (Exception ignored) {
                }
            }

            return null;

        } catch (Exception e) {
            return null;
        }
    }

}
