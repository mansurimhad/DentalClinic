package com.dentalclinic;

import com.dentalclinic.service.UserService;

public class TestRegister {

    public static void main(String[] args) {

        UserService service = new UserService();

        boolean result = service.register(
                "Иван Иванов",
                "test@mail.com",
                "123456",
                "2000-01-01"
        );

        System.out.println("Регистрация: " + result);
    }
}