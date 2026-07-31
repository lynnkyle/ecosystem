package io.github.linzy.base.scheduler;

import io.github.linzy.base.lifecycle.ExpirationPolicy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.CollectionUtils;

import java.util.List;

public class ExpirationScheduler {
    private List<ExpirationPolicy> expirationList;

    public ExpirationScheduler(List<ExpirationPolicy> expirationList) {
        this.expirationList = expirationList;
    }

    @Scheduled(cron = "* */5 * * * ?")
    public void verifyExpired() {
        if (CollectionUtils.isEmpty(expirationList)) {
            return;
        }
        expirationList.forEach(ExpirationPolicy::verifyExpired);
    }
}
