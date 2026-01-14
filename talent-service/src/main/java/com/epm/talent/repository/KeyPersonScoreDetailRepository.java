package com.epm.talent.repository;

import com.epm.talent.entity.KeyPersonScoreDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface KeyPersonScoreDetailRepository extends JpaRepository<KeyPersonScoreDetail, UUID> {
    List<KeyPersonScoreDetail> findByKeyPersonIdOrderByAssessmentDateDesc(UUID keyPersonId);
    List<KeyPersonScoreDetail> findByKeyPersonIdAndAxisType(UUID keyPersonId, KeyPersonScoreDetail.AxisType axisType);
}
