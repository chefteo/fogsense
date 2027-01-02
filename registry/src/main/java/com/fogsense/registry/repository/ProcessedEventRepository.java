package com.fogsense.registry.repository;

import com.fogsense.registry.entity.ProcessedEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEvent, String> {

    @Modifying
    @Query( //we perform a single atomic database operation , so that two consumers cannot successfully insert the same primary key.
        
        value = """
            INSERT INTO processed_events
                (event_key, processed_at)
            VALUES
                (:eventKey, CURRENT_TIMESTAMP)
            ON CONFLICT (event_key) DO NOTHING
            """,
        nativeQuery = true
    )
    int insertIfAbsent(
        @Param("eventKey") String eventKey
    );
}

