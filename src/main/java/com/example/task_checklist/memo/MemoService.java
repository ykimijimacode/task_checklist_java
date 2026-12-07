package com.example.task_checklist.memo;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.task_checklist.memo.dto.Memo;
import com.example.task_checklist.task.TaskRepository;

@Service
public class MemoService {

    private static final int MAX_MEMOS = 4;

    private final MemoRepository memoRepository;
    private final TaskRepository taskRepository;

    public MemoService(MemoRepository memoRepository, TaskRepository taskRepository) {
        this.memoRepository = memoRepository;
        this.taskRepository = taskRepository;
    }

    /**
     * タスクに紐づくメモを取得する
     */
    @Transactional(readOnly = true)
    public List<Memo> findByTaskId(Long taskId, Long userId) {

        taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "タスクが見つかりません。"));
        List<Memo> memos = memoRepository.findByTaskIdAndUserId(taskId, userId);

        if (memos.isEmpty()) {
            return List.of(Memo.builder().taskId(taskId).position(1).body("").build());
        }

        return memos;
    }

    /**
     * メモを一括保存する
     */
    @Transactional
    public List<Memo> saveAll(Long taskId, Long userId, List<Memo> memos) {

        taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (memos == null) {
            throw new IllegalArgumentException("メモが指定されていません。");
        }

        if (memos.size() > MAX_MEMOS) {
            throw new IllegalArgumentException("メモは最大4件まで登録できます。");
        }

        // positionの重複や範囲外をチェック
        boolean[] positions = new boolean[MAX_MEMOS + 1];

        for (Memo memo : memos) {
            if (memo == null) {
                throw new IllegalArgumentException("メモの内容が不正です。");
            }

            if (memo.getPosition() == null || memo.getPosition() < 1 || memo.getPosition() > MAX_MEMOS) {
                throw new IllegalArgumentException("メモの位置が不正です。");
            }

            if (positions[memo.getPosition()]) {
                throw new IllegalArgumentException("メモの位置が重複しています。");
            }

            positions[memo.getPosition()] = true;
        }

        // 既存メモを削除
        memoRepository.deleteAllByTaskIdAndUserId(taskId, userId);

        // 受け取ったメモを登録
        for (Memo memo : memos) {

            Memo newMemo = Memo.builder().taskId(taskId).body(memo.getBody()).position(memo.getPosition()).build();

            memoRepository.save(newMemo, userId);
        }

        // 登録後の一覧を返す
        return memoRepository.findByTaskIdAndUserId(taskId, userId);
    }
}