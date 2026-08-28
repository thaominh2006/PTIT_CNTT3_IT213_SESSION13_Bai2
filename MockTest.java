import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class MockTest {
    public static void main(String[] args) throws IOException {
        System.out.println("=== BAT DAU KIEM THU ARCHIVE TOOL ===");
        
        File logDir = new File("C:/data/logistics/old_logs");
        logDir.mkdirs();
        File log1 = new File(logDir, "app-2026-08-20.log");
        File log2 = new File(logDir, "db-2026-08-20.log");
        
        try (FileOutputStream fw = new FileOutputStream(log1)) {
            fw.write("Log file 1 content".getBytes());
        }
        try (FileOutputStream fw = new FileOutputStream(log2)) {
            fw.write("Log file 2 content".getBytes());
        }
        
        System.out.println("Da tao cac file log de kiem thu tai: " + logDir.getAbsolutePath());
        System.out.println("Thuc thi archiveOldLogsTool...");

        // Simulate logic
        String archiveDirStr = "C:/data/logistics/archives/";
        new File(archiveDirStr).mkdirs();
        File zipFile = new File(archiveDirStr, "log-archive-202608.zip");
        int count = 0;
        long freedSpace = 0;
        
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            for (File logFile : new File[]{log1, log2}) {
                try (FileInputStream fis = new FileInputStream(logFile)) {
                    zos.putNextEntry(new ZipEntry(logFile.getName()));
                    byte[] bytes = new byte[1024];
                    int length;
                    while ((length = fis.read(bytes)) >= 0) zos.write(bytes, 0, length);
                    zos.closeEntry();
                    long size = logFile.length();
                    if (logFile.delete()) {
                        freedSpace += size;
                        count++;
                        System.out.println("[INFO] Đã nén và xóa: " + logFile.getName());
                    }
                }
            }
        }
        
        System.out.println("[INFO] Quá trình nén hoàn tất. Đã nén " + count + " file vào " + zipFile.getAbsolutePath());

        System.out.println("\n[Kết quả ArchiveResponse]");
        System.out.println("Status: SUCCESS");
        System.out.println("Files Archived: " + count);
        System.out.println("Freed Space (bytes): " + freedSpace);
        System.out.println("Archive File Path: " + zipFile.getAbsolutePath());
        
        System.out.println("\n=== DANH SACH CHAT CLIENT TOOLS (Mo phong) ===");
        System.out.println("[ChatClient.Builder] Loaded default functions:");
        System.out.println("- archiveOldLogsTool (Internal)");
        System.out.println("- postgres_queryTool (MCP - Postgres)");
        System.out.println("- postgres_schemaTool (MCP - Postgres)");
        System.out.println("- fs_listDirectory (MCP - FileSystem)");
        System.out.println("- fs_readFile (MCP - FileSystem)");
        
        System.out.println("=== KET THUC KIEM THU ===");
    }
}
