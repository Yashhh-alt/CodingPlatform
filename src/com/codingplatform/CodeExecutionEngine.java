package com.codingplatform;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class CodeExecutionEngine {

    public static class TestResult {
        public int testNumber;
        public String input;
        public String expectedOutput;
        public String actualOutput;
        public boolean passed;
        public String errorMessage;

        public TestResult(int testNumber, String input, String expectedOutput, String actualOutput, boolean passed, String errorMessage) {
            this.testNumber = testNumber;
            this.input = input;
            this.expectedOutput = expectedOutput;
            this.actualOutput = actualOutput;
            this.passed = passed;
            this.errorMessage = errorMessage;
        }
    }

    public static class ExecutionSummary {
        public boolean compilationSuccess;
        public String compilerOutput;
        public List<TestResult> results = new ArrayList<>();
        public boolean allPassed = false;
        public String customRunOutput = null;
    }

    public static ExecutionSummary runSingleInput(String sourceCode, String customInput) {
        ExecutionSummary summary = new ExecutionSummary();
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("user_code_run_");
            Path javaFile = tempDir.resolve("Solution.java");
            Files.writeString(javaFile, sourceCode);

            // Compile
            ProcessBuilder compilePb = new ProcessBuilder("javac", javaFile.toAbsolutePath().toString());
            compilePb.redirectErrorStream(true);
            Process compileProc = compilePb.start();
            String compileOut = readStream(compileProc.getInputStream());
            boolean compiled = compileProc.waitFor(10, TimeUnit.SECONDS);

            if (!compiled || compileProc.exitValue() != 0) {
                summary.compilationSuccess = false;
                summary.compilerOutput = compileOut.isEmpty() ? "Compilation failed or timed out." : compileOut;
                return summary;
            }

            summary.compilationSuccess = true;
            summary.compilerOutput = "Compilation Succeeded.";

            // Run
            ProcessBuilder runPb = new ProcessBuilder("java", "-cp", tempDir.toAbsolutePath().toString(), "Solution");
            runPb.redirectErrorStream(true);
            Process runProc = runPb.start();

            if (customInput != null && !customInput.isEmpty()) {
                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(runProc.getOutputStream()))) {
                    writer.write(customInput);
                    writer.flush();
                }
            }

            boolean finished = runProc.waitFor(5, TimeUnit.SECONDS);
            if (!finished) {
                runProc.destroyForcibly();
                summary.customRunOutput = "Time Limit Exceeded (5 seconds limit).";
            } else {
                summary.customRunOutput = readStream(runProc.getInputStream());
            }
        } catch (Exception e) {
            summary.compilationSuccess = false;
            summary.compilerOutput = "Execution Error: " + e.getMessage();
        } finally {
            cleanupDir(tempDir);
        }
        return summary;
    }

    public static ExecutionSummary runTestCases(String sourceCode, List<TestCase> testCases) {
        ExecutionSummary summary = new ExecutionSummary();
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("user_code_tests_");
            Path javaFile = tempDir.resolve("Solution.java");
            Files.writeString(javaFile, sourceCode);

            // 1. Compile
            ProcessBuilder compilePb = new ProcessBuilder("javac", javaFile.toAbsolutePath().toString());
            compilePb.redirectErrorStream(true);
            Process compileProc = compilePb.start();
            String compileOut = readStream(compileProc.getInputStream());
            boolean compiled = compileProc.waitFor(10, TimeUnit.SECONDS);

            if (!compiled || compileProc.exitValue() != 0) {
                summary.compilationSuccess = false;
                summary.compilerOutput = compileOut.isEmpty() ? "Compilation timed out or failed." : compileOut;
                return summary;
            }

            summary.compilationSuccess = true;
            summary.compilerOutput = "Compilation Succeeded.";

            // 2. Run against each test case
            boolean allPassed = true;
            for (TestCase tc : testCases) {
                ProcessBuilder runPb = new ProcessBuilder("java", "-cp", tempDir.toAbsolutePath().toString(), "Solution");
                runPb.redirectErrorStream(true);
                Process runProc = runPb.start();

                // Feed input data
                if (tc.getInputData() != null) {
                    try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(runProc.getOutputStream()))) {
                        writer.write(tc.getInputData().replace("\\n", "\n"));
                        writer.flush();
                    } catch (Exception ignored) {}
                }

                boolean finished = runProc.waitFor(4, TimeUnit.SECONDS);
                String actualOutput;
                String error = null;

                if (!finished) {
                    runProc.destroyForcibly();
                    actualOutput = "Time Limit Exceeded (TLE)";
                    error = "Process timed out after 4 seconds";
                    allPassed = false;
                } else {
                    actualOutput = readStream(runProc.getInputStream()).trim();
                    String expected = tc.getExpectedOutput().trim();
                    // Normalize line endings and multiple spaces
                    String normActual = actualOutput.replaceAll("\\r\\n", "\n").trim();
                    String normExpected = expected.replaceAll("\\r\\n", "\n").trim();
                    boolean pass = normActual.equals(normExpected);
                    if (!pass) {
                        allPassed = false;
                    }
                    summary.results.add(new TestResult(tc.getTestNumber(), tc.getInputData(), expected, actualOutput, pass, error));
                }
            }
            summary.allPassed = allPassed && !summary.results.isEmpty();

        } catch (Exception e) {
            summary.compilationSuccess = false;
            summary.compilerOutput = "Execution Error: " + e.getMessage();
        } finally {
            cleanupDir(tempDir);
        }
        return summary;
    }

    private static String readStream(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private static void cleanupDir(Path dir) {
        if (dir == null || !Files.exists(dir)) return;
        try {
            Files.walk(dir)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                });
        } catch (Exception ignored) {}
    }
}
