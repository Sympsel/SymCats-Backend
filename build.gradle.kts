plugins {
    kotlin("jvm") version "2.4.0"
    kotlin("plugin.spring") version "2.4.0" // Spring兼容插件
    kotlin("plugin.noarg") version "2.4.0" // 为 MyBatis 实体生成无参构造函数
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.sympsel"
version = "0.0.1-SNAPSHOT"
description = "symcats"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("com.baomidou:mybatis-plus-spring-boot4-starter:3.5.19")
    implementation("com.baomidou:mybatis-plus-jsqlparser:3.5.19")
    implementation("org.springframework.security:spring-security-crypto")
    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-gson:0.12.6")
    runtimeOnly("com.mysql:mysql-connector-j")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("com.h2database:h2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

noArg {
    annotation("com.baomidou.mybatisplus.annotation.TableName")
}

springBoot {
    mainClass.set("com.sympsel.symcats.SymcatsApplicationKt")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.register<JavaExec>("generateUserSql") {
    group = "application"
    description = "Generate a BCrypt password hash and INSERT SQL for sys_user."
    mainClass.set("com.sympsel.symcats.tool.PasswordInsertToolKt")
    classpath = sourceSets["main"].runtimeClasspath
}
