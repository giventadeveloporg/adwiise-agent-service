package com.adwiiseagent.service.dto;

import java.io.Serializable;
import java.util.List;

/**
 * Finalizes media files the browser already uploaded to S3 staging keys. Mirrors the form
 * fields of POST /api/event-medias/upload-multiple, with staged files instead of multipart parts.
 */
public class DirectUploadCompleteRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static class StagedFile implements Serializable {

        private static final long serialVersionUID = 1L;

        private String stagingKey;
        private String fileName;
        private String contentType;
        private String title;
        private String description;

        public String getStagingKey() {
            return stagingKey;
        }

        public void setStagingKey(String stagingKey) {
            this.stagingKey = stagingKey;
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

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    private List<StagedFile> files;
    private String tenantId;
    private Long eventId;
    private Long upLoadedById;
    private Long executiveTeamMemberID;
    private Boolean isPublic;
    private Boolean eventFlyer;
    private Boolean isEventManagementOfficialDocument;
    private Boolean isHeroImage;
    private Boolean isActiveHeroImage;
    private Boolean isTeamMemberProfileImage;
    private Boolean isHomePageHeroImage;
    private Boolean isFeaturedEventImage;
    private Boolean isLiveEventImage;
    private String startDisplayingFromDate;
    private Boolean isAgendaFlyer;

    public List<StagedFile> getFiles() {
        return files;
    }

    public void setFiles(List<StagedFile> files) {
        this.files = files;
    }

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

    public Long getUpLoadedById() {
        return upLoadedById;
    }

    public void setUpLoadedById(Long upLoadedById) {
        this.upLoadedById = upLoadedById;
    }

    public Long getExecutiveTeamMemberID() {
        return executiveTeamMemberID;
    }

    public void setExecutiveTeamMemberID(Long executiveTeamMemberID) {
        this.executiveTeamMemberID = executiveTeamMemberID;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Boolean getEventFlyer() {
        return eventFlyer;
    }

    public void setEventFlyer(Boolean eventFlyer) {
        this.eventFlyer = eventFlyer;
    }

    public Boolean getIsEventManagementOfficialDocument() {
        return isEventManagementOfficialDocument;
    }

    public void setIsEventManagementOfficialDocument(Boolean isEventManagementOfficialDocument) {
        this.isEventManagementOfficialDocument = isEventManagementOfficialDocument;
    }

    public Boolean getIsHeroImage() {
        return isHeroImage;
    }

    public void setIsHeroImage(Boolean isHeroImage) {
        this.isHeroImage = isHeroImage;
    }

    public Boolean getIsActiveHeroImage() {
        return isActiveHeroImage;
    }

    public void setIsActiveHeroImage(Boolean isActiveHeroImage) {
        this.isActiveHeroImage = isActiveHeroImage;
    }

    public Boolean getIsTeamMemberProfileImage() {
        return isTeamMemberProfileImage;
    }

    public void setIsTeamMemberProfileImage(Boolean isTeamMemberProfileImage) {
        this.isTeamMemberProfileImage = isTeamMemberProfileImage;
    }

    public Boolean getIsHomePageHeroImage() {
        return isHomePageHeroImage;
    }

    public void setIsHomePageHeroImage(Boolean isHomePageHeroImage) {
        this.isHomePageHeroImage = isHomePageHeroImage;
    }

    public Boolean getIsFeaturedEventImage() {
        return isFeaturedEventImage;
    }

    public void setIsFeaturedEventImage(Boolean isFeaturedEventImage) {
        this.isFeaturedEventImage = isFeaturedEventImage;
    }

    public Boolean getIsLiveEventImage() {
        return isLiveEventImage;
    }

    public void setIsLiveEventImage(Boolean isLiveEventImage) {
        this.isLiveEventImage = isLiveEventImage;
    }

    public String getStartDisplayingFromDate() {
        return startDisplayingFromDate;
    }

    public void setStartDisplayingFromDate(String startDisplayingFromDate) {
        this.startDisplayingFromDate = startDisplayingFromDate;
    }

    public Boolean getIsAgendaFlyer() {
        return isAgendaFlyer;
    }

    public void setIsAgendaFlyer(Boolean isAgendaFlyer) {
        this.isAgendaFlyer = isAgendaFlyer;
    }
}
