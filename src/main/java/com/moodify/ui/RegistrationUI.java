
package com.moodify.ui;

import java.util.Scanner;
import com.moodify.service.UserService;

public class RegistrationUI {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UserService userService = new UserService();

        System.out.println("================================");
        System.out.println("       MOODIFY REGISTRATION");
        System.out.println("================================");

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String result = userService.register(username, email, password);

        System.out.println("\n" + result);

        sc.close();
    }
}
