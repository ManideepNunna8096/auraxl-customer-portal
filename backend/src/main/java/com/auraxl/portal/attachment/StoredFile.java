package com.auraxl.portal.attachment;

public record StoredFile(String key, long size, String sha256) {
}