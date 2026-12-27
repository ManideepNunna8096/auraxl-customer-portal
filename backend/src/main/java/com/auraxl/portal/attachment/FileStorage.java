package com.auraxl.portal.attachment;

import org.springframework.core.io.Resource;

import java.io.InputStream;

public interface FileStorage {

    StoredFile save(Long requestId, InputStream content);

    Resource load(String storageKey);
}