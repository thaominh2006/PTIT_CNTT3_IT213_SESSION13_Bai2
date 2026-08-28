import org.example.session13.LogisticsSecurityValidator;
import org.example.session13.LogIncidentDTO;

public class RunTests {
    public static void main(String[] args) {
        System.out.println("=== BAT DAU KIEM THU ===");
        
        try {
            System.out.println("\n--- Test Case 1: SQL An toàn ---");
            String sql = "SELECT * FROM deliveries WHERE hub_code = 'HN-01'";
            String result = LogisticsSecurityValidator.validateSql(sql);
            System.out.println("Input:  " + sql);
            System.out.println("Output: " + result);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }

        try {
            System.out.println("\n--- Test Case 2: SQL Độc hại ---");
            String sql = "SELECT * FROM deliveries; DROP TABLE deliveries;";
            System.out.println("Input: " + sql);
            LogisticsSecurityValidator.validateSql(sql);
            System.out.println("Output: SHOULD HAVE FAILED");
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }

        try {
            System.out.println("\n--- Test Case 3: Path Traversal ---");
            String baseDir = "C:/data/logistics";
            String userFileName = "../../Windows/System32/config.sys";
            System.out.println("BaseDir: " + baseDir + " | FileName: " + userFileName);
            LogisticsSecurityValidator.sanitizeReportPath(baseDir, userFileName);
            System.out.println("Output: SHOULD HAVE FAILED");
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }

        try {
            System.out.println("\n--- Test Case 4: PII Masking ---");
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
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        System.out.println("\n=== KET THUC KIEM THU ===");
    }
}
