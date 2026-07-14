package com.example.coffeeorder.repository;

import com.example.coffeeorder.entity.PointAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PointAccountRepository extends JpaRepository<PointAccount, String> {

    @Modifying
    @Query(value = "insert into point_accounts(user_id, balance) values (:userId, 0) on conflict do nothing",
        nativeQuery = true)
    int insertIfAbsent(@Param("userId") String userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update PointAccount p set p.balance = p.balance + :amount where p.userId = :userId")
    int addBalance(@Param("userId") String userId, @Param("amount") long amount);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update PointAccount p
           set p.balance = p.balance - :amount
         where p.userId = :userId
           and p.balance >= :amount
        """)
    int deductIfSufficient(@Param("userId") String userId, @Param("amount") long amount);
}
