package com.example.coffeeorder.repository;

import com.example.coffeeorder.entity.Menu;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuRepository extends JpaRepository<Menu, Long> {
    List<Menu> findAllByActiveTrueOrderByIdAsc();
}
