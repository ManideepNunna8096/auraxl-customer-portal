package com.auraxl.portal.attachment;

import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class FileTypes {

    private record Rule(String contentType, byte[] signature) {
    }

    private static final byte[] ZIP = {'P', 'K', 3, 4};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

    private static final Map<String, Rule> RULES = Map.of(
            "pdf", new Rule("application/pdf", new byte[]{'%', 'P', 'D', 'F'}),
            "png", new Rule("image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G'}),
            "jpg", new Rule("image/jpeg", JPEG),
            "jpeg", new Rule("image/jpeg", JPEG),
            "docx", new Rule("application/vnd.openxmlformats-officedocument.wordprocessingml.document", ZIP),
            "xlsx", new Rule("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", ZIP),
            "csv", new Rule("text/csv", null),
            "txt", new Rule("text/plain", null));

    private FileTypes() {
    }

    /** Returns the server-decided content type, or throws if the file is not acceptable. */
    static String detect(String fileName, byte[] header) {
        int dot = fileName.lastIndexOf('.');
        String extension = dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        Rule rule = RULES.get(extension);
        if (rule == null) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "File type not allowed. Allowed: " + String.join(", ", new TreeSet<>(RULES.keySet())));
        }
        if (rule.signature() != null && !startsWith(header, rule.signature())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The file content does not match its extension");
        }
        return rule.contentType();
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }
}