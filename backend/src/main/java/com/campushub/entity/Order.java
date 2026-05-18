package com.campushub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "`order`")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "requirement_id", nullable = false)
    private Long requirementId;

    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    @Column(name = "taker_id")
    private Long takerId;

    @Column(nullable = false, length = 20)
    private String status = "accepted";

    @Column(name = "publisher_confirmed")
    private Boolean publisherConfirmed = false;

    @Column(name = "taker_confirmed")
    private Boolean takerConfirmed = false;

    @Column(name = "publisher_rating")
    private Integer publisherRating;

    @Column(name = "taker_rating")
    private Integer takerRating;

    @Column(name = "publisher_comment", length = 255)
    private String publisherComment;

    @Column(name = "taker_comment", length = 255)
    private String takerComment;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRequirementId() { return requirementId; }
    public void setRequirementId(Long requirementId) { this.requirementId = requirementId; }
    public Long getPublisherId() { return publisherId; }
    public void setPublisherId(Long publisherId) { this.publisherId = publisherId; }
    public Long getTakerId() { return takerId; }
    public void setTakerId(Long takerId) { this.takerId = takerId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getPublisherConfirmed() { return publisherConfirmed; }
    public void setPublisherConfirmed(Boolean publisherConfirmed) { this.publisherConfirmed = publisherConfirmed; }
    public Boolean getTakerConfirmed() { return takerConfirmed; }
    public void setTakerConfirmed(Boolean takerConfirmed) { this.takerConfirmed = takerConfirmed; }
    public Integer getPublisherRating() { return publisherRating; }
    public void setPublisherRating(Integer publisherRating) { this.publisherRating = publisherRating; }
    public Integer getTakerRating() { return takerRating; }
    public void setTakerRating(Integer takerRating) { this.takerRating = takerRating; }
    public String getPublisherComment() { return publisherComment; }
    public void setPublisherComment(String publisherComment) { this.publisherComment = publisherComment; }
    public String getTakerComment() { return takerComment; }
    public void setTakerComment(String takerComment) { this.takerComment = takerComment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}