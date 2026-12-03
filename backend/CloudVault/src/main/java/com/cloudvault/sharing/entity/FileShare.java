package com.cloudvault.sharing.entity;

import com.cloudvault.file.entity.File;
import com.cloudvault.sharing.enums.SharePermission;
import com.cloudvault.sharing.enums.ShareType;
import com.cloudvault.user.entity.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "file_shares",
    uniqueConstraints =
        @UniqueConstraint(name = "uk_file_shares_token_hash", columnNames = "token_hash"),
    indexes = {
      @Index(name = "idx_shares_file", columnList = "file_id"),
      @Index(name = "idx_shares_creator", columnList = "created_by_user_id"),
      @Index(name = "idx_shares_recipient", columnList = "recipient_user_id")
    })
@Getter
@Setter
@NoArgsConstructor
public class FileShare {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "file_id", nullable = false)
  private File file;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "created_by_user_id", nullable = false)
  private User createdBy;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "recipient_user_id")
  private User recipient;

  @Enumerated(EnumType.STRING)
  @Column(name = "share_type", nullable = false, length = 20)
  private ShareType shareType;

  @Column(name = "recipient_email", length = 255)
  private String recipientEmail;

  @Column(name = "token_hash", unique = true, length = 64)
  private String tokenHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private SharePermission permission;

  @Column(name = "expires_at")
  private Instant expiresAt;

  @Column(name = "revoked_at")
  private Instant revokedAt;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @PrePersist
  protected void onCreate() {
    createdAt = Instant.now();
  }
}
