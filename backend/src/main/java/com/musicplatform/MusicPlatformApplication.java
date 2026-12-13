package com.musicplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point. [SHARED] — do not add beans here; put configuration in common/config
 * or in your own module.
 */
@SpringBootApplication
@EnableScheduling // needed by chart.scheduler (daily 00:00 rebuild, Rule 21)
public class MusicPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(MusicPlatformApplication.class, args);
    }
}
