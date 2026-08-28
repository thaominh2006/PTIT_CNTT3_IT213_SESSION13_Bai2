package org.example.session13;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogisticsSecurityValidator {

    private static final String[] DANGEROUS_KEYWORDS = {
            "DROP", "DELETE", "UPDATE", "INSERT", "ALTER", "TRUNCATE", "--", ";"
    };

    public static String validateSql(String rawSql) {
        if (rawSql == null || rawSql.trim().isEmpty()) {
            throw new SecurityException("SQL cannot be empty");
        }
        
        String upperSql = rawSql.toUpperCase(Locale.ROOT);
        
        // Bắt buộc phải là SELECT
        if (!upperSql.trim().startsWith("SELECT")) {
            throw new SecurityException("Only SELECT queries are allowed.");
        }

        // Kiểm tra từ khóa nguy hiểm
        for (String keyword : DANGEROUS_KEYWORDS) {
            if (upperSql.contains(keyword)) {
                throw new SecurityException("SQL contains dangerous keyword or character: " + keyword);
            }
        }

        // Xử lý LIMIT 100
        Pattern limitPattern = Pattern.compile("LIMIT\\s+(\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = limitPattern.matcher(rawSql);
        
        if (matcher.find()) {
            int limitValue = Integer.parseInt(matcher.group(1));
            if (limitValue > 100) {
                return rawSql.substring(0, matcher.start()) + "LIMIT 100" + rawSql.substring(matcher.end());
            }
            return rawSql;
        } else {
            return rawSql.trim() + " LIMIT 100";
        }
    }

    public static Path sanitizeReportPath(String baseDirStr, String userFileName) {
        Path baseDir = Paths.get(baseDirStr).normalize().toAbsolutePath();
        Path userPath = baseDir.resolve(userFileName).normalize().toAbsolutePath();
        
        if (!userPath.startsWith(baseDir)) {
            throw new SecurityException("Path Traversal attack detected!");
        }
        return userPath;
    }
}
