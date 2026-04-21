package com.paytend.verification.core.validation;

import com.ibm.icu.text.Normalizer2;
import org.apache.commons.codec.language.Soundex;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * International name matching service.
 * Local replacement for com.paytend.common.validation.service.InternationalNameService.
 */
@Component
public class InternationalNameService {

    private static final Normalizer2 NORMALIZER = Normalizer2.getNFDInstance();
    private static final Soundex SOUNDEX = new Soundex();

    // Alias dictionary
    private static final Map<String, String> ALIAS_MAP = new HashMap<>();
    static {
        ALIAS_MAP.put("tom", "thomas");
        ALIAS_MAP.put("liz", "elizabeth");
        ALIAS_MAP.put("beth", "elizabeth");
        ALIAS_MAP.put("johnny", "john");
        ALIAS_MAP.put("kate", "katherine");
        ALIAS_MAP.put("kathy", "katherine");
        ALIAS_MAP.put("j", "john");
        ALIAS_MAP.put("maggie", "margaret");
        ALIAS_MAP.put("alex", "alexander");
        ALIAS_MAP.put("ben", "benjamin");
        ALIAS_MAP.put("bob", "robert");
        ALIAS_MAP.put("bill", "william");
        ALIAS_MAP.put("joe", "joseph");
    }

    public static boolean checkAccountName(String referenceName, String inputName) {
        if (referenceName == null || inputName == null) return false;

        referenceName = normalizeUnicode(referenceName).trim().toLowerCase().replace("-", " ");
        inputName = normalizeUnicode(inputName).trim().toLowerCase().replace("-", " ");

        boolean phoneticMatch = isPhoneticallySimilar(referenceName, inputName);

        String[] parts1 = applyAlias(referenceName.split(" "));
        String[] parts2 = applyAlias(inputName.split(" "));

        if (parts1.length < 2 || parts2.length < 2) return false;

        Set<String> nameSet1 = new HashSet<>(Arrays.asList(parts1));
        Set<String> nameSet2 = new HashSet<>(Arrays.asList(parts2));

        // Jaccard similarity
        Set<String> intersection = new HashSet<>(nameSet1);
        intersection.retainAll(nameSet2);
        Set<String> union = new HashSet<>(nameSet1);
        union.addAll(nameSet2);
        double jaccardScore = ((double) intersection.size() / union.size()) * 100;

        // Levenshtein average similarity
        double levenshteinScore = getAvgLevenshteinSimilarity(parts1, parts2);

        // Subset match
        boolean subsetMatch = nameSet1.containsAll(nameSet2) || nameSet2.containsAll(nameSet1);

        // Alias match
        boolean aliasMatch = !Arrays.equals(referenceName.split(" "), parts1)
            || !Arrays.equals(inputName.split(" "), parts2);

        // Weighted score
        double score = 0;
        score += jaccardScore * 0.3;
        score += levenshteinScore * 0.4;
        if (phoneticMatch) score += 15;
        if (aliasMatch) score += 10;
        if (subsetMatch) score += 5;

        return Math.min(score, 100) >= 85;
    }

    public static String normalizeUnicode(String input) {
        if (input == null) return "";
        return NORMALIZER.normalize(input)
            .replaceAll("\\p{M}", "")
            .replaceAll("[^\\p{IsAlphabetic} ]", "")
            .trim()
            .toLowerCase();
    }

    private static boolean isPhoneticallySimilar(String name1, String name2) {
        try {
            return SOUNDEX.encode(name1).equals(SOUNDEX.encode(name2));
        } catch (Exception e) {
            return false;
        }
    }

    private static double getAvgLevenshteinSimilarity(String[] parts1, String[] parts2) {
        LevenshteinDistance lev = new LevenshteinDistance();
        double total = 0;
        int count = 0;
        for (String w1 : parts1) {
            double maxSim = 0;
            for (String w2 : parts2) {
                int dist = lev.apply(w1, w2);
                double sim = (1.0 - (double) dist / Math.max(w1.length(), w2.length())) * 100;
                if (w1.length() == 1 && w2.startsWith(w1)) sim = 90.0;
                if (w2.length() == 1 && w1.startsWith(w2)) sim = 90.0;
                maxSim = Math.max(maxSim, sim);
            }
            total += maxSim;
            count++;
        }
        return total / count;
    }

    private static String[] applyAlias(String[] parts) {
        return Arrays.stream(parts)
            .map(p -> ALIAS_MAP.getOrDefault(p.toLowerCase(), p.toLowerCase()))
            .toArray(String[]::new);
    }
}
