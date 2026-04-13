package org.example.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
public class configVariable {

    @Value("${id.service}")
    private String applicationName;

    @Value("${build.version}")
    private String buildVersion;

    @Value("${build.date}")
    private String buildDate;

    @Value("${env}")
    private String env;

    @Value("${service.webclient.timeout}")
    private String timeout;

}
