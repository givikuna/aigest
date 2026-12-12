package aigest.cli

import groovy.transform.CompileStatic
import java.nio.file.Path
import java.nio.file.Paths

@CompileStatic
final class CliOptions {

    final String profileName
    final Path repoRoot
    final Path outputFile
    final Path globalConfigPath
    final boolean includeGitLogs
    final boolean showHelp
    final boolean showVersion
    final boolean clean

    CliOptions(
        String profileName,
        Path repoRoot,
        Path outputFile,
        Path globalConfigPath,
        boolean includeGitLogs,
        boolean showHelp,
        boolean showVersion,
        boolean clean = false
    ) {
        this.profileName = profileName
        this.repoRoot = repoRoot.toAbsolutePath().normalize()
        this.outputFile = outputFile.toAbsolutePath().normalize()
        this.globalConfigPath = globalConfigPath.toAbsolutePath().normalize()
        this.includeGitLogs = includeGitLogs
        this.showHelp = showHelp
        this.showVersion = showVersion
        this.clean = clean
    }

    static Path defaultGlobalConfigPath() {
        System.getenv('XDG_CONFIG_HOME').with { String xdg ->
            xdg?.trim()
                ? Paths.get(xdg, 'aigest', 'aigest.json')
                : Paths.get(System.getProperty('user.home', '.'), '.config', 'aigest', 'aigest.json')
        }
    }

}
