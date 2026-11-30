package com.codingplatform;

public class TestCase {
    private int id;
    private int problemId;
    private int testNumber;
    private String inputData;
    private String expectedOutput;

    public TestCase(int id, int problemId, int testNumber, String inputData, String expectedOutput) {
        this.id = id;
        this.problemId = problemId;
        this.testNumber = testNumber;
        this.inputData = inputData;
        this.expectedOutput = expectedOutput;
    }

    public int getId() { return id; }
    public int getProblemId() { return problemId; }
    public int getTestNumber() { return testNumber; }
    public String getInputData() { return inputData; }
    public String getExpectedOutput() { return expectedOutput; }
}
