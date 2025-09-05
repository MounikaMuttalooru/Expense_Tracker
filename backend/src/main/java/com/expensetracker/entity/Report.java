package com.expensetracker.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reports")
@EntityListeners(AuditingEntityListener.class)
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @NotBlank(message = "Report type is required")
    @Size(max = 50, message = "Report type must not exceed 50 characters")
    @Column(name = "report_type", nullable = false)
    private String reportType;

    @NotBlank(message = "Report name is required")
    @Size(max = 200, message = "Report name must not exceed 200 characters")
    @Column(name = "report_name", nullable = false)
    private String reportName;

    @NotNull(message = "Report data is required")
    @Column(name = "report_data", columnDefinition = "TEXT", nullable = false)
    private String reportData;

    @CreatedDate
    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    @Size(max = 500, message = "File path must not exceed 500 characters")
    @Column(name = "file_path")
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Size(max = 20, message = "Status must not exceed 20 characters")
    @Column(length = 20)
    private String status = "completed";

    // Constructors
    public Report() {}

    public Report(String reportType, String reportName, String reportData, User user) {
        this.reportType = reportType;
        this.reportName = reportName;
        this.reportData = reportData;
        this.user = user;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public String getReportData() {
        return reportData;
    }

    public void setReportData(String reportData) {
        this.reportData = reportData;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Helper methods
    public UUID getUserId() {
        return user != null ? user.getId() : null;
    }

    public boolean isCompleted() {
        return "completed".equals(status);
    }

    public boolean isPending() {
        return "pending".equals(status);
    }

    public boolean isFailed() {
        return "failed".equals(status);
    }

    @Override
    public String toString() {
        return "Report{" +
                "id=" + id +
                ", reportType='" + reportType + '\'' +
                ", reportName='" + reportName + '\'' +
                ", reportData='" + reportData + '\'' +
                ", generatedAt=" + generatedAt +
                ", filePath='" + filePath + '\'' +
                ", fileSize=" + fileSize +
                ", status='" + status + '\'' +
                ", user=" + (user != null ? user.getId() : "null") +
                '}';
    }
}
