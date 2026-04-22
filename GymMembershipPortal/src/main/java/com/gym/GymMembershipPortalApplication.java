package com.gym;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GymMembershipPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(GymMembershipPortalApplication.class, args);
        System.out.println("✅ Gym Membership Portal is running at http://localhost:8080");
    }
}
