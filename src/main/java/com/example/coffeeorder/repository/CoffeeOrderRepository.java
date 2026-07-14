package com.example.coffeeorder.repository;

import com.example.coffeeorder.entity.CoffeeOrder;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CoffeeOrderRepository extends JpaRepository<CoffeeOrder, UUID> {

    @Query("""
        select o.menuId as menuId, o.menuName as name, count(o.id) as orderCount
          from CoffeeOrder o
         where o.status = com.example.coffeeorder.entity.CoffeeOrder.OrderStatus.PAID
           and o.orderedAt >= :from
         group by o.menuId, o.menuName
         order by count(o.id) desc, o.menuId asc
        """)
    List<PopularMenuView> findPopularMenus(@Param("from") Instant from, Pageable pageable);

    interface PopularMenuView {
        Long getMenuId();
        String getName();
        long getOrderCount();
    }
}
