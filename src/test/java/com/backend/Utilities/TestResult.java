package com.backend.Utilities;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;


@Getter
@Setter
public class TestResult {
    private String testName = "none";
    private boolean testSuccessed = true;
    private int checkedCount = 0;
    private int successCount = 0;
    private int failedCount = 0;
    private List<String> failedInputs = new ArrayList<>();
    private long duration;

    private long start;
    private long end;

    public TestResult() {
    }

    public void success(){
        this.successCount+=1;
        this.checkedCount+=1;
    }

    public void failed(String failedInput){
        this.failedCount+=1;
        this.checkedCount+=1;
        this.failedInputs.add(failedInput);
    }

    public void start(String testName){
        this.start = System.currentTimeMillis();
        this.testName = testName;
    }

    public void end(){
        this.end = System.currentTimeMillis();
        this.duration = end-start;
        this.testSuccessed = this.failedCount == 0;
    }

    public String Success() {
        if (this.testSuccessed) return "SUCCESS";
        else return "FAILED";
    }

    public String getFailedInputsString() {
        StringJoiner result = new StringJoiner(", ");
        for (String input:this.failedInputs){
            result.add(input);
        }
        return result.toString();
    }
}
