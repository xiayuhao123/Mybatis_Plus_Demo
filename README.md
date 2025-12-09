# MyBatis-Plus Demo

This small Spring Boot project demonstrates how MyBatis-Plus simplifies CRUD operations and lets you still drop down into XML when needed.

## Key pieces

- **Entity**: `User` maps to the `users` table with `@TableName` + `@TableId`.
- **Mapper**: `UserMapper` extends `BaseMapper` for built-in CRUD plus an XML-based `selectActiveUsers`.
- **Service**: `UserService`/`UserServiceImpl` wrap the mapper through `IService`.
- **CommandLineRunner**: Creates the table, seeds data, updates a user, then prints results for both built-in and XML queries.
- **XML Mapper**: `src/main/resources/mapper/UserMapper.xml` shows a custom `select` with a `resultMap`.
- **LambdaQueryWrapper**: `MybatisPlusDemoApplication` demonstrates a lambda query that filters users whose name starts with `C`, showing how to compose conditions safely in Java code.
- **分页查询**: The same runner also calls `userService.page(...)` with `Page` to print the first page of users so you can observe MyBatis-Plus pagination helpers.
- **联合查询**: `UserMapper.xml` includes `selectUsersWithProfile` to join the `users` table with a simple `user_profiles` table and return DTOs via `UserWithProfile`.

## Run it

1. Build and start with `mvn clean spring-boot:run`.
2. The console logs show the list of all users (via MyBatis-Plus base methods) and only active users (via the XML query).

You can experiment by changing the seeded data in `MybatisPlusDemoApplication` or adding more XML queries to illustrate how MyBatis-Plus blends annotations and XML definitions.
