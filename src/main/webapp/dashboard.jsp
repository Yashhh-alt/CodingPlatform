<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.ArrayList" %>
<%@ page import="com.codingplatform.Problem" %>
<%@ page import="com.codingplatform.ProblemRepository" %>
<%
    String username = (String) session.getAttribute("username");
    if (username == null) {
        response.sendRedirect("login.jsp?error=Please+login+first");
        return;
    }
    ProblemRepository repo = new ProblemRepository();
    ArrayList<Problem> problems = repo.getProblems();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CodingPlatform - Problem Dashboard</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif; }
        body { background: #f8fafc; color: #0f172a; min-height: 100vh; }
        
        /* Navbar */
        .navbar {
            background: #ffffff;
            border-bottom: 1px solid #e2e8f0;
            padding: 14px 32px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05);
        }
        .navbar-brand { font-size: 1.35rem; font-weight: 700; color: #2563eb; text-decoration: none; }
        .user-nav { display: flex; align-items: center; gap: 16px; font-size: 0.95rem; }
        .user-badge { color: #64748b; }
        .user-name { color: #0f172a; font-weight: 600; }
        .btn-logout {
            background: #f1f5f9;
            color: #334155;
            border: 1px solid #cbd5e1;
            padding: 7px 14px;
            border-radius: 6px;
            text-decoration: none;
            font-size: 0.85rem;
            font-weight: 600;
            transition: all 0.2s;
        }
        .btn-logout:hover { background: #e2e8f0; color: #0f172a; }

        /* Container */
        .container { max-width: 1100px; margin: 36px auto; padding: 0 20px; }
        .header-section { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
        .header-section h1 { font-size: 1.75rem; font-weight: 700; color: #0f172a; }
        
        /* Search */
        .search-input {
            padding: 10px 16px;
            background: #ffffff;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            color: #0f172a;
            font-size: 0.95rem;
            width: 280px;
            outline: none;
            transition: all 0.2s;
        }
        .search-input:focus {
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
        }

        /* Table */
        .table-card {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 12px;
            overflow: hidden;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 2px 4px -2px rgba(0, 0, 0, 0.05);
        }
        table { width: 100%; border-collapse: collapse; text-align: left; }
        th {
            background: #f8fafc;
            color: #475569;
            font-size: 0.8rem;
            text-transform: uppercase;
            letter-spacing: 0.05em;
            padding: 14px 20px;
            border-bottom: 1px solid #e2e8f0;
        }
        td { padding: 14px 20px; border-bottom: 1px solid #f1f5f9; font-size: 0.95rem; }
        tr:hover td { background: #f8fafc; }
        .problem-title { color: #0f172a; font-weight: 600; text-decoration: none; }
        .problem-title:hover { color: #2563eb; }

        /* Badges */
        .badge {
            display: inline-block;
            padding: 4px 10px;
            border-radius: 9999px;
            font-size: 0.75rem;
            font-weight: 600;
        }
        .badge-easy { background: #ecfdf5; color: #059669; border: 1px solid #a7f3d0; }
        .badge-medium { background: #fefce8; color: #ca8a04; border: 1px solid #fef08a; }
        .badge-hard { background: #fef2f2; color: #dc2626; border: 1px solid #fecaca; }
        .badge-topic { background: #f1f5f9; color: #475569; border: 1px solid #e2e8f0; }
        .badge-source { color: #64748b; font-size: 0.85rem; font-weight: 500; }
    </style>
</head>
<body>
    <div class="navbar">
        <a href="dashboard.jsp" class="navbar-brand">&lt;CodingPlatform /&gt;</a>
        <div class="user-nav">
            <span class="user-badge">Signed in as <span class="user-name"><%= username %></span></span>
            <a href="logout.jsp" class="btn-logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="header-section">
            <h1>Problem Set</h1>
            <input type="text" id="searchInput" class="search-input" placeholder="Search problems, topics..." onkeyup="filterProblems()">
        </div>

        <div class="table-card">
            <table id="problemsTable">
                <thead>
                    <tr>
                        <th style="width: 80px;">#</th>
                        <th>Title</th>
                        <th>Platform</th>
                        <th>Difficulty</th>
                        <th>Topic</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Problem p : problems) { %>
                    <tr>
                        <td style="color: #94a3b8;"><%= p.getId() %></td>
                        <td>
                            <a href="#" class="problem-title"><%= p.getTitle() %></a>
                        </td>
                        <td><span class="badge-source"><%= p.getSource() %></span></td>
                        <td>
                            <% 
                                String diffClass = "badge-easy";
                                if ("Medium".equalsIgnoreCase(p.getDifficulty())) diffClass = "badge-medium";
                                else if ("Hard".equalsIgnoreCase(p.getDifficulty())) diffClass = "badge-hard";
                            %>
                            <span class="badge <%= diffClass %>"><%= p.getDifficulty() %></span>
                        </td>
                        <td><span class="badge badge-topic"><%= p.getTopic() %></span></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>

    <script>
        function filterProblems() {
            const input = document.getElementById('searchInput').value.toLowerCase();
            const rows = document.querySelectorAll('#problemsTable tbody tr');
            rows.forEach(row => {
                const text = row.innerText.toLowerCase();
                row.style.display = text.includes(input) ? '' : 'none';
            });
        }
    </script>
</body>
</html>
