package src.school;

import java.util.*;

/**
 * TextAnalysisTool
 *
 * A simple console-based text analysis program that:
 *  - reads a paragraph or long text from the user
 *  - counts total characters and words
 *  - finds the most common character (case-insensitive)
 *  - finds the frequency of a character (case-insensitive)
 *  - finds the frequency of a word (case-insensitive)
 *  - counts the number of unique words (case-insensitive)
 *
 * This program is written to match the assignment requirements:
 *  - clear variable names
 *  - input validation
 *  - good program structure and comments
 */
@SuppressWarnings("java:S106") // ignore Sonar warning about using System.out for this console app
public class TextAnalysisTool {

    public static void main(String[] args) {

        // try-with-resources automatically closes the Scanner to avoid resource leaks
        try (Scanner scanner = new Scanner(System.in)) {

            // 1. USER INPUT
            System.out.println("=== TEXT ANALYSIS TOOL ===");
            System.out.println("Enter a paragraph or long text, then press Enter:");
            String text = scanner.nextLine();

            // Simple input validation – make sure the user entered something
            if (text.trim().isEmpty()) {
                System.out.println("Error: You must enter some text to analyze.");
                return; // stop the program if input is empty
            }

            // 2. CHARACTER COUNT (including spaces and punctuation)
            int totalCharacters = text.length();
            System.out.println("\nTotal number of characters: " + totalCharacters);

            // 3. WORD COUNT (words separated by spaces)
            // Use \\s+ to handle multiple spaces between words
            String[] words = text.trim().split("\\s+");
            int totalWords = words.length;
            System.out.println("Total number of words: " + totalWords);

            // 4. MOST COMMON CHARACTER (case-insensitive, ignoring whitespace)
            Character mostCommonChar = findMostCommonCharacter(text);
            if (mostCommonChar != null) {
                System.out.println("Most common character (ignoring spaces, case-insensitive): "
                        + mostCommonChar);
            } else {
                System.out.println("No valid characters found to determine the most common character.");
            }

            // 5. CHARACTER FREQUENCY (case-insensitive)
            System.out.print("\nEnter a character to find its frequency: ");
            String charInput = scanner.nextLine();

            // Input validation for character query
            if (charInput.isEmpty()) {
                System.out.println("Error: No character entered.");
                return;
            }

            char targetChar = charInput.charAt(0);
            int charFrequency = countCharacterFrequency(text, targetChar);
            System.out.println("Frequency of '" + targetChar + "' (case-insensitive): "
                    + charFrequency);

            // 6. WORD FREQUENCY (case-insensitive)
            System.out.print("\nEnter a word to find its frequency: ");
            String targetWord = scanner.nextLine().trim();

            if (targetWord.isEmpty()) {
                System.out.println("Error: No word entered.");
                return;
            }

            int wordFrequency = countWordFrequency(words, targetWord);
            System.out.println("Frequency of \"" + targetWord + "\" (case-insensitive): "
                    + wordFrequency);

            // 7. UNIQUE WORDS (case-insensitive)
            int uniqueWordCount = countUniqueWords(words);
            System.out.println("\nNumber of unique words (case-insensitive): "
                    + uniqueWordCount);

            System.out.println("\n=== ANALYSIS COMPLETE ===");
        }
    }

    /**
     * Finds the most common character in the text.
     * - Case-insensitive (treats 'A' and 'a' as the same)
     * - Ignores whitespace characters (spaces, tabs, new lines)
     *
     * @param text the input text
     * @return the most common character, or null if no characters found
     */
    private static Character findMostCommonCharacter(String text) {
        Map<Character, Integer> frequencyMap = new HashMap<>();

        for (char ch : text.toCharArray()) {
            // Ignore whitespace characters
            if (Character.isWhitespace(ch)) {
                continue;
            }

            // Convert to lowercase to make it case-insensitive
            char lower = Character.toLowerCase(ch);
            frequencyMap.put(lower, frequencyMap.getOrDefault(lower, 0) + 1);
        }

        if (frequencyMap.isEmpty()) {
            return null;
        }

        Character mostCommon = null;
        int maxCount = 0;

        // Find the character with the highest frequency
        for (Map.Entry<Character, Integer> entry : frequencyMap.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostCommon = entry.getKey();
            }
        }

        return mostCommon;
    }

    /**
     * Counts how many times a given character appears in the text.
     * This comparison is case-insensitive.
     *
     * @param text   the input text
     * @param target the character to count
     * @return the frequency of the character in the text
     */
    private static int countCharacterFrequency(String text, char target) {
        int count = 0;
        char targetLower = Character.toLowerCase(target);

        for (char ch : text.toCharArray()) {
            if (Character.toLowerCase(ch) == targetLower) {
                count++;
            }
        }

        return count;
    }

    /**
     * Counts how many times a given word appears in the word array.
     * Comparison is case-insensitive.
     *
     * @param words      array of words from the original text
     * @param targetWord the word to search for
     * @return the frequency of the word in the text
     */
    private static int countWordFrequency(String[] words, String targetWord) {
        int count = 0;
        String targetLower = targetWord.toLowerCase();

        for (String word : words) {
            if (word.toLowerCase().equals(targetLower)) {
                count++;
            }
        }

        return count;
    }

    /**
     * Counts the number of unique words in the given array.
     * Comparison is case-insensitive, so "Java" and "java" are treated as the same word.
     *
     * @param words array of words from the original text
     * @return the number of unique words
     */
    private static int countUniqueWords(String[] words) {
        Set<String> uniqueWords = new HashSet<>();

        for (String word : words) {
            String trimmed = word.trim();
            if (!trimmed.isEmpty()) {
                uniqueWords.add(trimmed.toLowerCase());
            }
        }

        return uniqueWords.size();
    }
}
