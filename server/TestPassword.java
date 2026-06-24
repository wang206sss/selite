import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestPassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 测试密码 "123456"
        String password = "123456";
        String encoded = encoder.encode(password);
        System.out.println("Encoded password: " + encoded);
        
        // 验证data.sql中的哈希值
        String dataSqlHash = "$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.";
        boolean matches = encoder.matches(password, dataSqlHash);
        System.out.println("Password matches data.sql hash: " + matches);
        
        // 生成新的哈希值用于测试
        String newHash = encoder.encode(password);
        System.out.println("New hash: " + newHash);
        System.out.println("New hash matches: " + encoder.matches(password, newHash));
    }
} 