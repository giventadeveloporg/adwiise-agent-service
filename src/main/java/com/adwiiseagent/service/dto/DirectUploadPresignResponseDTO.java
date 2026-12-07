package com.adwiiseagent.service.dto;

import java.io.Serializable;

/** Presigned S3 PUT target for a direct browser upload. */
public class DirectUploadPresignResponseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** URL the browser PUTs the file to (send the same Content-Type header). */
    private String uploadUrl;
    /** Staging key to pass back to /direct-upload/complete. */
    private String stagingKey;
    private String contentType;
    private long maxBytes;
    private long expiresAtEpochMillis;

    public DirectUploadPresignResponseDTO() {}

    public DirectUploadPresignResponseDTO(
        String uploadUrl,
        String stagingKey,
        String contentType,
        long maxBytes,
        long expiresAtEpochMillis
    ) {
        this.uploadUrl = uploadUrl;
        this.stagingKey = stagingKey;
        this.contentType = contentType;
        this.maxBytes = maxBytes;
        this.expiresAtEpochMillis = expiresAtEpochMillis;
    }

    public String getUploadUrl() {
        return uploadUrl;
    }

    public void setUploadUrl(String uploadUrl) {
        this.uploadUrl = uploadUrl;
    }

    public String getStagingKey() {
        return stagingKey;
    }

    public void setStagingKey(String stagingKey) {
        this.stagingKey = stagingKey;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getMaxBytes() {
        return maxBytes;
    }

    public void setMaxBytes(long maxBytes) {
        this.maxBytes = maxBytes;
    }

    public long getExpiresAtEpochMillis() {
        return expiresAtEpochMillis;
    }

    public void setExpiresAtEpochMillis(long expiresAtEpochMillis) {
        this.expiresAtEpochMillis = expiresAtEpochMillis;
    }
}
