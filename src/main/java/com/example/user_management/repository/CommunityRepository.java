package com.example.user_management.repository;

import com.example.user_management.entities.Community;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommunityRepository
        extends JpaRepository<Community, Long> {

    @Query(
            value = """
        SELECT c.*
        FROM communities c
        JOIN membership m
            ON m.community_id = c.id
        WHERE m.user_id = :userId
        """,
            nativeQuery = true
    )
    List<Community> findCommunitiesByUserId(@Param("userId") Long userId);

}