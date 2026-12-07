package com.example.task_checklist.memo;

import java.util.List;

import com.example.task_checklist.memo.dto.Memo;

public record MemoBulkRequest(List<Memo> memos) {
}