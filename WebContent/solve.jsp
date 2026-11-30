<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.List" %>
<%@ page import="com.codingplatform.DBConnection" %>
<%@ page import="com.codingplatform.Problem" %>
<%@ page import="com.codingplatform.TestCase" %>
<%@ page import="com.codingplatform.CodeExecutionEngine" %>
<%
    String username = (String) session.getAttribute("username");
    if (username == null) {
        response.sendRedirect("login.jsp?error=Please+login+first");
        return;
    }

    String problemIdStr = request.getParameter("id");
    int problemId = 1;
    if (problemIdStr != null && !problemIdStr.isEmpty()) {
        try {
            problemId = Integer.parseInt(problemIdStr);
        } catch (NumberFormatException ignored) {}
    }

    Problem problem = null;
    List<TestCase> testCases = new ArrayList<>();

    try (Connection conn = DBConnection.getConnection()) {
        // Fetch problem
        try (PreparedStatement stmt = conn.prepareStatement("SELECT * FROM problems WHERE id = ?")) {
            stmt.setInt(1, problemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    problem = new Problem(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("source"),
                        rs.getString("difficulty"),
                        rs.getString("topic"),
                        rs.getString("description")
                    );
                }
            }
        }

        // Fetch test cases
        try (PreparedStatement stmt = conn.prepareStatement("SELECT * FROM test_cases WHERE problem_id = ? ORDER BY test_number ASC")) {
            stmt.setInt(1, problemId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    testCases.add(new TestCase(
                        rs.getInt("id"),
                        rs.getInt("problem_id"),
                        rs.getInt("test_number"),
                        rs.getString("input_data"),
                        rs.getString("expected_output")
                    ));
                }
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }

    if (problem == null) {
        response.sendRedirect("dashboard.jsp?error=Problem+not+found");
        return;
    }

    // Default starter template based on problem
    String defaultStarter = "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if (!sc.hasNext()) return;\n        \n        // Write your solution here\n    }\n}";
    if (problemId == 1) { // Two Sum
        defaultStarter = "import java.util.*;\n\npublic class Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] nums = new int[n];\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\n        int target = sc.nextInt();\n\n        Map<Integer, Integer> map = new HashMap<>();\n        for (int i = 0; i < n; i++) {\n            int diff = target - nums[i];\n            if (map.containsKey(diff)) {\n                System.out.println(map.get(diff) + \" \" + i);\n                return;\n            }\n            map.put(nums[i], i);\n        }\n    }\n}";
    }

    String userCode = request.getParameter("code");
    if (userCode == null || userCode.trim().isEmpty()) {
        userCode = defaultStarter;
    }

    String action = request.getParameter("action");
    CodeExecutionEngine.ExecutionSummary execSummary = null;

    if ("run_tests".equals(action)) {
        execSummary = CodeExecutionEngine.runTestCases(userCode, testCases);
        if (execSummary != null && execSummary.allPassed) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO submissions (username, problem_id, status) VALUES (?, ?, 'Accepted')")) {
                stmt.setString(1, username);
                stmt.setInt(2, problemId);
                stmt.executeUpdate();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    } else if ("run_custom".equals(action)) {
        String customInput = request.getParameter("customInput");
        execSummary = CodeExecutionEngine.runSingleInput(userCode, customInput);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= problem.getTitle() %> - CodingPlatform</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500;600&display=swap" rel="stylesheet">
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body { font-family: 'Inter', sans-serif; background: #0f172a; color: #e2e8f0; height: 100vh; display: flex; flex-direction: column; overflow: hidden; }

        /* Top Header */
        .header {
            background: #1e293b;
            border-bottom: 1px solid #334155;
            padding: 10px 24px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            height: 54px;
        }
        .header-left { display: flex; align-items: center; gap: 14px; }
        .back-link {
            display: flex;
            align-items: center;
            gap: 6px;
            color: #94a3b8;
            text-decoration: none;
            font-size: 0.9rem;
            font-weight: 500;
            padding: 6px 12px;
            border-radius: 6px;
            background: #0f172a;
            border: 1px solid #334155;
            transition: all 0.2s;
        }
        .back-link:hover { color: #f8fafc; border-color: #64748b; }
        .problem-title-top { font-size: 1.05rem; font-weight: 600; color: #f8fafc; }

        .btn-run {
            background: #10b981;
            color: #ffffff;
            border: none;
            padding: 8px 18px;
            font-size: 0.85rem;
            font-weight: 600;
            border-radius: 6px;
            cursor: pointer;
            display: flex;
            align-items: center;
            gap: 6px;
            transition: background 0.2s;
        }
        .btn-run:hover { background: #059669; }

        /* Workspace Grid */
        .workspace {
            display: grid;
            grid-template-columns: 45% 55%;
            flex: 1;
            height: calc(100vh - 54px);
            overflow: hidden;
        }

        /* Left Pane: Problem Description */
        .left-pane {
            background: #1e293b;
            border-right: 1px solid #334155;
            display: flex;
            flex-direction: column;
            overflow-y: auto;
            padding: 24px 28px;
        }
        .meta-badges { display: flex; gap: 10px; margin-bottom: 16px; align-items: center; }
        .badge {
            font-size: 0.75rem;
            padding: 3px 10px;
            border-radius: 9999px;
            font-weight: 600;
            text-transform: uppercase;
            letter-spacing: 0.05em;
        }
        .badge-easy { background: rgba(16, 185, 129, 0.2); color: #34d399; border: 1px solid rgba(16, 185, 129, 0.3); }
        .badge-medium { background: rgba(245, 158, 11, 0.2); color: #fbbf24; border: 1px solid rgba(245, 158, 11, 0.3); }
        .badge-hard { background: rgba(239, 68, 68, 0.2); color: #f87171; border: 1px solid rgba(239, 68, 68, 0.3); }
        .badge-topic { background: #334155; color: #94a3b8; }
        .badge-source { background: #3b82f6; color: #ffffff; }

        .desc-content h3 { font-size: 1.1rem; color: #f8fafc; margin: 20px 0 10px 0; border-bottom: 1px solid #334155; padding-bottom: 6px; }
        .desc-content p { font-size: 0.95rem; line-height: 1.65; color: #cbd5e1; margin-bottom: 12px; }
        .desc-content code { background: #0f172a; padding: 2px 6px; border-radius: 4px; font-family: 'JetBrains Mono', monospace; font-size: 0.85rem; color: #38bdf8; }
        .desc-content .example-box {
            background: #0f172a;
            border: 1px solid #334155;
            border-radius: 8px;
            padding: 14px 18px;
            margin: 12px 0 16px 0;
        }
        .desc-content .example-box pre {
            font-family: 'JetBrains Mono', monospace;
            font-size: 0.85rem;
            color: #e2e8f0;
            line-height: 1.5;
            white-space: pre-wrap;
        }
        .desc-content ul { margin-left: 20px; color: #cbd5e1; font-size: 0.9rem; line-height: 1.6; }

        /* Right Pane: Editor & Test Cases */
        .right-pane {
            display: flex;
            flex-direction: column;
            background: #0f172a;
            overflow: hidden;
        }
        .editor-header {
            background: #1e293b;
            border-bottom: 1px solid #334155;
            padding: 8px 18px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 0.85rem;
            color: #94a3b8;
            font-weight: 500;
        }
        .editor-container {
            flex: 6;
            min-height: 320px;
            position: relative;
        }
        .code-textarea {
            width: 100%;
            height: 100%;
            background: #0f172a;
            color: #f8fafc;
            font-family: 'JetBrains Mono', monospace;
            font-size: 0.95rem;
            line-height: 1.5;
            padding: 16px 20px;
            border: none;
            outline: none;
            resize: none;
            tab-size: 4;
        }

        /* Bottom Results / Testcases Panel */
        .bottom-panel {
            flex: 5;
            border-top: 1px solid #334155;
            background: #1e293b;
            display: flex;
            flex-direction: column;
            overflow: hidden;
        }
        .panel-nav {
            display: flex;
            background: #0f172a;
            border-bottom: 1px solid #334155;
            padding: 0 12px;
        }
        .tab-btn {
            background: none;
            border: none;
            color: #94a3b8;
            padding: 10px 16px;
            font-size: 0.85rem;
            font-weight: 600;
            cursor: pointer;
            border-bottom: 2px solid transparent;
            transition: all 0.2s;
        }
        .tab-btn.active { color: #38bdf8; border-bottom: 2px solid #38bdf8; }
        .panel-body {
            flex: 1;
            padding: 16px 20px;
            overflow-y: auto;
        }

        /* Test Result Cards */
        .test-card {
            background: #0f172a;
            border: 1px solid #334155;
            border-radius: 8px;
            padding: 14px;
            margin-bottom: 12px;
        }
        .test-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;
        }
        .status-badge-pass { color: #10b981; font-weight: 700; font-size: 0.85rem; display: flex; align-items: center; gap: 4px; }
        .status-badge-fail { color: #ef4444; font-weight: 700; font-size: 0.85rem; display: flex; align-items: center; gap: 4px; }
        .io-label { font-size: 0.75rem; font-weight: 700; color: #64748b; text-transform: uppercase; margin-bottom: 4px; }
        .io-box {
            background: #1e293b;
            padding: 8px 12px;
            border-radius: 6px;
            font-family: 'JetBrains Mono', monospace;
            font-size: 0.85rem;
            color: #e2e8f0;
            margin-bottom: 10px;
            white-space: pre-wrap;
        }
        .io-box.actual-fail { border-left: 3px solid #ef4444; color: #fca5a5; }
        .io-box.actual-pass { border-left: 3px solid #10b981; color: #6ee7b7; }

        /* Modal Congratulation Popup */
        .celebrate-overlay {
            position: fixed;
            top: 0;
            left: 0;
            width: 100vw;
            height: 100vh;
            background: rgba(15, 23, 42, 0.75);
            backdrop-filter: blur(8px);
            display: flex;
            justify-content: center;
            align-items: center;
            z-index: 9999;
            opacity: 0;
            pointer-events: none;
            transition: opacity 0.3s ease;
        }
        .celebrate-overlay.active {
            opacity: 1;
            pointer-events: auto;
        }
        .celebrate-modal {
            background: #1e293b;
            border: 2px solid #10b981;
            border-radius: 16px;
            padding: 36px 40px;
            text-align: center;
            max-width: 480px;
            box-shadow: 0 25px 50px -12px rgba(16, 185, 129, 0.25);
            transform: scale(0.85);
            transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
        }
        .celebrate-overlay.active .celebrate-modal {
            transform: scale(1);
        }
        .celebrate-icon {
            font-size: 3.5rem;
            margin-bottom: 12px;
            animation: bounce 1.2s infinite;
        }
        @keyframes bounce {
            0%, 100% { transform: translateY(0); }
            50% { transform: translateY(-10px); }
        }
        .celebrate-title {
            font-size: 1.65rem;
            font-weight: 700;
            color: #10b981;
            margin-bottom: 8px;
        }
        .celebrate-msg {
            color: #cbd5e1;
            font-size: 0.95rem;
            line-height: 1.5;
            margin-bottom: 24px;
        }
        .modal-buttons {
            display: flex;
            gap: 12px;
            justify-content: center;
        }
        .btn-modal-close {
            background: #334155;
            color: #f8fafc;
            border: none;
            padding: 10px 20px;
            font-size: 0.9rem;
            font-weight: 600;
            border-radius: 8px;
            cursor: pointer;
            transition: background 0.2s;
        }
        .btn-modal-close:hover { background: #475569; }
        .btn-modal-next {
            background: #10b981;
            color: #ffffff;
            border: none;
            padding: 10px 20px;
            font-size: 0.9rem;
            font-weight: 600;
            border-radius: 8px;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            gap: 6px;
            transition: background 0.2s;
        }
        .btn-modal-next:hover { background: #059669; }
    </style>
    <!-- Canvas Confetti Library -->
    <script src="https://cdn.jsdelivr.net/npm/canvas-confetti@1.6.0/dist/confetti.browser.min.js"></script>
</head>
<body>

    <!-- Celebration Popup -->
    <div id="celebrateOverlay" class="celebrate-overlay">
        <div class="celebrate-modal">
            <div class="celebrate-icon">&#127881;</div>
            <div class="celebrate-title">Congratulations!</div>
            <div class="celebrate-msg">
                Your solution passed <strong>all test cases</strong> with <strong>Accepted</strong> status!
            </div>
            <div class="modal-buttons">
                <button type="button" class="btn-modal-close" onclick="closeCelebration()">Stay Here</button>
                <a href="dashboard.jsp" class="btn-modal-next">Next Problem &rarr;</a>
            </div>
        </div>
    </div>

    <!-- Header -->
    <div class="header">
        <div class="header-left">
            <a href="dashboard.jsp" class="back-link">&larr; Problems</a>
            <span class="problem-title-top"><%= problem.getId() %>. <%= problem.getTitle() %></span>
        </div>
        <div>
            <button type="button" class="btn-run" onclick="submitForm('run_tests')">&#9658; Run Test Cases</button>
        </div>
    </div>

    <!-- Workspace -->
    <div class="workspace">
        
        <!-- Left: Problem Statement & Examples -->
        <div class="left-pane">
            <div class="meta-badges">
                <span class="badge badge-source"><%= problem.getSource() %></span>
                <% 
                    String diffClass = "badge-easy";
                    if ("Medium".equalsIgnoreCase(problem.getDifficulty())) diffClass = "badge-medium";
                    else if ("Hard".equalsIgnoreCase(problem.getDifficulty())) diffClass = "badge-hard";
                %>
                <span class="badge <%= diffClass %>"><%= problem.getDifficulty() %></span>
                <span class="badge badge-topic"><%= problem.getTopic() %></span>
            </div>

            <div class="desc-content">
                <%= problem.getDescription() %>
            </div>
        </div>

        <!-- Right: Code Editor & Test Results -->
        <div class="right-pane">
            <form id="codeForm" method="POST" action="solve.jsp?id=<%= problem.getId() %>" style="display: flex; flex-direction: column; height: 100%;">
                <input type="hidden" name="action" id="formAction" value="run_tests">

                <div class="editor-header">
                    <span>Language: <strong>Java (JDK 21)</strong> &bull; Class: <code>Solution.java</code></span>
                    <span>Standard Input via <code>Scanner(System.in)</code></span>
                </div>

                <div class="editor-container">
                    <textarea name="code" class="code-textarea" spellcheck="false"><%= userCode %></textarea>
                </div>

                <div class="bottom-panel">
                    <div class="panel-nav">
                        <button type="button" class="tab-btn active" id="tabTestCases" onclick="showTab('testcases')">Test Results</button>
                        <button type="button" class="tab-btn" id="tabCustom" onclick="showTab('custom')">Custom Input</button>
                    </div>

                    <div class="panel-body" id="tabContentTestcases">
                        <% if (execSummary == null) { %>
                            <div style="color: #64748b; font-size: 0.9rem; text-align: center; margin-top: 30px;">
                                Click <strong>Run Test Cases</strong> to compile your code and validate against test cases.
                            </div>
                        <% } else if (!execSummary.compilationSuccess) { %>
                            <div style="color: #ef4444; font-weight: 700; font-size: 1rem; margin-bottom: 8px;">Compilation Error:</div>
                            <pre class="io-box actual-fail" style="color: #f87171;"><%= execSummary.compilerOutput %></pre>
                        <% } else { %>
                            <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px;">
                                <div>
                                    <% if (execSummary.allPassed) { %>
                                        <span style="color: #10b981; font-size: 1.15rem; font-weight: 700;">&#10003; Accepted</span>
                                        <span style="color: #94a3b8; font-size: 0.85rem; margin-left: 8px;">All <%= execSummary.results.size() %> test cases passed!</span>
                                    <% } else { %>
                                        <span style="color: #ef4444; font-size: 1.15rem; font-weight: 700;">&#10007; Wrong Answer</span>
                                        <span style="color: #94a3b8; font-size: 0.85rem; margin-left: 8px;">Test case output did not match expected result.</span>
                                    <% } %>
                                </div>
                            </div>

                            <% for (CodeExecutionEngine.TestResult res : execSummary.results) { %>
                                <div class="test-card" style="border-left: 4px solid <%= res.passed ? "#10b981" : "#ef4444" %>;">
                                    <div class="test-header">
                                        <span style="font-weight: 600; font-size: 0.9rem; color: #f8fafc;">Case <%= res.testNumber %></span>
                                        <% if (res.passed) { %>
                                            <span class="status-badge-pass">&#10003; Passed</span>
                                        <% } else { %>
                                            <span class="status-badge-fail">&#10007; Failed</span>
                                        <% } %>
                                    </div>

                                    <div class="io-label">Input</div>
                                    <div class="io-box"><%= res.input %></div>

                                    <div class="io-label">Expected Output</div>
                                    <div class="io-box"><%= res.expectedOutput %></div>

                                    <div class="io-label">Your Output</div>
                                    <div class="io-box <%= res.passed ? "actual-pass" : "actual-fail" %>"><%= res.actualOutput %></div>
                                </div>
                            <% } %>
                        <% } %>
                    </div>

                    <div class="panel-body" id="tabContentCustom" style="display: none;">
                        <div class="io-label">Enter Custom STDIN</div>
                        <textarea name="customInput" style="width: 100%; height: 75px; background: #0f172a; border: 1px solid #334155; border-radius: 6px; padding: 10px; color: #f8fafc; font-family: 'JetBrains Mono', monospace; font-size: 0.85rem; resize: none;"><%= request.getParameter("customInput") != null ? request.getParameter("customInput") : "" %></textarea>
                        
                        <div style="margin-top: 10px; display: flex; gap: 10px;">
                            <button type="button" class="btn-run" style="background: #3b82f6;" onclick="submitForm('run_custom')">&#9658; Run Custom Input</button>
                        </div>

                        <% if (execSummary != null && execSummary.customRunOutput != null) { %>
                            <div style="margin-top: 14px;">
                                <div class="io-label">Custom Run Output</div>
                                <div class="io-box actual-pass"><%= execSummary.customRunOutput %></div>
                            </div>
                        <% } %>
                    </div>
                </div>
            </form>
        </div>
    </div>

    <script>
        function submitForm(actionType) {
            document.getElementById('formAction').value = actionType;
            document.getElementById('codeForm').submit();
        }

        function showTab(tab) {
            if (tab === 'testcases') {
                document.getElementById('tabContentTestcases').style.display = 'block';
                document.getElementById('tabContentCustom').style.display = 'none';
                document.getElementById('tabTestCases').classList.add('active');
                document.getElementById('tabCustom').classList.remove('active');
            } else {
                document.getElementById('tabContentTestcases').style.display = 'none';
                document.getElementById('tabContentCustom').style.display = 'block';
                document.getElementById('tabTestCases').classList.remove('active');
                document.getElementById('tabCustom').classList.add('active');
            }
        }

        function closeCelebration() {
            document.getElementById('celebrateOverlay').classList.remove('active');
        }

        <% if (execSummary != null && execSummary.allPassed) { %>
            window.addEventListener('DOMContentLoaded', function() {
                // Trigger modal
                const overlay = document.getElementById('celebrateOverlay');
                if (overlay) {
                    overlay.classList.add('active');
                }

                // Trigger Confetti fireworks animation
                if (typeof confetti === 'function') {
                    const duration = 3 * 1000;
                    const end = Date.now() + duration;

                    (function frame() {
                        confetti({
                            particleCount: 4,
                            angle: 60,
                            spread: 55,
                            origin: { x: 0 }
                        });
                        confetti({
                            particleCount: 4,
                            angle: 120,
                            spread: 55,
                            origin: { x: 1 }
                        });

                        if (Date.now() < end) {
                            requestAnimationFrame(frame);
                        }
                    }());
                }
            });
        <% } %>

        <% if ("run_custom".equals(action)) { %>
            showTab('custom');
        <% } %>
    </script>
</body>
</html>
