import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class AIDetector {

    public static class Result {
        public double burstiness; // Standard Deviation of Sentence Lengths
        public double complexity; // Average Word Length
        public boolean isLikelyAI;
        public double aiConfidence; // 0 to 100%

        public Result(double burstiness, double complexity, boolean isLikelyAI, double aiConfidence) {
            this.burstiness = burstiness;
            this.complexity = complexity;
            this.isLikelyAI = isLikelyAI;
            this.aiConfidence = aiConfidence;
        }
    }

    public static Result analyzeText(String text) {
        // IMPROVEMENT: We now split by Newlines (\n) as well as punctuation.
        // This catches AI-generated lists/bullet points which often lack periods.
        String[] rawSplits = text.trim().split("[.!?\\n]+");
        List<String> sentences = Arrays.stream(rawSplits)
                                       .map(String::trim)
                                       .filter(s -> !s.isEmpty())
                                       .collect(Collectors.toList());

        List<String> words = TextPreprocessor.tokenize(text);

        if (sentences.isEmpty() || words.isEmpty()) {
            return new Result(0, 0, false, 0);
        }

        // 1. Calculate Burstiness (Standard Deviation of Sentence Lengths)
        double[] sentenceLengths = sentences.stream()
                .mapToDouble(s -> TextPreprocessor.tokenize(s).size())
                .toArray();
        
        double avgLength = Arrays.stream(sentenceLengths).average().orElse(0);
        double variance = 0;
        for (double len : sentenceLengths) {
            variance += Math.pow(len - avgLength, 2);
        }
        double stdDev = Math.sqrt(variance / sentenceLengths.length); 

        // 2. Calculate Complexity (Average Word Length)
        double avgWordLength = words.stream()
                .mapToInt(String::length)
                .average()
                .orElse(0);

        // 3. Heuristic Scoring
        double aiScore = 0;

        // -- Burstiness Scoring --
        // AI lists are extremely consistent (Low SD).
        // Standard text is also fairly consistent compared to creative human writing.
        if (stdDev < 5.0) {
            aiScore += 80; 
        }
        // Lowered from 9.5 to 8.0 to avoid flagging chatty human text (like birthday wishes)
        else if (stdDev < 8.0) {
            aiScore += 40;
        }

        // -- Complexity Scoring --
        // AI tends to use "safe", slightly complex vocabulary (avg len 4.8 - 6.5)
        if (avgWordLength > 4.5 && avgWordLength < 6.5) {
            aiScore += 25;
        }

        // -- Human Markers (NEW) --
        // AI is usually formal. Slang ("u", "ur") and Emojis are strong human indicators.
        
        // Check for slang (case-insensitive "u", "ur", "idk", "lol")
        if (text.matches("(?i).*\\b(u|ur|idk|lol|lmao|thx|b4)\\b.*")) {
            aiScore -= 40; // Strong penalty to AI score
        }

        // Check for Emojis (Unicode ranges for common emojis)
        // Matches ranges: Emoticons, Dingbats, Transport/Map symbols, Enclosed alphanumerics
        Pattern emojiPattern = Pattern.compile("[\\x{1F300}-\\x{1F6FF}\\x{1F900}-\\x{1F9FF}\\x{2600}-\\x{26FF}\\x{2700}-\\x{27BF}]", Pattern.UNICODE_CHARACTER_CLASS);
        Matcher emojiMatcher = emojiPattern.matcher(text);
        if (emojiMatcher.find()) {
            aiScore -= 30; // Emojis usually mean human
        }

        // Cap at 100% and Floor at 0%
        double confidence = Math.max(0, Math.min(100, aiScore));
        
        // Strict threshold
        boolean isLikelyAI = confidence >= 50;

        return new Result(stdDev, avgWordLength, isLikelyAI, confidence);
    }
}