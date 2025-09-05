package com.expensetracker.repository;

import com.expensetracker.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    List<Category> findByUser_IdOrderByNameAsc(UUID userId);
    
    List<Category> findByUserIsNullOrderByNameAsc();
    
    @Query("SELECT COUNT(c) FROM Category c WHERE c.user.id = :userId")
    int countByUser(@Param("userId") UUID userId);
}
