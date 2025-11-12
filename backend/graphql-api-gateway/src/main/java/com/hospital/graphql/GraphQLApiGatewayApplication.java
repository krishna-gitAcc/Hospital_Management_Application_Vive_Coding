package com.hospital.graphql;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

@SpringBootApplication
@EnableEurekaClient
public class GraphQLApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GraphQLApiGatewayApplication.class, args);
    }
}

