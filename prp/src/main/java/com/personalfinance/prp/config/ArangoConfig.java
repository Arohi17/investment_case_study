package com.personalfinance.prp.config;

import com.arangodb.ArangoDB;
import com.arangodb.ArangoDatabase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ArangoConfig {

     @Value("${spring.data.arangodb.host:127.0.0.1}")
    private String host;

     @Value("${spring.data.arangodb.port:8529}")
    private int port;

     @Value("${spring.data.arangodb.database:prp_db}")
    private String database;

     @Value("${spring.data.arangodb.username:root}")
    private String username;

     @Value("${spring.data.arangodb.password:}")
    private String password;

    @Bean(destroyMethod = "shutdown")
    public ArangoDB arangoDB() {
        return new ArangoDB.Builder()
                .host(host, port)
                .user(username)
                .password(password)
                .build();
    }

    @Bean
    public ArangoDatabase arangoDatabase(ArangoDB arangoDB) {
        if (!arangoDB.db(database).exists()) {
            arangoDB.createDatabase(database);
        }

        ArangoDatabase db = arangoDB.db(database);


        if (!db.collection("holdings").exists()) {
            db.createCollection("holdings");
        }

        return db;
    }
}