import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        FSM fsm = new FSM();
        Scanner scanner = new Scanner(System.in);

        if (args.length == 1) {
            String file = args[0];
            try {
                List<String> lines = Files.readAllLines(Paths.get(file));
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        handleCommand(fsm, line);
                    }
                }
            } catch (IOException e) {
                System.out.println("Error: Could not open file " + file);
            }
            return;
        }

        System.out.println("FSM DESIGNER 1.0 " + LocalDateTime.now());
        while (true) {
            System.out.print("? ");
            String line = scanner.nextLine();
            handleCommand(fsm, line);
        }
    }

    public static void handleCommand(FSM fsm, String input) {
        String trimmedInput = input.split(";")[0].trim();
        if (trimmedInput.isEmpty()) return;

        String[] tokens = trimmedInput.split("\\s+");
        String command = tokens[0].toUpperCase();

        switch (command) {
            case "LOAD":
                if (tokens.length == 1) {
                    System.out.println("Error: No filename provided for LOAD command");
                } else {
                    String filename = tokens[1];
                    if (filename.endsWith(".fsm")) {
                        // TODO: deserialize FSM from binary
                        System.out.println("Binary FSM loading not yet implemented.");
                    } else {
                        try {
                            List<String> lines = Files.readAllLines(Paths.get(filename));
                            for (String line : lines) {
                                if (!line.trim().isEmpty()) {
                                    handleCommand(fsm, line);
                                }
                            }
                        } catch (IOException e) {
                            System.out.println("Error: Failed to read file " + filename + " - " + e.getMessage());
                        }
                    }
                }
                break;

            default:
                System.out.println("Unknown command: " + command);
                break;
        }
    }
}
