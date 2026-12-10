package com.rodrigo.tennisapi;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Needs a running PostgreSQL and the DB_PASSWORD/JWT_SECRET variables; see README")
class TennisApiApplicationTests {

    @Test
    void contextLoads() {
    }

}
