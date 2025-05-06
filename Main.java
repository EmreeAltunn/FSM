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
            case "SYMBOLS":
                for (int i = 1; i < tokens.length; i++) {
                    String symbol = tokens[i];
                    System.out.println("Declared symbol: " + symbol);
                }
                break;

            case "STATES":
                for (int i = 1; i < tokens.length; i++) {
                    String state = tokens[i];
                    System.out.println("Declared state: " + state);
                }
                break;

            case "INITIAL-STATE":
                if (tokens.length >= 2) {
                    String initial = tokens[1];
                    System.out.println("Initial state set to: " + initial);
                } else {
                    System.out.println("No initial state provided.");
                }
                break;

            case "FINAL-STATES":
                for (int i = 1; i < tokens.length; i++) {
                    String finalState = tokens[i];
                    System.out.println("Declared final state: " + finalState);
                }
                break;

            case "TRANSITIONS":
                String joined = trimmedInput.substring("TRANSITIONS".length()).trim();
                String[] transitions = joined.split(",");
                for (String t : transitions) {
                    String[] parts = t.trim().split("\\s+");
                    if (parts.length == 3) {
                        String symbol = parts[0];
                        String from = parts[1];
                        String to = parts[2];
                        System.out.println("Transition: " + symbol + " " + from + " -> " + to);
                    } else {
                        System.out.println("Invalid transition format: " + t);
                    }
                }
                break;

            case "EXECUTE":
                if (tokens.length >= 2) {
                    String inputStr = tokens[1];
                    System.out.println("Executing on input: " + inputStr);
                } else {
                    System.out.println("No input string provided to EXECUTE.");
                }
                break;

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
