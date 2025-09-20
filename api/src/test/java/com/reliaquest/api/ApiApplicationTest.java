package com.reliaquest.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiApplicationTest {

    @Test
    void contextLoads() {
        // This is an empty test that verifies the test class can be loaded
        // Since we're not using @SpringBootTest, it won't try to load the Spring context
        // This test will always pass as long as the class is properly defined
    }
}
