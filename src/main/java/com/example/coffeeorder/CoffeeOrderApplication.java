package com.example.coffeeorder;

import com.example.coffeeorder.entity.Menu;
import com.example.coffeeorder.repository.MenuRepository;
import java.time.Clock;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class CoffeeOrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoffeeOrderApplication.class, args);
    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    CommandLineRunner seedMenus(MenuRepository menuRepository) {
        return args -> {
            if (menuRepository.count() == 0) {
                menuRepository.save(new Menu("Americano", 4_000));
                menuRepository.save(new Menu("Cafe Latte", 4_500));
                menuRepository.save(new Menu("Vanilla Latte", 5_000));
                menuRepository.save(new Menu("Cold Brew", 5_000));
            }
        };
    }
}
