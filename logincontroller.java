public class logincontroller {

    // ================= LOGIN METHOD =================
    public static user login(String name, String ageText, String email) throws Exception {

        // ===== NAME VALIDATION =====
        if (name == null || name.trim().isEmpty()) {
            throw new Exception("Name is required");
        }

        if (name.matches(".*\\d.*")) {
            throw new Exception("Name cannot contain numbers");
        }

        // ===== AGE VALIDATION =====
        int age;

        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            throw new Exception("Age must be a number");
        }

        // 🔥 AGE RULE (THIS FIXES YOUR ISSUE)
        if (age < 13) {
            throw new Exception("You must be at least 13 years old to use this app");
        }

        if (age > 120) {
            throw new Exception("Invalid age");
        }

        // ===== EMAIL VALIDATION =====
        if (email == null || email.trim().isEmpty()) {
            throw new Exception("Email is required");
        }

        if (!email.contains("@") || !email.contains(".")) {
            throw new Exception("Invalid email format");
        }

        // ===== RETURN USER OBJECT =====
        return new user(
                name.trim(),
                age,
                email.trim()
        );
    }
}
