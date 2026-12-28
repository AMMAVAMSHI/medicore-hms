package com.medicore.hms.config;

import com.medicore.hms.service.LeavePolicy;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    /** All "today" and "now" checks use the hospital's time zone, not the server's. */
    @Bean
    Clock clock(@Value("${app.timezone}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    @Bean
    LeavePolicy leavePolicy(@Value("${app.leave.annual-allowance}") int annual,
                            @Value("${app.leave.max-consecutive-days}") int consecutive,
                            @Value("${app.leave.max-doctors-away-per-department}") int away) {
        return new LeavePolicy(annual, consecutive, away);
    }
}
