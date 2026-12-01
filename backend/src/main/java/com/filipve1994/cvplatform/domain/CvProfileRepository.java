package com.filipve1994.cvplatform.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CvProfileRepository extends JpaRepository<CvProfile, Long> {
  List<CvProfile> findByOwnerSubjectOrderByUpdatedAtDesc(String ownerSubject);
  List<CvProfile> findByNameContainingIgnoreCaseOrderByUpdatedAtDesc(String name);
  Optional<CvProfile> findBySlug(String slug);
  Optional<CvProfile> findBySlugAndPublishedTrue(String slug);
}
