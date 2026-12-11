package aigest

import groovy.transform.CompileStatic

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

@CompileStatic
final class Version {

    public static final String NAME = 'aigest'
    public static final String NUMBER = loadVersion()

    private static final String FALLBACK = 'unknown'

    private Version() { }

    static String banner() {
        "${NAME} v${NUMBER}"
    }

    private static String loadVersion() {
        String fromResource = readFromClasspath('/.version')
        if (fromResource != null) {
            return fromResource
        }

        String fromFile = readFromFile(Paths.get('.version'))
        if (fromFile != null) {
            return fromFile
        }

        FALLBACK
    }

    private static String readFromClasspath(String resourcePath) {
        try {
            InputStream stream = Version.class.getResourceAsStream(resourcePath)
            if (stream == null) {
                return null
            }

            stream.withCloseable { InputStream is ->
                String text = is.getText(StandardCharsets.UTF_8.name()).trim()
                text.isEmpty() ? null : text
            }
        } catch (IOException ignored) {
            null
        }
    }

    private static String readFromFile(Path path) {
        try {
            if (!Files.isRegularFile(path)) {
                return null
            }

            String text = Files.readString(path, StandardCharsets.UTF_8).trim()
            text.isEmpty() ? null : text
        } catch (IOException ignored) {
            null
        }
    }

}
