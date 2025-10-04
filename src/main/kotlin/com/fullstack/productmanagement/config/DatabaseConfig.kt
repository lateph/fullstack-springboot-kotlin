package com.fullstack.productmanagement.config

import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.simple.JdbcClient

@Configuration
class DatabaseConfig {

    private val logger = LoggerFactory.getLogger(DatabaseConfig::class.java)

    @Bean
    fun testDatabaseConnection(jdbcClient: JdbcClient) = CommandLineRunner {
        try {
            val version = jdbcClient.sql("SELECT version()")
                .query(String::class.java)
                .single()

            logger.info("✅ Database connection successful!")
            logger.info("PostgreSQL version: $version")
        } catch (e: Exception) {
            logger.error("❌ Database connection failed: ${e.message}")
        }
    }
}
