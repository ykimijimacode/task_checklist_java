package com.example.task_checklist.meta;

import java.util.ArrayList;
import java.util.List;

public record Meta(int currentPage, int totalPages, int totalCount, List<Integer> pageNumbers, String paginationUrl) {

    public record Builder(int currentPage, int totalPages, int totalCount, int offset) {

        public Meta build(String paginationUrl) {

            // ページ番号
            List<Integer> pageNumbers = new ArrayList<>();

            for (int i = 1; i <= totalPages; i++) {
                if (i == 1 || i == totalPages || (i >= currentPage - 2 && i <= currentPage + 2)) {
                    pageNumbers.add(i);
                }
            }

            return new Meta(currentPage, totalPages, totalCount, pageNumbers, paginationUrl);
        }
    }

    public static Builder builder(int page, int totalCount, int perPage) {

        // ページ番号が1未満にならないようにする
        page = Math.max(page, 1);

        // 総ページ数
        int totalPages = Math.max(1, (totalCount + perPage - 1) / perPage);

        // 存在しないページが指定された場合は最終ページに補正
        page = Math.min(page, totalPages);

        int offset = (page - 1) * perPage;

        return new Builder(page, totalPages, totalCount, offset);
    }

}