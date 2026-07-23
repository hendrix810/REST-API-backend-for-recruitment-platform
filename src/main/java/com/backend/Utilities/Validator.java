package com.backend.Utilities;

import com.backend.Exceptions.BusinessException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public class Validator<T> {
    public static void isUsernameValid(String username) throws BusinessException {
        // Username hợp lệ là khi đáp ứng các đk:
        // - Không empty, blank
        // - Không chứa khoảng trắng
        // - Không bắt đầu bằng số
        // - Không ngắn hơn 3 ký tự và không dài hơn 20 ký tự
        // - Không chứa khoảng trống
        // - Không chứa ký tự đặc biệt
        // - Không chứa chữ hoa
        if (username==null||username.isBlank()) throw new BusinessException("username không được để trống");
        if (Character.isDigit(username.charAt(0))) throw new BusinessException(("username không hợp lệ"));
        if (username.length() < 3) throw new BusinessException("username quá ngắn");
        if (username.length() > 20) throw new BusinessException("username quá dài");
        if (username.contains(" ")) throw new BusinessException("username không được chứa khoảng trắng");
        String regex = "^[a-z0-9]+$";
        if (!username.matches(regex)) throw new BusinessException("username không hợp lệ");
        Set<String> notAllowedUsernames = new HashSet<>(List.of("root","user","admin","administrator","true","false","system","null"));

        for(String notAllowedUserName:notAllowedUsernames){
            if (username.equalsIgnoreCase(notAllowedUserName)||username.contains(notAllowedUserName)) throw new BusinessException("username không được phép sử dụng");
        }
    }

    public static void isFullNameValid(String fullname) throws BusinessException {
        // Tên của người dùng hợp lệ:
        // - Không null, blank
        // - Không ngắn hơn 2 ký tự
        // - Không có ký tự đặc biệt
        // - không có digit
        if (fullname==null||fullname.isBlank()) throw new BusinessException("tên không được để trống");
        if (fullname.length()<=5) throw new BusinessException("tên quá ngắn, tối thiểu 5 ký tự");
        if (fullname.length()>40) throw new BusinessException("tên quá dài");

        for (Character w:fullname.toCharArray()){
            if (Character.isDigit(w)) throw new BusinessException("tên không được chứa số");
            if (!Character.isLetterOrDigit(w)){
                if(!Character.isSpaceChar(w)) throw new BusinessException("tên không được chứa ký tự đặc biệt");
            }
        }
    }

    public static void isPasswordValid(String password) throws BusinessException {
        // Password hợp lệ:
        // - Không empty, blank
        // - Không chứa khoảng trắng
        // - Không ngắn hơn 8 ký tự
        // - Có ký tự đặc biệt
        // - Có uppercase, lowercase letter
        // - Có digit

        //Code mới:
        String regex = "^[\\x21-\\x7E]+$";
        if (!password.matches(regex)) {
            throw new BusinessException("password chứa ký tự không hợp lệ");
        }

        if (password == null || password.isBlank()) throw new BusinessException("password không được để trống");
        if (password.length() < 8) throw new BusinessException("password quá ngắn");
        if (password.length() >= 64) throw new BusinessException("password quá dài");
        if (password.contains(" ")) throw new BusinessException("password không được chứa khoảng trắng");

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            hasUpper |= Character.isUpperCase(c);
            hasLower |= Character.isLowerCase(c);
            hasDigit |= Character.isDigit(c);
            hasSpecial |= !Character.isLetterOrDigit(c);

            if (hasUpper && hasLower && hasDigit && hasSpecial)
                return;
        }
        if (!hasUpper) throw new BusinessException("password phải có ít nhất 1 chữ viết hoa");
        if (!hasLower) throw new BusinessException("password phải có ít nhất 1 chữ thường");
        if (!hasDigit) throw new BusinessException("password phải có ít nhất 1 số");
        throw new BusinessException("password phải có ít nhất 1 ký tự đặc biệt");
    }

    public static void isPhonenumberValid(String phonenumber) throws BusinessException {
        // Số điện thoại hợp lệ:
        // - Không blank, empty
        // - Chính xác 10 hoặc 11 ký tự
        // - Chỉ có số
        // - Bắt đầu bằng 03, 05, 07, 08, 09 (Đầu số Việt Nam)
        if (phonenumber.isBlank()) throw new BusinessException("Số điện thoại không được để trống");
        if (!(phonenumber.length() == 10) && !(phonenumber.length() == 11)) throw new BusinessException("Số ký tự trong SDT không hợp lệ");
        for (char n : phonenumber.toCharArray()) {
            if (!Character.isDigit(n))
                throw new BusinessException("SDT không được chứa chữ hoặc ký tự đặc biệt");
        }
        if (
                !phonenumber.startsWith("03")
                        && !phonenumber.startsWith("052")
                        && !phonenumber.startsWith("056")
                        && !phonenumber.startsWith("058")
                        && !phonenumber.startsWith("055")
                        && !phonenumber.startsWith("059")
                        && !phonenumber.startsWith("07")
                        && !phonenumber.startsWith("08")
                        && !phonenumber.startsWith("09")
        ) throw new BusinessException("Số điện thoại không hợp lệ");
    }

    public static void isEmailValid(String email) throws BusinessException {
        /*
         * Rule:
         * - Local part chỉ cho phép chữ, số và một số ký tự phổ biến
         * - Phải có đúng 1 ký tự @
         * - Domain phải có dấu chấm
         * - Không có hai dấu chấm liền kề
         * - Không cho phép khoảng trắng
         * - Không cho phép domain bắt đầu/kết thúc bằng dấu chấm
         * - TLD tối thiểu 2 ký tự
         */
        // Không được null hoặc blank
        if (email == null || email.isBlank()) throw new BusinessException("email không không được để trống");
        if (email.length()>=50) throw new BusinessException("email quá dài");
        if (!Character.isLetter(email.charAt(0))) throw new BusinessException("email không hợp lệ");
        if (email.contains("..")) throw new BusinessException("email không hợp lệ");

        String EMAIL_REGEX =
                "^[A-Za-z0-9._%+-]+@" +
                        "[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*" +
                        "\\.[A-Za-z]{2,}$";

        Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

        // Kiểm tra email có match regex hay không
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException("email không hợp lệ");
        }
    }

