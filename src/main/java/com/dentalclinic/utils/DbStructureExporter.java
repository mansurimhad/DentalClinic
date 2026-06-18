package com.dentalclinic.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DbStructureExporter {
    public static void main(String[] args) {

        ProcessBuilder pb = new ProcessBuilder(
                "pg_dump",
                "-U", "postgres",
                "-h", "localhost",
                "-p", "5432",
                "-s", "DentalClinic"
        );

        pb.environment().put("12345", "ваш_пароль");

        try {
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"));
            StringBuilder sqlScript = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sqlScript.append(line).append("\n");
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("--- Скрипт создания БД успешно получен ---");
                System.out.println(sqlScript.toString());
            } else {
                System.err.println("Ошибка при выполнении pg_dump. Код ошибки: " + exitCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}