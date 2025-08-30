package config;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import space.tild.config.ThymeleafConfiguration;
import space.tild.storage.FileStorage;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {"space.tild"})
public class WebConfiguration {
}