//    public static void isRequestBodyValid(Map<String, Object> requestBody, dto input) throws BusinessException {
//        Set<String> validFields = Arrays.stream(CandidatePatcwhRequest.class.getDeclaredFields()).map(Field::getName).collect(Collectors.toSet());
//        String[] inputField = requestBody.keySet().stream().filter(elem -> !validFields.contains(elem)).toArray(String[]::new);
//        if (inputField.length != 0) {
//            StringJoiner result = new StringJoiner(", ");
//            for (String elem : inputField) {
//                result.add(elem);
//            }
//            throw new BusinessException("Request field không hợp lệ: " + result.toString());
//
//        }
//    }

    public static void isCompanyNameValid(String companyName) throws BusinessException {
        // Tên công ty hợp lệ
        // - Không blank hoặc empty
        // - Không ký tự đặc biệt
        // - Không có số
        // - Chiều dài tối thiểu 7
        if (companyName == null || companyName.isBlank()) throw new BusinessException("Tên công ty không được để trống");

        companyName = companyName.trim();

        if (companyName.length() < 7) throw new BusinessException("Tên công ty phải có ít nhất 3 ký tự");
        if (companyName.length() > 150) throw new BusinessException("Tên công ty quá dài");


        for (char c : companyName.toCharArray()) {
            if (Character.isLetter(c) || Character.isWhitespace(c)) continue;
            if (Character.isDigit(c)) throw new BusinessException("Tên công ty không được chứa số");
            throw new BusinessException(STR."Tên công ty không được chứa ký tự đặc biệt, ký tự \{c}");
        }

        Set<String> seenedWord = new HashSet<>();

        for (String word:companyName.split(" ")){
            if (seenedWord.contains(word)) throw new BusinessException("tên công ty không được chứa chữ trùng lặp");
            else seenedWord.add(word);
        }
    }

    public static void isJobTitleValid(String title) throws BusinessException {
        // Tên job hợp lệ:
        // - Không blank
        // - Tối đa
        // - Tối thiểu 10 ký tự
        // - Tối đa 100 ký tự
        // - Không ký tự đặc biệt
        if (title==null||title.isBlank()) throw new BusinessException("tiêu đều tin không được để trống");
        if (!title.contains(" ")) throw new BusinessException("tiêu đề không hợp lệ");
        if (title.length() > 100) throw new BusinessException("tiêu đề tin quá dài");
        if (title.length() < 10) throw new BusinessException("tiêu đề tin quá ngắn");
        for (char elem : title.toCharArray()){
            if (Character.isDigit(elem)) throw new BusinessException("tên công việc không được chứa số");
            if (!Character.isLetter(elem)&&!Character.isWhitespace(elem)){
                if (!String.valueOf(elem).equals("/")&&!String.valueOf(elem).equals(",")) throw new BusinessException("tên công việc không được chứa ký tự đặc biệt, ký tự "+elem);
            }
        }
    }

    public static void isSkillNameValid(String skillName) throws BusinessException {
        skillName = skillName.trim();
        Pattern SKILL_PATTERN = Pattern.compile("^[A-Za-z0-9+#./ -]+$");
        // Empty
        if (skillName.isEmpty()) {
            throw new BusinessException("tên kỹ năng không được để trống");
        }
        // Length
        if (skillName.length() < 2) {
            throw new BusinessException("tên kỹ năng không được ngắn hơn " + 2 + " ký tự");
        }
        if (skillName.length() > 20) {
            throw new BusinessException("tên kỹ năng không được dài quá " + 20 + " ký tự");
        }
        // Multiple spaces
        if (skillName.contains("  ")) {
            throw new BusinessException("tên kỹ năng không được chứa khoảng trắng liên tiếp");
        }
        // Allowed characters
        if (!SKILL_PATTERN.matcher(skillName).matches()) {
            throw new BusinessException("tên kỹ năng chứa ký tự không hợp lệ");
        }
        // Must contain at least one letter or number
        if (!skillName.matches(".*[A-Za-z0-9].*")) {
            throw new BusinessException("tên kỹ năng có tối thiểu một số hoặc một chữ");
        }
        // Không cho bắt đầu/kết thúc bằng special char
        if (!Character.isLetterOrDigit(skillName.charAt(0))) {
            throw new BusinessException("tên kỹ năng không được bắt đầu bằng ký tự đặc biệt");
        }
        if (!Character.isLetterOrDigit(skillName.charAt(skillName.length() - 1))) {
            throw new BusinessException("tên kỹ năng không được kết thúc bằng ký tự đặc biệt");
        }
    }

    public static void isUserIdValid(String input) throws BusinessException {
        try {
            UUID.fromString(input);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("userId không hợp lệ");
        }
//
//        HashMap<Character, Integer> list = new HashMap<>();
//
//        for (Character i : input.toCharArray()) {
//            if (i.toString().matches("-")) continue;
//            if (list.containsKey(i)) {
//                Integer oldVal = list.get(i);
//                if (oldVal >= 3) throw new BusinessException("userId không hợp lệ");
//                list.replace(i, oldVal, oldVal + 1);
//            } else {
//                list.put(i, 1);
//            }
//        }
    }
}

