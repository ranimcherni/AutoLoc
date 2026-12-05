package esprit.tn.ranimcherni4cce2.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VehiculeService {

    @Scheduled(cron = "* * * * * *")
    public void alert() {
        log.info("alert");
    }
}
