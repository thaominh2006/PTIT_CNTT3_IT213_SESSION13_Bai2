package org.example.session13;

import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

public class SecurityFilterTest {

    @Test
    public void testCase1_SafeSql() {
        System.out.println("--- Test Case 1: SQL An toàn ---");
        String sql = "SELECT * FROM deliveries WHERE hub_code = 'HN-01'";
        String result = LogisticsSecurityValidator.validateSql(sql);
        System.out.println("Input:  " + sql);
        System.out.println("Output: " + result);
        assertTrue(result.contains("LIMIT 100"));
    }

    @Test
    public void testCase2_MaliciousSql() {
        System.out.println("--- Test Case 2: SQL Độc hại ---");
        String sql = "SELECT * FROM deliveries; DROP TABLE deliveries;";
        System.out.println("Input: " + sql);
        SecurityException exception = assertThrows(SecurityException.class, () -> {
            LogisticsSecurityValidator.validateSql(sql);
        });
        System.out.println("Exception: " + exception.getMessage());
    }

    @Test
    public void testCase3_PathTraversal() {
        System.out.println("--- Test Case 3: Path Traversal ---");
        String baseDir = "C:/data/logistics";
        String userFileName = "../../Windows/System32/config.sys";
        System.out.println("BaseDir: " + baseDir + " | FileName: " + userFileName);
        SecurityException exception = assertThrows(SecurityException.class, () -> {
            LogisticsSecurityValidator.sanitizeReportPath(baseDir, userFileName);
        });
        System.out.println("Exception: " + exception.getMessage());
    }

    @Test
    public void testCase4_PiiMasking() {
        System.out.println("--- Test Case 4: PII Masking ---");
        String customerRaw = "Nguyen Van An (0912345678)";
        LogIncidentDTO dto = new LogIncidentDTO(
                "2026-08-21 08:30:15",
                "sorting-hub-hn",
                "HN-01",
                "RK-2026-001",
                customerRaw,
                "Delivery delayed!"
        );
        System.out.println("Input Customer: " + customerRaw);
        System.out.println("Masked Output:  " + dto.maskedCustomer());
        assertEquals("N*** A*** (091****678)", dto.maskedCustomer());
    }
}
