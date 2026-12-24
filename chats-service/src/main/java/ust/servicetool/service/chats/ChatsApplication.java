package ust.servicetool.service.chats;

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
public class ChatsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatsApplication.class, args);
    }
}
