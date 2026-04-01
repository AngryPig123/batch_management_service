package com.batch.schedule;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchScheduleRepository extends JpaRepository<BatchSchedule, Long> {

    Optional<BatchSchedule> findFirstByJobNameAndActiveTrueOrderByUpdatedAtDesc(String jobName);

    List<BatchSchedule> findAllByJobNameOrderByCreatedAtDesc(String jobName);
}
