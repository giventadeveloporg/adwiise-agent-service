package com.adwiiseagent.service.dto;

import java.io.Serializable;

/** Request for a presigned S3 PUT URL so the browser can upload a large media file directly. */
public class DirectUploadPresignRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    private Long eventId;
    private String fileName;
    private String contentType;
    private Long fileSize;

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
}
