package aigest.output

import aigest.util.Result

import groovy.transform.CompileStatic

import java.nio.file.Files
import java.nio.file.Path
import java.util.stream.Collectors
import java.util.stream.Stream

@CompileStatic
final class Cleaner {

    private static final String PREFIX = 'aigest-'
    private static final String SUFFIX = '.xml'

    private Cleaner() { }

    static final class CleanReport {

        final Path targetDir
        final List<Path> deletedFiles

        CleanReport(Path targetDir, List<Path> deletedFiles) {
            this.targetDir = targetDir
            this.deletedFiles = Collections.unmodifiableList(new ArrayList<Path>(deletedFiles))
        }

    }

    static Result<CleanReport, String> clean(Path repoRoot) {
        repoRoot == null || !Files.exists(repoRoot)
            ? Result.<CleanReport, String>err("Target directory does not exist: ${repoRoot}")
            : (!Files.isDirectory(repoRoot)
                ? Result.<CleanReport, String>err("Target path is not a directory: ${repoRoot}")
                : Result.<CleanReport>trying("cleaning ${repoRoot}") {
                    List<Path> matches
                    Files.list(repoRoot).withCloseable { Stream<Path> stream ->
                        matches = stream
                            .filter { Path p -> Files.isRegularFile(p) && isGeneratedXml(p) }
                            .sorted()
                            .collect(Collectors.<Path>toList())
                    }

                    List<Path> deleted = new ArrayList<Path>(matches.size())
                    for (Path file : matches) {
                        if (Files.deleteIfExists(file)) {
                            deleted.add(file)
                        }
                    }

                    new CleanReport(repoRoot, deleted)
                })
    }

    private static boolean isGeneratedXml(Path file) {
        file.getFileName().with { fileName ->
                fileName == null
                    ? false
                    : fileName.toString().with { name ->
                        name.startsWith(PREFIX) &&
                            name.endsWith(SUFFIX) &&
                            name.length() > PREFIX.length() + SUFFIX.length()
                    }
        }
    }

}
