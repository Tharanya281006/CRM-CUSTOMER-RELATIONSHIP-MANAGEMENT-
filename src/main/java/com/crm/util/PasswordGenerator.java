package com.crm.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        String raw = "manager90";
        if (args != null && args.length > 0) {
            raw = args[0];
        }
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        String hash = enc.encode(raw);
        System.out.println(hash);
    }
}
