package com.example.task_checklist.attach;

import org.springframework.core.io.Resource;

public record AttachDownload(Attach attach, Resource resource) {
}