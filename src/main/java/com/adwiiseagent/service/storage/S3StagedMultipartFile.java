package com.adwiiseagent.service.storage;

import com.amazonaws.services.s3.AmazonS3;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import org.springframework.web.multipart.MultipartFile;

/**
 * A {@link MultipartFile} whose bytes already sit in S3 (uploaded by the browser with a
 * presigned PUT URL). Lets the existing upload code paths run unchanged: when
 * {@code S3ServiceImpl} stores one of these it does a server-side S3 copy instead of
 * streaming the bytes through this service.
 */
public class S3StagedMultipartFile implements MultipartFile {

    private final AmazonS3 amazonS3;
    private final String bucketName;
    private final String key;
    private final String originalFilename;
    private final String contentType;
    private final long size;

    public S3StagedMultipartFile(AmazonS3 amazonS3, String bucketName, String key, String originalFilename, String contentType, long size) {
        this.amazonS3 = amazonS3;
        this.bucketName = bucketName;
        this.key = key;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.size = size;
    }

    public String getBucketName() {
        return bucketName;
    }

    public String getKey() {
        return key;
    }

    @Override
    public String getName() {
        return "files";
    }

    @Override
    public String getOriginalFilename() {
        return originalFilename;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public boolean isEmpty() {
        return size <= 0;
    }

    @Override
    public long getSize() {
        return size;
    }

    @Override
    public byte[] getBytes() throws IOException {
        try (InputStream in = getInputStream()) {
            return in.readAllBytes();
        }
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return amazonS3.getObject(bucketName, key).getObjectContent();
    }

    @Override
    public void transferTo(File dest) throws IOException, IllegalStateException {
        try (InputStream in = getInputStream()) {
            Files.copy(in, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public void transferTo(OutputStream out) throws IOException {
        try (InputStream in = getInputStream()) {
            in.transferTo(out);
        }
    }
}
