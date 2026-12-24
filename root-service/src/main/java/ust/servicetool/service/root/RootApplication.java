package ust.servicetool.service.root;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "ust.servicetool")
@EntityScan(basePackages = "ust.servicetool")
@EnableJpaRepositories(basePackages = "ust.servicetool")
@EnableFeignClients
@ConfigurationPropertiesScan("ust.servicetool")
public class RootApplication {

    public static void main(String[] args) {
        SpringApplication.run(RootApplication.class, args);
    }
}
