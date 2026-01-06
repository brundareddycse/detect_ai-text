import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TextPreprocessor {

    /**
     * Splits text into sentences.
     */
    public static List<String> splitSentences(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new ArrayList<>();
        }
        // Split by period, exclamation, or question mark followed by whitespace
        return Arrays.asList(text.trim().split("[.!?]+(\\s+|$)"));
    }

    /**
     * Cleans text and splits it into a list of lowercase tokens (words).
     */
    public static List<String> tokenize(String text) {
        if (text == null || text.isEmpty()) {
            return new ArrayList<>();
        }
        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9\\s]", "");
        
        return Arrays.stream(cleaned.split("\\s+"))
                     .filter(s -> !s.isEmpty())
                     .collect(Collectors.toList());
    }
}
