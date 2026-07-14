package com.example.coffeeorder.service;

import com.example.coffeeorder.dto.menu.MenuResponse;
import com.example.coffeeorder.repository.MenuRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MenuService {

    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuResponse> getMenus() {
        return menuRepository.findAllByActiveTrueOrderByIdAsc().stream()
            .map(menu -> new MenuResponse(menu.getId(), menu.getName(), menu.getPrice()))
            .toList();
    }
}
