
package farmconnect;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

public class Server {

    private static final int PORT = 5000;

    private static final Path DATA_FOLDER =
            Paths.get("FarmConnectData");

    private static final Path FARMERS =
            DATA_FOLDER.resolve("farmers.txt");

    private static final Path FARMS =
            DATA_FOLDER.resolve("farms.txt");

    private static final Path FIELD_DATA =
            DATA_FOLDER.resolve("field_data.txt");

    private static final Path ALERTS =
            DATA_FOLDER.resolve("alerts.txt");

    public static void main(String[] args) {

        createStorage();

        System.out.println("==================================");
        System.out.println("       FARMCONNECT SERVER");
        System.out.println("==================================");

        try (ServerSocket server = new ServerSocket(PORT)) {

            System.out.println("Server started successfully!");
            System.out.println("Port number: " + PORT);
            System.out.println("Waiting for farmer clients...");

            while (true) {

                Socket socket = server.accept();

                System.out.println("\nNew client connected: "
                        + socket.getInetAddress());

                Thread thread = new Thread(
                        () -> handleClient(socket));

                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }

    private static void createStorage() {

        try {
            Files.createDirectories(DATA_FOLDER);

        } catch (IOException e) {
            System.out.println("Storage creation failed: "
                    + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {

        try (
            Socket client = socket;
            DataInputStream input =
                    new DataInputStream(client.getInputStream());
            DataOutputStream output =
                    new DataOutputStream(client.getOutputStream())
        ) {

            boolean connected = true;

            while (connected) {

                String choice = input.readUTF();

                switch (choice) {

                    case "REGISTER": {

                        String name = input.readUTF();
                        String phone = input.readUTF();
                        String location = input.readUTF();

                        String record =
                                "Farmer Name: " + name
                                + "\nPhone: " + phone
                                + "\nLocation: " + location
                                + "\nDate: " + LocalDateTime.now()
                                + "\n-----------------------------";

                        saveRecord(FARMERS, record);

                        System.out.println("Farmer registered: " + name);

                        output.writeUTF(
                                "Farmer registered successfully!\n"
                                + "Welcome to FarmConnect, " + name + "!");

                        break;
                    }

                    case "FARM": {

                        String farmer = input.readUTF();
                        String farmName = input.readUTF();
                        String crop = input.readUTF();
                        String area = input.readUTF();
                        String location = input.readUTF();

                        String record =
                                "Farmer: " + farmer
                                + "\nFarm Name: " + farmName
                                + "\nCrop: " + crop
                                + "\nFarm Area: " + area + " acres"
                                + "\nLocation: " + location
                                + "\nDate: " + LocalDateTime.now()
                                + "\n-----------------------------";

                        saveRecord(FARMS, record);

                        System.out.println(
                                "Farm details received from " + farmer);

                        output.writeUTF(
                                "Farm details saved successfully!");

                        break;
                    }

                    case "DATA": {

                        String farmer = input.readUTF();
                        String crop = input.readUTF();

                        double moisture =
                                Double.parseDouble(input.readUTF());

                        double temperature =
                                Double.parseDouble(input.readUTF());

                        double rainfall =
                                Double.parseDouble(input.readUTF());

                        String record =
                                "Farmer: " + farmer
                                + "\nCrop: " + crop
                                + "\nSoil Moisture: " + moisture + "%"
                                + "\nTemperature: " + temperature + " C"
                                + "\nRainfall: " + rainfall + " mm"
                                + "\nDate: " + LocalDateTime.now()
                                + "\n-----------------------------";

                        saveRecord(FIELD_DATA, record);

                        List<String> newAlerts = new ArrayList<>();

                        if (moisture < 30) {
                            newAlerts.add(
                                    "Low soil moisture. Irrigation may be required.");
                        }

                        if (temperature > 35) {
                            newAlerts.add(
                                    "High temperature. Monitor the crop.");
                        }

                        if (rainfall < 10) {
                            newAlerts.add(
                                    "Low rainfall recorded.");
                        }

                        for (String alert : newAlerts) {
                            saveRecord(ALERTS,
                                    "Farmer: " + farmer
                                    + "\n" + alert
                                    + "\nDate: " + LocalDateTime.now()
                                    + "\n-----------------------------");
                        }

                        StringBuilder response = new StringBuilder();

                        response.append("Field data submitted successfully!\n");
                        response.append("Farmer: ").append(farmer).append("\n");
                        response.append("Crop: ").append(crop).append("\n");
                        response.append("Soil Moisture: ")
                                .append(moisture).append("%\n");
                        response.append("Temperature: ")
                                .append(temperature).append(" C\n");
                        response.append("Rainfall: ")
                                .append(rainfall).append(" mm\n");

                        if (newAlerts.isEmpty()) {

                            response.append(
                                    "\nNo alerts. Conditions are within sample limits.");

                        } else {

                            response.append("\nAGRICULTURAL ALERTS:\n");

                            for (String alert : newAlerts) {
                                response.append("- ")
                                        .append(alert)
                                        .append("\n");
                            }
                        }

                        System.out.println(
                                "Field data received from " + farmer);

                        output.writeUTF(response.toString());

                        break;
                    }

                    case "ALERTS": {

                        String result = readFile(ALERTS);

                        if (result.isEmpty()) {
                            result = "No agricultural alerts available.";
                        } else {
                            result = "========== FARM ALERTS ==========\n"
                                    + result;
                        }

                        output.writeUTF(result);

                        break;
                    }

                    case "REPORT": {

                        StringBuilder report = new StringBuilder();

                        report.append("========== FARMCONNECT REPORT ==========\n\n");

                        report.append("FARMER RECORDS\n");
                        report.append(readFile(FARMERS));
                        report.append("\nFARM DETAILS\n");
                        report.append(readFile(FARMS));
                        report.append("\nFIELD DATA\n");
                        report.append(readFile(FIELD_DATA));
                        report.append("\nAGRICULTURAL ALERTS\n");
                        report.append(readFile(ALERTS));

                        output.writeUTF(report.toString());

                        System.out.println("Farm report sent to client.");

                        break;
                    }

                    case "EXIT": {

                        output.writeUTF(
                                "Disconnected from FarmConnect Server.");

                        System.out.println("Client disconnected.");

                        connected = false;

                        break;
                    }

                    default: {

                        output.writeUTF("Invalid request.");

                    }
                }
            }

        } catch (NumberFormatException e) {

            System.out.println("Invalid numerical data received.");

        } catch (IOException e) {

            System.out.println("Client connection ended: "
                    + e.getMessage());
        }
    }

    private static synchronized void saveRecord(
            Path file, String record) {

        try {

            Files.writeString(
                    file,
                    record + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException e) {

            System.out.println("File storage error: "
                    + e.getMessage());
        }
    }

    private static String readFile(Path file) {

        try {

            if (Files.exists(file)) {

                return Files.readString(
                        file, StandardCharsets.UTF_8);
            }

        } catch (IOException e) {

            System.out.println("File reading error: "
                    + e.getMessage());
        }

        return "";
    }
}
