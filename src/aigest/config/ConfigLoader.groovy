package aigest.config

import aigest.rules.DirMatcher.DirAllow
import aigest.rules.DirMatcher.DirIgnore
import aigest.rules.DirMatcher.DirRule

import aigest.rules.ExtMatcher.ExtAllow
import aigest.rules.ExtMatcher.ExtIgnore
import aigest.rules.ExtMatcher.ExtRule

import aigest.rules.IncludeOnlyMatcher.IncludeOnlyRule

import aigest.rules.RegexSet

import aigest.util.PathUtils
import aigest.util.Result

import groovy.json.JsonSlurper
import groovy.transform.CompileStatic

import java.nio.file.Files
import java.nio.file.Path

@CompileStatic
final class ConfigLoader {

    private ConfigLoader() { }

    static Result<Config.ConfigFile, String> loadRepo(Path repoRoot) {
        load(repoRoot.resolve('aigest.json'))
    }

    static Result<Config.ConfigFile, String> load(Path file) {
        if (file == null || !Files.isRegularFile(file)) {
            return Result.<Config.ConfigFile, String>ok(Config.ConfigFile.EMPTY)
        }

        Result.<Config.ConfigFile>trying("parsing ${file}") {
            (new JsonSlurper().parse(file.toFile())).with { parsed ->
                !(parsed instanceof Map)
                    ? Config.ConfigFile.EMPTY
                    : fromMap((Map) parsed)
            }
        }
    }

    private static Config.ConfigFile fromMap(Map root) {
        boolean overrideGlobal = truthy(root.get('override'))

        Map<String, ExtRule> extRules = parseExtRules(root.get('ext'))
        Map<String, DirRule> dirRules = parseDirRules(root.get('dir'))
        Map<String, Config.ProfileSpec> profiles = parseProfiles(root.get('profiles'))
        IncludeOnlyRule includeOnly = parseIncludeOnly(root.get('includeOnly'))
        Set<String> excludeFiles = parseExcludeFiles(root.get('excludeFile'))

        new Config.ConfigFile(
            overrideGlobal,
            extRules,
            dirRules,
            profiles,
            includeOnly,
            excludeFiles
        )
    }

    private static Set<String> parseExcludeFiles(Object raw) {
        List<String> rawItems = raw instanceof String
            ? Collections.singletonList((String) raw)
            : toStringList(raw)

        Set<String> result = new LinkedHashSet<String>()

        for (String item : rawItems) {
            String norm = PathUtils.normalizeRelPath(item)
            if (!norm.isEmpty()) {
                result.add(norm)
            }
        }

        result
    }

    private static IncludeOnlyRule parseIncludeOnly(Object raw) {
        (!(raw instanceof Map))
            ? IncludeOnlyRule.None.INSTANCE
            : ((Map) raw).with { m ->
                IncludeOnlyRule.of(
                    toStringList(m.get('dirs')),
                    toStringList(m.get('files')))
            }
    }

    private static Map<String, ExtRule> parseExtRules(Object raw) {
        Map<String, ExtRule> result = new LinkedHashMap<>()

        if (!(raw instanceof Map)) return result

        for (Map.Entry entry : ((Map) raw).entrySet()) {
            String key = PathUtils.normalizeExt(String.valueOf(entry.key))
            ExtRule rule = parseExtRule(entry.value)

            if (rule != null) {
                result.put(key, rule)
            }
        }

        result
    }

    private static ExtRule parseExtRule(Object raw) {
        (!(raw instanceof Map))
            ? null
            : ((Map) raw).with { m ->
                truthy(m.get('ignore'))
                    ? ExtIgnore.INSTANCE
                    :         new ExtAllow(
                toStringList(m.get('ignoreAllIn')),
                toRegexSetMap(m.get('ignoreAllRegexIn')),
                 RegexSet.fromStrings(toStringList(m.get('ignoreAllRegex')))
                                )
            }
    }

    private static Map<String, DirRule> parseDirRules(Object raw) {
        Map<String, DirRule> result = new LinkedHashMap<>()

        if (!(raw instanceof Map)) {
            return result
        }

        for (Map.Entry entry : ((Map) raw).entrySet()) {
            String key = PathUtils.normalizeRelPath(String.valueOf(entry.key))
            DirRule rule = parseDirRule(entry.value)

            if (rule != null) {
                result.put(key, rule)
            }
        }

        result
    }

    private static DirRule parseDirRule(Object raw) {
        if (!(raw instanceof Map)) return null

        Map m = (Map) raw

        if (truthy(m.get('ignore'))) {
            return DirIgnore.INSTANCE
        }

        List<String> ignoreAllOfExt = toStringList(m.get('ignoreAllOfExt'))
        Object rawRegex = m.get('ignoreAllRegex')

        RegexSet unbounded = RegexSet.EMPTY
        Map<Integer, RegexSet> depthMap = new LinkedHashMap<>()

        if (rawRegex instanceof List) {
            unbounded = RegexSet.fromStrings(toStringList(rawRegex))
        } else if (rawRegex instanceof Map) {
            for (Map.Entry e : ((Map) rawRegex).entrySet()) {
                String k = String.valueOf(e.key)
                List<String> patterns = toStringList(e.value)

                if (k.equalsIgnoreCase('Infinity')) {
                    unbounded = RegexSet.fromStrings(patterns)
                } else {
                    try {
                        depthMap.put(Integer.parseInt(k), RegexSet.fromStrings(patterns))
                    } catch (NumberFormatException ignored) {
                    // handler
                    }
                }
            }
        }

        new DirAllow(ignoreAllOfExt, unbounded, depthMap)
    }

    private static Map<String, Config.ProfileSpec> parseProfiles(Object raw) {
        Map<String, Config.ProfileSpec> result = new LinkedHashMap<>()

        if (!(raw instanceof Map)) {
            return result
        }

        for (Map.Entry entry : ((Map) raw).entrySet()) {
            if (!(entry.value instanceof Map)) {
                continue
            }

            Map m = (Map) entry.value

            result.put(String.valueOf(entry.key), new Config.ProfileSpec(
                truthy(m.get('override')),
                parseExtRules(m.get('ext')),
                parseDirRules(m.get('dir')),
                parseIncludeOnly(m.get('includeOnly')),
                parseExcludeFiles(m.get('excludeFile'))
            ))
        }

        result
    }

    private static boolean truthy(Object o) {
        o instanceof Boolean && (Boolean) o
    }

    private static List<String> toStringList(Object raw) {
        raw instanceof List
            ? ((List) raw)
                .findAll { Object o -> o != null }
                .collect { Object o -> String.valueOf(o) }
            : Collections.<String>emptyList()
    }

    private static Map<String, RegexSet> toRegexSetMap(Object raw) {
        Map<String, RegexSet> result = new LinkedHashMap<>()

        if (!(raw instanceof Map)) {
            return result
        }

        for (Map.Entry e : ((Map) raw).entrySet()) {
            result.put(
                PathUtils.normalizeRelPath(String.valueOf(e.key)),
                RegexSet.fromStrings(toStringList(e.value))
            )
        }

        result
    }

}
