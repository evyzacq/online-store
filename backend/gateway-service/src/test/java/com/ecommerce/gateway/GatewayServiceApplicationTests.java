package com.ecommerce.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        classes = GatewayServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
            "spring.main.web-application-type=reactive",
            "spring.cloud.nacos.discovery.enabled=false"
        })
class GatewayServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
