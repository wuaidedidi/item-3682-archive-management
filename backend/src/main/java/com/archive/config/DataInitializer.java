package com.archive.config;

import com.archive.entity.User;
import com.archive.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        int maxRetries = 10;
        for (int i = 1; i <= maxRetries; i++) {
            try {
                initPasswords();
                return;
            } catch (Exception e) {
                logger.warn("数据初始化第 {} 次尝试失败: {}", i, e.getMessage());
                if (i == maxRetries) {
                    logger.error("数据初始化失败，已达最大重试次数");
                    return;
                }
                try { Thread.sleep(3000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
    }

    private void initPasswords() {
        String[] usernames = {"admin", "user", "zhangsan", "lisi"};
        for (String username : usernames) {
            fixPassword(username);
        }
        logger.info("数据初始化检查完成");
    }

    private void fixPassword(String username) {
        User user = userMapper.findByUsername(username);
        if (user != null && !passwordEncoder.matches("123456", user.getPassword())) {
            user.setPassword(passwordEncoder.encode("123456"));
            userMapper.updateById(user);
            logger.info("{} 账户密码已重新初始化", username);
        }
    }
}
