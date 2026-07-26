package com.mgt.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity(name = "notification")
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "detail_text", columnDefinition = "TEXT")
    private String detail;

    @Column(length = 50)
    private String type;

    @Column(length = 20)
    private String level = "info";

    @Column(length = 255)
    private String route;

    @Column(name = "audience_role", length = 30)
    private String audienceRole;

    @Column(name = "recipient_user_id")
    private Long recipientUserId;

    @Column(name = "recipient_seller_id")
    private Long recipientSellerId;

    @Column(name = "recipient_email", length = 150)
    private String recipientEmail;

    @Column(name = "reference_type", length = 50)
    private String referenceType;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "read_status")
    private Boolean read = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public String getAudienceRole() { return audienceRole; }
    public void setAudienceRole(String audienceRole) { this.audienceRole = audienceRole; }

    public Long getRecipientUserId() { return recipientUserId; }
    public void setRecipientUserId(Long recipientUserId) { this.recipientUserId = recipientUserId; }

    public Long getRecipientSellerId() { return recipientSellerId; }
    public void setRecipientSellerId(Long recipientSellerId) { this.recipientSellerId = recipientSellerId; }

    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }

    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }

    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }

    public Boolean getRead() { return read; }
    public void setRead(Boolean read) { this.read = read; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getReadAt() { return readAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
}
