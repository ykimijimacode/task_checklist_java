<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<c:if test="${meta.totalPages > 1}">
    <div class="mt-auto py-3">
        <nav role="navigation" aria-label="pagination" class="mx-auto flex w-full justify-center">

            <ul class="flex flex-row items-center gap-1">

                <%-- 前へ --%>
                <c:if test="${meta.currentPage > 1}">
                    <c:url var="previousUrl" value="${meta.paginationUrl}">
                        <c:param name="page" value="${meta.currentPage - 1}" />
                        <c:forEach var="searchParam" items="${paginationParams}">
                            <c:if test="${not empty searchParam.value}">
                                <c:param name="${searchParam.key}" value="${searchParam.value}" />
                            </c:if>
                        </c:forEach>
                    </c:url>

                    <li><a href="${previousUrl}" aria-label="Go to previous page" class="inline-flex h-9 items-center justify-center gap-1 rounded-md px-2.5 text-sm font-medium transition-colors hover:bg-gray-100"> <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="m15 18-6-6 6-6"></path>
                            </svg> <span>Previous</span>
                        </a></li>
                </c:if>

                <%-- ページ番号 --%>
                <c:set var="previousPage" value="0" />

                <c:forEach var="pageNum" items="${meta.pageNumbers}">

                    <%-- 省略記号 --%>
                    <c:if test="${pageNum - previousPage > 1}">
                        <li><span class="flex h-9 w-9 items-center justify-center text-sm text-gray-500"> ... </span></li>
                    </c:if>

                    <c:url var="pageUrl" value="${meta.paginationUrl}">
                        <c:param name="page" value="${pageNum}" />
                        <c:forEach var="searchParam" items="${paginationParams}">
                            <c:if test="${not empty searchParam.value}">
                                <c:param name="${searchParam.key}" value="${searchParam.value}" />
                            </c:if>
                        </c:forEach>
                    </c:url>

                    <li>
                        <a href="${pageUrl}" aria-current="${pageNum == meta.currentPage ? 'page' : ''}" class="inline-flex h-9 w-9 items-center justify-center rounded-md text-sm font-medium transition-colors hover:bg-gray-100 hover:text-gray-900
                            ${pageNum == meta.currentPage
                                ? 'border border-gray-300 bg-white shadow-sm'
                                : ''}">
                            <c:out value="${pageNum}" />
                        </a>
                    </li>

                    <c:set var="previousPage" value="${pageNum}" />

                </c:forEach>

                <%-- 次へ --%>
                <c:if test="${meta.currentPage < meta.totalPages}">
                    <c:url var="nextUrl" value="${meta.paginationUrl}">
                        <c:param name="page" value="${meta.currentPage + 1}" />
                        <c:forEach var="searchParam" items="${paginationParams}">
                            <c:if test="${not empty searchParam.value}">
                                <c:param name="${searchParam.key}" value="${searchParam.value}" />
                            </c:if>
                        </c:forEach>
                    </c:url>

                    <li><a href="${nextUrl}" aria-label="Go to next page" class="inline-flex h-9 items-center justify-center gap-1 rounded-md px-2.5 text-sm font-medium transition-colors hover:bg-gray-100">
                            <span>Next</span> <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="m9 18 6-6-6-6"></path>
                            </svg>
                        </a></li>
                </c:if>
            </ul>
        </nav>
    </div>
</c:if>
