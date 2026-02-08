package com.cirms.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.cirms.model.Crime;
import com.cirms.model.Criminal;

/**
 * Utility class containing helper methods for CIRMS
 */
public class CriminalUtils {
    
    // Date formatter for consistent date formatting
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    
    // Private constructor to prevent instantiation
    private CriminalUtils() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Format a date using the standard format
     * @param date The date to format
     * @return The formatted date string
     */
    public static String formatDate(Date date) {
        if (date == null) return "";
        return DATE_FORMAT.format(date);
    }
    
    /**
     * Parse a date string using the standard format
     * @param dateStr The date string to parse
     * @return The parsed Date object
     * @throws ParseException if the date string cannot be parsed
     */
    public static Date parseDate(String dateStr) throws ParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        return DATE_FORMAT.parse(dateStr);
    }
    
    /**
     * Calculate the age based on date of birth
     * @param dateOfBirth The date of birth
     * @return The calculated age
     */
    public static int calculateAge(Date dateOfBirth) {
        if (dateOfBirth == null) return 0;
        
        Date now = new Date();
        long diffInMillis = now.getTime() - dateOfBirth.getTime();
        
        // Convert difference to years (approximation)
        return (int) (diffInMillis / (1000L * 60 * 60 * 24 * 365));
    }
    
    /**
     * Get the most common crime type from a list of criminals
     * @param criminals The list of criminals to analyze
     * @return The most common crime type, or null if no crimes
     */
    public static String getMostCommonCrimeType(List<Criminal> criminals) {
        if (criminals == null || criminals.isEmpty()) return null;
        
        // Count crime types
        Map<String, Long> typeCounts = criminals.stream()
                .flatMap(c -> c.getCrimeHistory().stream())
                .collect(Collectors.groupingBy(Crime::getType, Collectors.counting()));
        
        if (typeCounts.isEmpty()) return null;
        
        // Find type with highest count
        return typeCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }
    
    /**
     * Filter criminals by a custom predicate
     * @param criminals The list of criminals to filter
     * @param predicate The predicate to filter by
     * @return Filtered list of criminals
     */
    public static List<Criminal> filterCriminals(List<Criminal> criminals, Predicate<Criminal> predicate) {
        if (criminals == null) return null;
        
        return criminals.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }
    
    /**
     * Search for a specific text in criminal records
     * @param criminals The list of criminals to search
     * @param searchText The text to search for
     * @return List of criminals matching the search
     */
    public static List<Criminal> searchCriminals(List<Criminal> criminals, String searchText) {
        if (criminals == null || searchText == null || searchText.trim().isEmpty()) {
            return criminals;
        }
        
        String text = searchText.toLowerCase().trim();
        
        return criminals.stream()
                .filter(c -> 
                    (c.getFirstName() != null && c.getFirstName().toLowerCase().contains(text)) ||
                    (c.getLastName() != null && c.getLastName().toLowerCase().contains(text)) ||
                    (c.getLastKnownLocation() != null && c.getLastKnownLocation().toLowerCase().contains(text)) ||
                    (c.getNationalId() != null && c.getNationalId().toLowerCase().contains(text)) ||
                    (c.getNotes() != null && c.getNotes().toLowerCase().contains(text))
                )
                .collect(Collectors.toList());
    }
    
    /**
     * Format a threat level as a user-friendly string with symbol
     * @param threatLevel The threat level to format
     * @return Formatted threat level string
     */
    public static String formatThreatLevel(String threatLevel) {
        if (threatLevel == null) return "Unknown";
        
        switch (threatLevel) {
            case Criminal.THREAT_HIGH:
                return "⚠️ High";
            case Criminal.THREAT_MEDIUM:
                return "⚠ Medium";
            case Criminal.THREAT_LOW:
                return "✓ Low";
            default:
                return threatLevel;
        }
    }
    
    /**
     * Generate crime statistics report
     * @param criminals The list of criminals to analyze
     * @return Statistics report as a string
     */
    public static String generateStatisticsReport(List<Criminal> criminals) {
        if (criminals == null || criminals.isEmpty()) {
            return "No criminals in database.";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("CIRMS Crime Statistics Report\n");
        report.append("=============================\n\n");
        
        report.append("Total criminals: ").append(criminals.size()).append("\n");
        
        // Count by threat level
        Map<String, Long> threatCounts = criminals.stream()
                .collect(Collectors.groupingBy(Criminal::getThreatLevel, Collectors.counting()));
        
        report.append("\nThreat Level Distribution:\n");
        threatCounts.forEach((level, count) -> 
            report.append(level).append(": ").append(count).append("\n"));
        
        // Count by crime type
        Map<String, Long> crimeTypeCounts = criminals.stream()
                .flatMap(c -> c.getCrimeHistory().stream())
                .collect(Collectors.groupingBy(Crime::getType, Collectors.counting()));
        
        report.append("\nCrime Type Distribution:\n");
        crimeTypeCounts.forEach((type, count) -> 
            report.append(type).append(": ").append(count).append("\n"));
        
        // Conviction stats
        long convictedCount = criminals.stream().filter(Criminal::isConvicted).count();
        report.append("\nConviction Status:\n");
        report.append("Convicted: ").append(convictedCount)
              .append(" (").append(String.format("%.1f", (double)convictedCount/criminals.size()*100)).append("%)\n");
        report.append("Not Convicted: ").append(criminals.size() - convictedCount)
              .append(" (").append(String.format("%.1f", (double)(criminals.size()-convictedCount)/criminals.size()*100)).append("%)\n");
        
        // Repeat offender stats
        long repeatCount = criminals.stream().filter(Criminal::isRepeatOffender).count();
        report.append("\nRepeat Offenders: ").append(repeatCount)
              .append(" (").append(String.format("%.1f", (double)repeatCount/criminals.size()*100)).append("%)\n");
        
        return report.toString();
    }
} 