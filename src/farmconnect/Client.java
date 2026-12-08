
package farmconnect;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("       FARMCONNECT CLIENT");
        System.out.println("==================================");

        try (
            Socket socket = new Socket("localhost", 5000);
            DataInputStream input =
                    new DataInputStream(socket.getInputStream());
            DataOutputStream output =
                    new DataOutputStream(socket.getOutputStream())
        ) {

            System.out.println("Connected to FarmConnect Server!");

            boolean running = true;

            while (running) {

                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Register Farmer");
                System.out.println("2. Add Farm Details");
                System.out.println("3. Submit Field Data");
                System.out.println("4. View Farm Alerts");
                System.out.println("5. View Farm Report");
                System.out.println("6. Exit");

                System.out.print("Enter your choice: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {

                    case "1": {

                        output.writeUTF("REGISTER");

                        System.out.print("Enter farmer name: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter phone number: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter location: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.println("\nSERVER RESPONSE:");
                        System.out.println(input.readUTF());

                        break;
                    }

                    case "2": {

                        output.writeUTF("FARM");

                        System.out.print("Enter farmer name: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter farm name: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter crop name: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter farm area in acres: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter farm location: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.println("\nSERVER RESPONSE:");
                        System.out.println(input.readUTF());

                        break;
                    }

                    case "3": {

                        output.writeUTF("DATA");

                        System.out.print("Enter farmer name: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter crop name: ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter soil moisture (%): ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter temperature (C): ");
                        output.writeUTF(scanner.nextLine());

                        System.out.print("Enter rainfall (mm): ");
                        output.writeUTF(scanner.nextLine());

                        System.out.println("\nSERVER RESPONSE:");
                        System.out.println(input.readUTF());

                        break;
                    }

                    case "4": {

                        output.writeUTF("ALERTS");

                        System.out.println("\nSERVER RESPONSE:");
                        System.out.println(input.readUTF());

                        break;
                    }

                    case "5": {

                        output.writeUTF("REPORT");

                        System.out.println("\n"
                                + input.readUTF());

                        break;
                    }

                    case "6": {

                        output.writeUTF("EXIT");

                        System.out.println("\n"
                                + input.readUTF());

                        running = false;

                        break;
                    }

                    default: {

                        System.out.println(
                                "Invalid choice! Enter a number from 1 to 6.");

                    }
                }
            }

        } catch (ConnectException e) {

            System.out.println("\nServer is not running!");
            System.out.println("Please start Server.java first.");

        } catch (IOException e) {

            System.out.println("\nCommunication error: "
                    + e.getMessage());
        }

        System.out.println("FarmConnect Client Closed.");
    }
}
