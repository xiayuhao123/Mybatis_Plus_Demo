package com.example.demo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

@SpringBootApplication
public class MybatisPlusDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MybatisPlusDemoApplication.class, args);
    }

    @Bean
    CommandLineRunner runDemo(JdbcTemplate jdbcTemplate, UserService userService, UserMapper userMapper) {
        return args -> {
            jdbcTemplate.execute(
                    """
                    CREATE TABLE IF NOT EXISTS users (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      name VARCHAR(50) NOT NULL,
                      email VARCHAR(100),
                      status INT
                    )
                    """
            );
            jdbcTemplate.execute(
                    """
                    CREATE TABLE IF NOT EXISTS user_profiles (
                      user_id BIGINT PRIMARY KEY,
                      bio VARCHAR(255),
                      location VARCHAR(120)
                    )
                    """
            );
            jdbcTemplate.execute("DELETE FROM user_profiles");
            jdbcTemplate.execute("DELETE FROM users");

            List<User> seedUsers = List.of(
                    new User("Alice", "alice@example.com", 1),
                    new User("Bob", "bob@example.com", 0),
                    new User("Carol", "carol@example.com", 1)
            );
            userService.saveBatch(seedUsers);

            List<User> allUsers = userService.list();
            allUsers.stream()
                    .filter(user -> "Alice".equals(user.getName()))
                    .findFirst()
                    .ifPresent(alice -> {
                        alice.setEmail("alice.changed@example.com");
                        userService.updateById(alice);
                    });

            List<User> refreshedUsers = userService.list();
            refreshedUsers.stream()
                    .filter(user -> "Alice".equals(user.getName()))
                    .findFirst()
                    .ifPresent(alice -> jdbcTemplate.update(
                            "INSERT INTO user_profiles(user_id, bio, location) VALUES (?, ?, ?)",
                            alice.getId(), "核心业务数据负责人", "上海"
                    ));
            refreshedUsers.stream()
                    .filter(user -> "Carol".equals(user.getName()))
                    .findFirst()
                    .ifPresent(carol -> jdbcTemplate.update(
                            "INSERT INTO user_profiles(user_id, bio, location) VALUES (?, ?, ?)",
                            carol.getId(), "负责开发者生态", "广州"
                    ));

            System.out.println("All users (MyBatis-Plus base methods):");
            userService.list().forEach(System.out::println);

            System.out.println("Active users (XML custom query):");
            userMapper.selectActiveUsers().forEach(System.out::println);

            LambdaQueryWrapper<User> lambdaQuery = new LambdaQueryWrapper<>();
            lambdaQuery.ge(User::getStatus, 0)
                    .likeRight(User::getName, "C")
                    .orderByAsc(User::getName);
            System.out.println("LambdaQueryWrapper 示例（名字以 C 开头）：");
            userService.list(lambdaQuery).forEach(System.out::println);

            Page<User> pageRequest = new Page<>(1, 2);
            Page<User> pagedUsers = userService.page(pageRequest, new LambdaQueryWrapper<>());
            System.out.println("分页查询（第一页，每页 2 条）：");
            pagedUsers.getRecords().forEach(System.out::println);

            System.out.println("联合查询：用户 + 资料（XML）：");
            userMapper.selectUsersWithProfile().forEach(System.out::println);
        };
    }
}
