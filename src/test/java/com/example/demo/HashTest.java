package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class HashTest {

    @Test
    void generateHash() {
        String hash = new BCryptPasswordEncoder().encode("test1234");
        System.out.println("HASH=" + hash);
    }
}