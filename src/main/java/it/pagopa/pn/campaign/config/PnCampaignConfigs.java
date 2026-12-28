package it.pagopa.pn.campaign.config;

import it.pagopa.pn.commons.conf.SharedAutoConfiguration;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ConfigurationProperties(prefix = "pn.campaign")
@Data
@Import({SharedAutoConfiguration.class})
@Slf4j
public class PnCampaignConfigs {

    private Dao campaignDAO;

    @Data
    public static class Dao {
        private String campaignsTableName;
        private String campaignWorkflowTemplatesTableName;
    }

    @PostConstruct
    public void init() {
        log.info("PnCampaignConfigs={}", this);
    }
}
