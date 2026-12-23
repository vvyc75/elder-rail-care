package com.railcare;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railcare.entity.StaffUser;
import com.railcare.mapper.StaffUserMapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@MapperScan("com.railcare.mapper")
public class RailcareApplication {

    public static void main(String[] args) {
        SpringApplication.run(RailcareApplication.class, args);
    }

    /** 首次启动自动创建工作人员账号 admin / 123456 */
    @Bean
    public CommandLineRunner seedAdmin(StaffUserMapper mapper) {
        return args -> {
            Long count = mapper.selectCount(
                    new LambdaQueryWrapper<StaffUser>().eq(StaffUser::getUsername, "admin"));
            if (count == null || count == 0) {
                StaffUser u = new StaffUser();
                u.setUsername("admin");
                u.setPassword(new BCryptPasswordEncoder().encode("123456"));
                u.setRealName("系统管理员");
                u.setStation("广州南站");
                u.setRole("ADMIN");
                mapper.insert(u);
            }
        };
    }
}
