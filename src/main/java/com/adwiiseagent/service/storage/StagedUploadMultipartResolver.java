package com.adwiiseagent.service.storage;

import com.adwiiseagent.service.S3Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.support.StandardMultipartHttpServletRequest;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;

/**
 * Multipart resolver that lets any upload endpoint receive files the browser already put in S3.
 *
 * <p>The hub web app (AWS Amplify) rejects request bodies above about 6 MB, so the admin client
 * uploads large files with a presigned URL (POST /api/event-medias/direct-upload/presign) and
 * sends a small form field instead of the file part:
 *
 * <pre>__staged__.&lt;partName&gt; = {"key":"...","fileName":"...","contentType":"..."}</pre>
 *
 * This resolver turns each such field into an {@link S3StagedMultipartFile} under
 * {@code partName}, so {@code @RequestParam("file") MultipartFile} parameters work unchanged.
 * Storing a staged file is a server-side S3 copy (see S3ServiceImpl). Staging objects are deleted
 * when the request finishes.
 */
public class StagedUploadMultipartResolver extends StandardServletMultipartResolver {

    public static final String STAGED_FIELD_PREFIX = "__staged__.";
    private static final String STAGED_KEYS_ATTRIBUTE = StagedUploadMultipartResolver.class.getName() + ".keys";

    private final Logger log = LoggerFactory.getLogger(StagedUploadMultipartResolver.class);
    private final S3Service s3Service;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public StagedUploadMultipartResolver(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    @Override
    public MultipartHttpServletRequest resolveMultipart(HttpServletRequest request) throws MultipartException {
        return new StagedMultipartRequest(request);
    }

    @Override
    public void cleanupMultipart(MultipartHttpServletRequest request) {
        try {
            super.cleanupMultipart(request);
        } finally {
            Object keys = request.getAttribute(STAGED_KEYS_ATTRIBUTE);
            if (keys instanceof List<?> list) {
                for (Object key : list) {
                    s3Service.deleteObjectKeyQuietly(String.valueOf(key));
                }
            }
        }
    }

    private class StagedMultipartRequest extends StandardMultipartHttpServletRequest {

        StagedMultipartRequest(HttpServletRequest request) throws MultipartException {
            super(request, false);
            attachStagedFiles();
        }

        private void attachStagedFiles() {
            Map<String, String[]> params = getParameterMap();
            List<String> stagedKeys = new ArrayList<>();
            MultiValueMap<String, MultipartFile> files = null;
            for (Map.Entry<String, String[]> entry : params.entrySet()) {
                if (!entry.getKey().startsWith(STAGED_FIELD_PREFIX)) {
                    continue;
                }
                String partName = entry.getKey().substring(STAGED_FIELD_PREFIX.length());
                if (partName.isEmpty()) {
                    continue;
                }
                for (String value : entry.getValue()) {
                    S3StagedMultipartFile file = openStaged(partName, value);
                    if (files == null) {
                        files = new LinkedMultiValueMap<>(getMultipartFiles());
                    }
                    files.add(partName, file);
                    stagedKeys.add(file.getKey());
                }
            }
            if (files != null) {
                setMultipartFiles(files);
                setAttribute(STAGED_KEYS_ATTRIBUTE, stagedKeys);
            }
        }

        private S3StagedMultipartFile openStaged(String partName, String json) {
            try {
                JsonNode node = objectMapper.readTree(json);
                String key = node.path("key").asText("");
                String fileName = node.path("fileName").asText("upload");
                String contentType = node.path("contentType").asText("application/octet-stream");
                // Staging keys are random UUIDs under {profile}/direct-upload-staging/...; refuse anything else.
                if (!key.matches("^(dev|prod)/direct-upload-staging/tenantId/[A-Za-z0-9_\\-]+/[0-9a-f\\-]{36}(\\.[a-z0-9]{1,10})?$")) {
                    throw new MultipartException("Invalid staged upload reference for " + partName);
                }
                S3StagedMultipartFile file = s3Service.openStagedUpload(key, fileName, contentType);
                if (file == null || file.isEmpty()) {
                    throw new MultipartException("Staged upload for " + partName + " was not found. Please upload again.");
                }
                log.debug("Using staged S3 upload {} ({} bytes) for part {}", key, file.getSize(), partName);
                return file;
            } catch (MultipartException e) {
                throw e;
            } catch (Exception e) {
                throw new MultipartException("Could not read staged upload for " + partName, e);
            }
        }
    }
}
