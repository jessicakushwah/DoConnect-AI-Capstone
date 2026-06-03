package com.doconnect.repository;


import com.doconnect.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByNameIgnoreCase(String name);
    List<Tag> findTop12ByOrderByUsageCountDesc();
}

