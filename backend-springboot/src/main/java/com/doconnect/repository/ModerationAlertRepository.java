package com.doconnect.repository;


import com.doconnect.entity.ModerationAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ModerationAlertRepository extends JpaRepository<ModerationAlert, Long> {

    List<ModerationAlert> findAllByOrderByCreatedAtDesc();
}

