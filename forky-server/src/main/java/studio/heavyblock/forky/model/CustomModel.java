package studio.heavyblock.forky.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CustomModel {
    private static final Pattern BLOCK_STATE_PATTERN = Pattern.compile("(?i)([\"']?block_state[\"']?\\s*:\\s*\\{)");
    private static final Pattern ID_PATTERN = Pattern.compile("(?i)(^|[{,;\\s])[\"']?id[\"']?\\s*:");
    private static final Pattern PROPS_PATTERN = Pattern.compile("(?i)(^|[{,;\\s])[\"']?properties[\"']?\\s*:");

    private final String name;
    private final String version;
    private final String type;
    private final String projectId;
    private final List<String> passengers;
    private final Map<String, ModelAnimation> animations;

    public CustomModel(String name, String version, String type, String projectId,
                       List<String> passengers, Map<String, ModelAnimation> animations) {
        this.name = name;
        this.version = version != null ? version : "1.21.11";
        this.type = type != null ? type : "modelOnly";
        this.projectId = projectId;
        this.passengers = new ArrayList<>();
        List<String> extracted = extractEntitySnbtList(passengers);
        for (String p : extracted) {
            this.passengers.add(sanitizeSnbt(p));
        }
        this.animations = animations != null ? animations : new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getType() {
        return type;
    }

    public String getProjectId() {
        return projectId;
    }

    public List<String> getPassengers() {
        return Collections.unmodifiableList(passengers);
    }

    public Map<String, ModelAnimation> getAnimations() {
        return Collections.unmodifiableMap(animations);
    }

    public ModelAnimation getAnimation(String key) {
        return animations.get(key);
    }

    public boolean hasAnimations() {
        return !animations.isEmpty();
    }

    /**
     * Splits comma-separated SNBT entity lists that BDEngine may group into single strings.
     */
    public static List<String> extractEntitySnbtList(List<String> rawList) {
        List<String> entities = new ArrayList<>();
        if (rawList == null) return entities;

        for (String s : rawList) {
            if (s == null || s.isBlank()) continue;
            int idx = 0;
            int len = s.length();
            while (idx < len) {
                int start = s.indexOf('{', idx);
                if (start == -1) break;

                int depth = 0;
                boolean inQuotes = false;
                char quoteChar = 0;
                int end = -1;
                boolean skip = false;

                for (int i = start; i < len; i++) {
                    if (skip) {
                        skip = false;
                        continue;
                    }
                    char c = s.charAt(i);
                    if (c == '\\' && inQuotes) {
                        skip = true;
                        continue;
                    }
                    if (c == '"' || c == '\'') {
                        if (!inQuotes) {
                            inQuotes = true;
                            quoteChar = c;
                        } else if (c == quoteChar) {
                            inQuotes = false;
                        }
                    } else if (!inQuotes) {
                        if (c == '{') {
                            depth++;
                        } else if (c == '}') {
                            depth--;
                            if (depth == 0) {
                                end = i;
                                break;
                            }
                        }
                    }
                }

                if (end != -1) {
                    entities.add(s.substring(start, end + 1));
                    idx = end + 1;
                } else {
                    break;
                }
            }
        }
        return entities;
    }

    /**
     * Normalizes BDEngine SNBT strings to ensure 100% compatibility with Minecraft 1.21.
     * Specifically converts legacy/Bedrock format inside block_state:
     * - id: "..." -> Name: "..."
     * - properties: {...} -> Properties: {...}
     * while leaving the outer entity id ("minecraft:block_display") untouched.
     */
    public static String sanitizeSnbt(String snbt) {
        if (snbt == null || snbt.isEmpty() || !snbt.toLowerCase().contains("block_state")) {
            return snbt;
        }

        Matcher matcher = BLOCK_STATE_PATTERN.matcher(snbt);
        StringBuilder sb = new StringBuilder();
        int lastIdx = 0;

        while (matcher.find(lastIdx)) {
            int openBrace = matcher.end() - 1;

            sb.append(snbt, lastIdx, openBrace);

            int closeBrace = findMatchingBrace(snbt, openBrace);
            if (closeBrace == -1) {
                sb.append(snbt.substring(openBrace));
                lastIdx = snbt.length();
                break;
            }

            String content = snbt.substring(openBrace, closeBrace + 1);
            String sanitized = ID_PATTERN.matcher(content).replaceAll("$1Name:");
            sanitized = PROPS_PATTERN.matcher(sanitized).replaceAll("$1Properties:");

            sb.append(sanitized);
            lastIdx = closeBrace + 1;
        }

        if (lastIdx < snbt.length()) {
            sb.append(snbt.substring(lastIdx));
        }

        return sb.toString();
    }

    private static int findMatchingBrace(String s, int openIdx) {
        int depth = 1;
        boolean inQuotes = false;
        char quoteChar = 0;

        for (int i = openIdx + 1; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && inQuotes) {
                i++;
                continue;
            }
            if (c == '"' || c == '\'') {
                if (!inQuotes) {
                    inQuotes = true;
                    quoteChar = c;
                } else if (c == quoteChar) {
                    inQuotes = false;
                }
            } else if (!inQuotes) {
                if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }
}
