package esprit.tn.ranimcherni4cce2.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VehiculeService {

    @Scheduled(cron = "0 0 8 2 * MON")
    public void alert() {
        log.info("alert");
    }
}
