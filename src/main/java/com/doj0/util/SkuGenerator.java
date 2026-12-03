package com.doj0.util;

public class SkuGenerator {
    
    public static String generateSku(String name) {

        String[] words = name.trim().toUpperCase().split("\\s+");

        StringBuilder prefix = new StringBuilder();

        for (String word : words) {
            prefix.append(
                word.substring(0, Math.min(word.length(), 4))
            ).append("-");
        }

        return prefix.toString();
    }
}
