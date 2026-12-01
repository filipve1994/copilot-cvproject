package com.filipve1994.cvplatform.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.time.Instant;

@Entity
@Table(name = "cv_profiles", uniqueConstraints = @UniqueConstraint(name = "uk_cv_slug", columnNames = "slug"))
public class CvProfile {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Version private long version;
  @Column(nullable = false, length = 100) private String slug;
  @Column(nullable = false, length = 200) private String name;
  @Column(nullable = false, length = 200) private String ownerSubject;
  @Column(nullable = false) private boolean published;
  @Column(nullable = false, length = 80) private String layoutId;
  @Lob @Column(nullable = false) private String dataJson;
  @Column(nullable = false, updatable = false) private Instant createdAt;
  @Column(nullable = false) private Instant updatedAt;

  protected CvProfile() {}
  public CvProfile(String slug, String name, String ownerSubject, boolean published, String layoutId, String dataJson) {
    this.slug = slug; this.name = name; this.ownerSubject = ownerSubject; this.published = published; this.layoutId = layoutId; this.dataJson = dataJson;
    this.createdAt = Instant.now(); this.updatedAt = this.createdAt;
  }
  public void update(String slug, String name, boolean published, String layoutId, String dataJson) {
    this.slug = slug; this.name = name; this.published = published; this.layoutId = layoutId; this.dataJson = dataJson; this.updatedAt = Instant.now();
  }
  public Long getId() { return id; } public long getVersion() { return version; }
  public String getSlug() { return slug; } public String getName() { return name; }
  public String getOwnerSubject() { return ownerSubject; } public boolean isPublished() { return published; }
  public String getLayoutId() { return layoutId; } public String getDataJson() { return dataJson; }
  public Instant getCreatedAt() { return createdAt; } public Instant getUpdatedAt() { return updatedAt; }
}
