package com.adwiiseagent.service.storage;

import java.util.Locale;
import java.util.Set;
import org.springframework.web.multipart.MultipartFile;

/**
 * Canonical product upload limits, shared by every upload endpoint and the direct-upload presign API.
 *
 * <p>Keep in sync with the admin app's {@code src/lib/media/uploadLimits.ts}. Files above 4 MB are
 * staged browser -> S3 first ({@code __staged__.<field>}, see {@link StagedUploadMultipartResolver}),
 * so these limits are enforced here and not by servlet multipart caps. Videos must always be staged.
 */
public final class MediaUploadLimits {

    private static final long MB = 1024L * 1024L;

    /** Max size of a still image (8K PNG/JPG/WEBP/GIF...). */
    public static final long IMAGE_MAX_BYTES = 240L * MB;

    /** Max size of a video. 2.5 GB, well under S3's 5 GB single PUT / CopyObject limit. */
    public static final long VIDEO_MAX_BYTES = 2560L * MB;

    /** Max size of any other file (documents etc.) through the direct-upload flow. */
    public static final long OTHER_MAX_BYTES = IMAGE_MAX_BYTES;

    private static final Set<String> IMAGE_EXTENSIONS = Set.of(
        ".png",
        ".jpg",
        ".jpeg",
        ".gif",
        ".webp",
        ".bmp",
        ".tif",
        ".tiff",
        ".avif",
        ".heic",
        ".heif",
        ".svg"
    );

    private MediaUploadLimits() {}

    public static boolean isVideoType(String contentType) {
        return contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("video/");
    }

    /** Limit for the given declared content type: video -> 2.5 GB, everything else -> 240 MB. */
    public static long maxBytesFor(String contentType) {
        return isVideoType(contentType) ? VIDEO_MAX_BYTES : OTHER_MAX_BYTES;
    }

    /** Human label such as "240MB" or "2.5GB". */
    public static String label(long bytes) {
        if (bytes >= 1024L * MB) {
            double gb = bytes / (double) (1024L * MB);
            String text = (gb == Math.rint(gb)) ? String.valueOf((long) gb) : String.valueOf(Math.round(gb * 10) / 10.0);
            return text + "GB";
        }
        return (bytes / MB) + "MB";
    }

    public static boolean hasImageExtension(String filename) {
        if (filename == null) {
            return false;
        }
        String lower = filename.toLowerCase(Locale.ROOT);
        int dot = lower.lastIndexOf('.');
        return dot >= 0 && IMAGE_EXTENSIONS.contains(lower.substring(dot));
    }

    private static boolean isGenericType(String contentType) {
        return (
            contentType == null ||
            contentType.isBlank() ||
            contentType.equalsIgnoreCase("application/octet-stream") ||
            contentType.equalsIgnoreCase("binary/octet-stream")
        );
    }

    /**
     * True when the file is an image: an {@code image/*} content type, or a generic binary type
     * (common for S3-staged uploads) with an image file extension.
     */
    public static boolean isImage(MultipartFile file) {
        if (file == null) {
            return false;
        }
        String contentType = file.getContentType();
        if (contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            return true;
        }
        return isGenericType(contentType) && hasImageExtension(file.getOriginalFilename());
    }

    /** Throws {@link IllegalArgumentException} with a readable message when an image is over 240 MB. */
    public static void validateImageSize(MultipartFile file) {
        if (file != null && file.getSize() > IMAGE_MAX_BYTES) {
            throw new IllegalArgumentException("File size must be less than " + label(IMAGE_MAX_BYTES));
        }
    }

    /** Throws {@link IllegalArgumentException} when the file is over the limit for its content type. */
    public static void validateSize(MultipartFile file) {
        if (file == null) {
            return;
        }
        long max = maxBytesFor(file.getContentType());
        if (file.getSize() > max) {
            throw new IllegalArgumentException(
                (file.getOriginalFilename() != null ? file.getOriginalFilename() : "File") + " is larger than the " + label(max) + " limit"
            );
        }
    }
}
