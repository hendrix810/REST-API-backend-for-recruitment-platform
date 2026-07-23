package com.backend.Utilities;

import com.backend.Exceptions.BusinessException;
import com.backend.TestData;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.opentest4j.AssertionFailedError;
import org.springframework.test.context.event.annotation.BeforeTestExecution;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.backend.TestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@Slf4j
class ValidatorTester {
    private TestResult result;
    private static final ArrayList<TestResult> resultList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        this.result = new TestResult();
    }

    @AfterEach
    void tearDown() {
        log.info(STR."""
                \n==================== TEST REPORT ====================
                Test case           : \{result.getTestName()}
                Execution time      : \{result.getDuration()} ms
                Failed input  : \{result.getFailedInputsString()}
                Total inputs checked: \{result.getCheckedCount()}
                Successed inputs: \{result.getSuccessCount()}
                Failed inputs: \{result.getFailedCount()}
                Result              : \{result.Success()}
                =======================================================
                """);
        resultList.add(this.result);
    }

    @AfterAll
    static void printReport() {
        resultList.sort(Comparator.comparing(TestResult::isTestSuccessed));
        System.out.println("==============================================================================================================");
        System.out.printf("| %-34s | %8s | %7s | %7s | %6s | %-7s |%n",
                "Test Case",
                "Time(ms)",
                "Checked",
                "Success",
                "Failed",
                "Result");
        System.out.println("==============================================================================================================");

        for (TestResult result : resultList) {
            System.out.printf("| %-34s | %8d | %7d | %7d | %6d | %-7s |%n",
                    result.getTestName(),
                    result.getDuration(),
                    result.getCheckedCount(),
                    result.getSuccessCount(),
                    result.getFailedCount(),
                    result.isTestSuccessed() ? "PASS" : "FAIL");
        }

        System.out.println("==============================================================================================================");

        System.out.println();
        System.out.println("Failed Inputs:");

        for (TestResult result : resultList) {

            if (!result.getFailedInputs().isEmpty()) {

                System.out.println("------------------------------------------------------------");
                System.out.printf("Test : %s%n", result.getTestName());
                System.out.println("------------------------------------------------------------");

                for (String input : result.getFailedInputs()) {
                    System.out.printf(" - %s%n", input);
                }

                System.out.println();
            }
        }
    }

    @Test
    void isUsernameValid_success() {
        result.start("isUsernameValid_success");
        for (String input:VALID_USERNAMES){
            try{
                assertDoesNotThrow(() -> Validator.isUsernameValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isFullNameValid_success() {
        result.start("isFullNameValid_success");
        for (String input:VALID_FULL_NAMES){
            try{
                assertDoesNotThrow(() -> Validator.isFullNameValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isPasswordValid_success() {
        result.start("isPasswordValid_success");
        for (String input:VALID_PASSWORDS){
            try{
                assertDoesNotThrow(() -> Validator.isPasswordValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isPhoneNumberValid_success() {
        result.start("isPhoneNumberValid_success");
        for (String input:VALID_PHONE_NUMBERS){
            try{
                assertDoesNotThrow(() -> Validator.isPhonenumberValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isEmailValid_success() {
        result.start("isEmailValid_success");
        for (String input:VALID_EMAILS){
            try{
                assertDoesNotThrow(() -> Validator.isEmailValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isCompanyNameValid_success() {
        result.start("isCompanyNameValid_success");
        for (String input:VALID_COMPANY_NAMES){
            try{
                assertDoesNotThrow(() -> Validator.isCompanyNameValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isJobTitleValid_success() {
        result.start("isJobTitleValid_success");
        for (String input:VALID_JOB_TITLES){
            try{
                assertDoesNotThrow(() -> Validator.isJobTitleValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }


    @Test
    void isUsernameValid_invalid() {
        result.start("isUsernameValid_Failed");
        for (String input:INVALID_USERNAMES){
            try{
                assertThrows(BusinessException.class,() -> Validator.isUsernameValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isFullNameValid_invalid() {
        result.start("isFullNameValid_invalid");
        for (String input:INVALID_FULL_NAMES){
            try{
                assertThrows(BusinessException.class,() -> Validator.isFullNameValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isPasswordValid_invalid() {
        result.start("isPasswordValid_invalid");
        for (String input:INVALID_PASSWORDS){
            try{
                assertThrows(BusinessException.class,() -> Validator.isPasswordValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isPhoneNumberValid_invalid() {
        result.start("isPhoneNumberValid_invalid");
        for (String input:INVALID_PHONE_NUMBERS) {
            try{
                assertThrows(BusinessException.class,() -> Validator.isPhonenumberValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isEmailValid_invalid() {
        result.start("isEmailValid_invalid");
        for (String input:INVALID_EMAILS) {
            try {
                assertThrows(BusinessException.class,() -> Validator.isEmailValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isCompanyNameValid_invalid() {
        result.start("isCompanyNameValid_invalid");
        for (String input:INVALID_COMPANY_NAMES) {
            try{
                assertThrows(BusinessException.class,() -> Validator.isCompanyNameValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }

    @Test
    void isJobTitleValid_invalid() {
        result.start("isJobTitleValid_invalid");
        for (String input:INVALID_JOB_TITLES) {
            try{
                assertThrows(BusinessException.class,() -> Validator.isJobTitleValid(input));
                result.success();
            } catch (AssertionFailedError e) {
                result.failed(input);
            }
        }
        result.end();
        if(!result.isTestSuccessed()) throw new AssertionFailedError();
    }
}