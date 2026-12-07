<%@ attribute name="header" fragment="true" required="true" %>
<%@ attribute name="rows" fragment="true" required="true" %>

<div class="relative flex flex-col w-full overflow-auto bg-white shadow-md rounded-lg">
    <table class="w-full text-left table-auto min-w-max">
        <thead>
            <tr>
                <jsp:invoke fragment="header" />
            </tr>
        </thead>
        <tbody>
            <jsp:invoke fragment="rows" />
        </tbody>
    </table>
</div>