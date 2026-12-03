package com.cloudvault.file.entity;

import com.cloudvault.folder.entity.Folder;
import com.cloudvault.user.entity.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "files",
    uniqueConstraints = {
      @UniqueConstraint(name = "uk_files_storage_key", columnNames = "storage_key")
    },
    indexes = {
      @Index(name = "idx_files_owner", columnList = "owner_id"),
      @Index(name = "idx_files_folder", columnList = "folder_id")
    })
@Getter
@Setter
@NoArgsConstructor
public class File {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, length = 255)
  private String name;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "owner_id", nullable = false)
  private User owner;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "folder_id")
  private Folder folder;

  @Column(name = "storage_key", nullable = false, unique = true)
  private String storageKey;

  @Column(name = "mime_type", length = 150)
  private String mimeType;

  @Column(name = "size_bytes", nullable = false)
  private Long sizeBytes;

  @Column(length = 64)
  private String checksum;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @PrePersist
  protected void onCreate() {
    Instant now = Instant.now();
    this.createdAt = now;
    this.updatedAt = now;
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = Instant.now();
  }
}
