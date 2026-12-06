package sk.upjs.ics.achievement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import sk.upjs.ics.entity.AlgorithmType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory pattern: JSON text -> AchievementCriterion.
 * <pre>
 * {"type":"FIRST_SOLVE"}                                   solved at least one challenge
 * {"type":"SOLVE_COUNT","count":3}                         solved at least 3 different challenges
 * {"type":"FAST_SOLVE","maxSeconds":30}                    solved something in 30 s or less
 * {"type":"TOTAL_SCORE","score":100}                       total score at least 100
 * {"type":"TYPE_SOLVE_COUNT","algorithmType":"TRANSPOSITION","count":2}
 * {"type":"DIFFICULTY_SOLVED","minDifficulty":5}           solved a challenge of difficulty 5
 * </pre>
 */
public final class AchievementCriterionFactory {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** Ready-made JSON for the admin window (type -> example). */
    public static final Map<String, String> TEMPLATES = templates();

    private AchievementCriterionFactory() {
    }

    /** @throws IllegalArgumentException when the JSON is invalid, the type is unknown or a parameter is missing */
    public static AchievementCriterion create(String json) {
        JsonNode node = parse(json);
        String type = text(node, "type");
        return switch (type) {
            case "FIRST_SOLVE" -> (user, attempts) -> attempts.countSolvedChallenges(user.id()) >= 1;
            case "SOLVE_COUNT" -> {
                int count = integer(node, "count");
                yield (user, attempts) -> attempts.countSolvedChallenges(user.id()) >= count;
            }
            case "FAST_SOLVE" -> {
                int maxSeconds = integer(node, "maxSeconds");
                yield (user, attempts) -> attempts.existsSolvedWithinSeconds(user.id(), maxSeconds);
            }
            case "TOTAL_SCORE" -> {
                int score = integer(node, "score");
                yield (user, attempts) -> user.totalScore() != null && user.totalScore() >= score;
            }
            case "TYPE_SOLVE_COUNT" -> {
                AlgorithmType algorithmType = algorithmType(node);
                int count = integer(node, "count");
                yield (user, attempts) -> attempts.countSolvedChallengesByType(user.id(), algorithmType) >= count;
            }
            case "DIFFICULTY_SOLVED" -> {
                int minDifficulty = integer(node, "minDifficulty");
                yield (user, attempts) -> attempts.existsSolvedWithDifficultyAtLeast(user.id(), minDifficulty);
            }
            default -> throw new IllegalArgumentException("Unknown achievement criterion type: " + type);
        };
    }

    /** The criterion type for display, or "?" when the JSON is invalid. */
    public static String typeOf(String json) {
        try {
            return text(parse(json), "type");
        } catch (IllegalArgumentException e) {
            return "?";
        }
    }

    private static JsonNode parse(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Criteria must not be empty");
        }
        try {
            JsonNode node = MAPPER.readTree(json);
            if (node.isTextual()) {                       // tolerate JSON that was encoded twice
                node = MAPPER.readTree(node.asText());
            }
            if (!node.isObject()) {
                throw new IllegalArgumentException("Criteria must be a JSON object");
            }
            return node;
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalArgumentException("Criteria is not valid JSON: " + e.getOriginalMessage(), e);
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw new IllegalArgumentException("Missing text field '" + field + "'");
        }
        return value.asText();
    }

    private static int integer(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || !value.canConvertToInt()) {
            throw new IllegalArgumentException("Missing integer field '" + field + "'");
        }
        return value.asInt();
    }

    private static AlgorithmType algorithmType(JsonNode node) {
        String name = text(node, "algorithmType");
        try {
            return AlgorithmType.valueOf(name);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown algorithmType: " + name, e);
        }
    }

    private static Map<String, String> templates() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("FIRST_SOLVE", "{\"type\": \"FIRST_SOLVE\"}");
        m.put("SOLVE_COUNT", "{\"type\": \"SOLVE_COUNT\", \"count\": 3}");
        m.put("FAST_SOLVE", "{\"type\": \"FAST_SOLVE\", \"maxSeconds\": 30}");
        m.put("TOTAL_SCORE", "{\"type\": \"TOTAL_SCORE\", \"score\": 100}");
        m.put("TYPE_SOLVE_COUNT", "{\"type\": \"TYPE_SOLVE_COUNT\", \"algorithmType\": \"TRANSPOSITION\", \"count\": 2}");
        m.put("DIFFICULTY_SOLVED", "{\"type\": \"DIFFICULTY_SOLVED\", \"minDifficulty\": 5}");
        return java.util.Collections.unmodifiableMap(m);
    }
}
