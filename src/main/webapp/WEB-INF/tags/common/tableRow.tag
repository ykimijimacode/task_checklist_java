<%@ tag body-content="scriptless" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%@ attribute name="href" required="false" %>
<%@ attribute name="func" required="false" %>
<%@ attribute name="className" required="false" %>
<%@ attribute name="extraAttributes" required="false" %>

<tr
    class="hover:bg-slate-50 border-b border-slate-200 ${not empty href or not empty func ? 'cursor-pointer' : ''} ${className}"
    <c:if test="${not empty href}">
        onclick="location.href='${href}'"
    </c:if>
    <c:if test="${not empty func}">
        onclick="${func}"
    </c:if>
    <c:if test="${not empty extraAttributes}">
        ${extraAttributes}
    </c:if>
>
    <jsp:doBody />
</tr>