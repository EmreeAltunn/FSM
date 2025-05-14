import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FSM implements Serializable {
    private static final long serialVersionUID = 1L;
    private Set<String> symbols;
    private Set<String> states;
    private Set<String> finalStates;
    private String initialState;
    private Map<String, Map<String, String>> transitions;
    private transient PrintWriter logWriter;
    private String versionNo = "2.47.1.windows.1";

    public FSM() {
        this.symbols = new HashSet<>();
        this.states = new LinkedHashSet<>();
        this.initialState = "null";
        this.finalStates = new HashSet<>();
        this.transitions = new HashMap<>();
        this.logWriter = null;
}


 private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }

 private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();

        if (this.states == null) {
            this.states = new LinkedHashSet<>();
        } else {
            this.states = new LinkedHashSet<>(this.states);
        }
        if (this.symbols == null) this.symbols = new HashSet<>();
        if (this.finalStates == null) this.finalStates = new HashSet<>();
        if (this.transitions == null) this.transitions = new HashMap<>();

        logWriter = null;
    }

public void start(String[] args) {
        if (args.length > 0) {
            String result = executeCommandFile(args[0]);

            System.out.print(result);
            return;
        }

        System.out.println("FSM DESIGNER " + versionNo);

        System.out.println(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM d, uuuu, HH:mm", Locale.ENGLISH)));

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.print("? ");
            String command = readCommand(scanner);
            String result = processCommand(command);


            if (result != null && !result.isEmpty()) {

                System.out.println(result.trim());
                System.out.println();
            }


            if (logWriter != null && command != null && !command.trim().isEmpty() && !command.trim().startsWith(";")) {
                logWriter.println(command.trim());
                if (result != null && !result.isEmpty()) {
                    logWriter.println(result.trim());
                    logWriter.println();
                }
                logWriter.flush();
            }

            if ("TERMINATED BY USER".equals(result)) {
                running = false;
            }
        }

        scanner.close();

        if (logWriter != null) {
            logWriter.close();
            logWriter = null;
        }
    }
 private String readCommand(Scanner scanner) {
        StringBuilder commandBuilder = new StringBuilder();
        boolean semicolonFound = false;

        while (!semicolonFound && scanner.hasNextLine()) {
            String line = scanner.nextLine(); 

            if (line.trim().isEmpty()) {
                continue; 
            }

            if (line.trim().startsWith(";") && commandBuilder.length() == 0) {
                if (logWriter != null) {
                    logWriter.println(line.trim());
                    logWriter.flush();
                }
                continue; 
            }

            int semicolonPos = line.indexOf(';');
            if (semicolonPos >= 0) {
                commandBuilder.append(line, 0, semicolonPos + 1);
                semicolonFound = true;
            } else {
                commandBuilder.append(line).append("\n");
            }
        }
        return commandBuilder.toString().trim();
    }
    
    private String processCommand(String command) {
        if (command == null || command.trim().isEmpty() || command.trim().startsWith(";")) {
            return "";
        }

        if (!command.endsWith(";")) {
            int lastCharIndex = command.length() - 1;
            while(lastCharIndex >= 0 && Character.isWhitespace(command.charAt(lastCharIndex))) {
                lastCharIndex--;
            }
            if (lastCharIndex < 0 || command.charAt(lastCharIndex) != ';') {
                return "ERROR: Command missing terminator ';'";
            }
        }


        int semicolonPos = command.lastIndexOf(';');
        String commandPart = (semicolonPos >= 0) ? command.substring(0, semicolonPos).trim() : command.trim();


        if (commandPart.isEmpty() && command.trim().equals(";")) {
            return "";
        }
        if (commandPart.isEmpty()){
            return "ERROR: Missing command before ';'";
        }

        String[] parts = commandPart.split("\\s+", 2);
        String commandName = parts[0].toUpperCase();
        String arguments = (parts.length > 1) ? parts[1].trim() : "";

        switch (commandName) {
            case "EXIT": return "TERMINATED BY USER";
            case "LOG": return handleLogCommand(arguments);
            case "SYMBOLS": return handleSymbolsCommand(arguments);
            case "STATES": return handleStatesCommand(arguments);
            case "INITIAL-STATE": return handleInitialStateCommand(arguments);
            case "FINAL-STATES": return handleFinalStatesCommand(arguments);
            case "TRANSITIONS": return handleTransitionsCommand(arguments);
            case "PRINT": return handlePrintCommand(arguments);
            case "COMPILE": return handleCompileCommand(arguments);
            case "CLEAR": return handleClearCommand();
            case "LOAD": return handleLoadCommand(arguments);
            case "EXECUTE": return handleExecuteCommand(arguments);
            case "SYMBOL": return "Warning: invalid command";
            default: return "Warning: invalid command " + parts[0];
        }
    }
    private String handleLogCommand(String arguments) {
        String filename = arguments;
       if (filename.isEmpty()) {
            if (logWriter != null) {
                logWriter.close();
                logWriter = null;
                return "STOPPED LOGGING";
            } else {
                return "LOGGING was not enabled";
            }
        }
        if (logWriter != null) {
            logWriter.close();
            logWriter = null;
        }
        try {
            logWriter = new PrintWriter(new FileWriter(filename, false));
            return "Logging to file: " + filename;
        } catch (IOException | SecurityException e) {
            logWriter = null;
            return "ERROR: Failed to create log file: " + e.getMessage();
        }
    }

      private String handleSymbolsCommand(String arguments) {
        if (arguments.isEmpty()) {
            if (symbols.isEmpty()) {
                return "No symbols defined";
            }
            return String.join(", ", new TreeSet<>(symbols));
        }

        String[] parts = arguments.split("\\s+");
        List<String> invalidSymbols = new ArrayList<>();
        List<String> duplicateSymbols = new ArrayList<>();

        for (String symbolArg : parts) {
            if (symbolArg.isEmpty()) continue;
            String symbolLower = symbolArg.toLowerCase();

            if (symbolLower.length() == 1 && symbolLower.matches("[a-z0-9]")) {
                if (symbols.contains(symbolLower)) {
                    duplicateSymbols.add(symbolArg);
                } else {
                    symbols.add(symbolLower);
                }
            } else {
                invalidSymbols.add(symbolArg);
            }
        }

        StringBuilder result = new StringBuilder();

        if (!invalidSymbols.isEmpty()) {
            result.append("Warning: invalid symbols ").append(String.join(", ", invalidSymbols));
        }

        if (!duplicateSymbols.isEmpty()) {
            if (result.length() > 0) result.append("\n");
            result.append("Warning ").append(String.join(", ", duplicateSymbols)).append(" were already declared as a symbol");
        }

        return result.toString();
    }
private String handleStatesCommand(String arguments) {
        if (arguments.isEmpty()) {
            if (states.isEmpty()) {
                return "No states defined";
            }
            return String.join(", ", states);
        }

        String[] parts = arguments.split("\\s+");
        Set<String> reserved = Set.of(
                "TRANSITIONS", "INITIAL-STATE", "FINAL-STATES", "SYMBOLS",
                "STATES", "PRINT", "EXECUTE", "COMPILE", "LOAD", "CLEAR", "EXIT", "LOG"
        );

        List<String> duplicateStates = new ArrayList<>();
        List<String> newlyAdded = new ArrayList<>();
        List<String> statesAlsoSymbols = new ArrayList<>();

        for (String stateArg : parts) {
            if (stateArg.isEmpty()) continue;
            String stateUpper = stateArg.toUpperCase();

            if (reserved.contains(stateUpper)) continue;

            if (isValidStateIdentifier(stateUpper)) {
                if (states.contains(stateUpper)) {
                    duplicateStates.add(stateUpper);
                } else {
                    states.add(stateUpper);
                    newlyAdded.add(stateUpper);
                }
                if (symbols.contains(stateUpper.toLowerCase())) {
                    statesAlsoSymbols.add(stateUpper);
                }
            }
        }

        StringBuilder warnings = new StringBuilder();
        if (!statesAlsoSymbols.isEmpty()) {
            warnings.append("Warning: ").append(statesAlsoSymbols.get(0))
                    .append(" is both a symbol and a state");
        }

        Set<String> repeatedStates = new LinkedHashSet<>(duplicateStates);
        for (String s : newlyAdded) {
            if (states.contains(s) && duplicateStates.contains(s)) {
                repeatedStates.add(s);
            }
        }

        if (!repeatedStates.isEmpty()) {
            if (warnings.length() > 0) warnings.append(", ");
            warnings.append("states ").append(String.join(", ", repeatedStates)).append(" declared multiple times");
        }

        return warnings.toString();
    }

    private boolean isValidStateIdentifier(String state) {
        return state != null && !state.isEmpty() && state.matches("[a-zA-Z0-9]+");
    }

    private String handleInitialStateCommand(String arguments) {
        String stateArg = arguments;
        if (stateArg.isEmpty()) return "ERROR: Initial state not specified";
        if (stateArg.contains(" ")) return "ERROR: INITIAL-STATE takes exactly one state argument.";

        String stateUpper = stateArg.toUpperCase();
        if (!isValidStateIdentifier(stateUpper)) return "ERROR: Invalid state identifier '" + stateArg + "'";

        String warning = "";
        if (!states.contains(stateUpper)) {
            states.add(stateUpper);
            warning = "Warning: " + stateUpper + " was not previously declared as a state";
        }
        initialState = stateUpper;
        return warning;
    }


    private String handleFinalStatesCommand(String arguments) {
        if (arguments.isEmpty()) return "ERROR: No final states specified";
        String[] parts = arguments.split("\\s+");
        List<String> warnings = new ArrayList<>();
        boolean addedToFinal = false;
        boolean addedToStates = false;

        for (String stateArg : parts) {
            if (stateArg.isEmpty()) continue;
            String stateUpper = stateArg.toUpperCase();

            if (!isValidStateIdentifier(stateUpper)) {
                continue;
            }

            String stateWarning = "";
            if (!states.contains(stateUpper)) {
                states.add(stateUpper);
                addedToStates = true;
                stateWarning = "Warning: " + stateUpper + " was not previously declared as a state";
                warnings.add(stateWarning);
            }

            if (finalStates.add(stateUpper)) {
                addedToFinal = true;
            }
        }

        if (!warnings.isEmpty()) {
            return String.join("\n", warnings);
        }
        return "";
    }

    private String handleTransitionsCommand(String arguments) {
        if (arguments.trim().isEmpty()) return "ERROR: No transition elements provided.";

        String[] transitionElements = arguments.trim().split("\\s*,\\s*");
        Set<String> errorsFound = new LinkedHashSet<>();
        Set<String> warningsFound = new LinkedHashSet<>();
        List<Map<String, String>> validTransitionsToAdd = new ArrayList<>();
        Map<String, String> transitionsInThisCommand = new HashMap<>();
        boolean changesMade = false;

        for (String element : transitionElements) {
            String trimmedElement = element.trim();
            if (trimmedElement.isEmpty()) {
                continue;
            }

            if (trimmedElement.matches(".*\\s[a-zA-Z]\\s+\\d.*")) {
                // Extract the invalid state (single letter)
                String invalidState = trimmedElement.replaceAll(".*\\s([a-zA-Z])\\s+\\d.*", "$1").toUpperCase();
                errorsFound.add("Invalid state " + invalidState);
                errorsFound.add("comma or semicolon expected");
                continue;
            }

            String[] parts = trimmedElement.split("\\s+");
            if (parts.length != 3) {
                errorsFound.add("Error: Invalid transition format '" + trimmedElement + "'");
                continue;
            }

            String symbolArg = parts[0];
            String currentArg = parts[1];
            String nextArg = parts[2];
            String symbol = symbolArg.toLowerCase();
            String currentState = currentArg.toUpperCase();
            String nextState = nextArg.toUpperCase();
            String transitionKey = currentState + "::" + symbol;

            boolean symbolValid = symbols.contains(symbol);
            boolean currentStateValid = states.contains(currentState);
            boolean nextStateValid = states.contains(nextState);
            boolean elementValid = true;

            if (!symbolValid) {
                errorsFound.add("Error: invalid symbol " + symbolArg);
                elementValid = false;
            }
            if (!currentStateValid) {
                errorsFound.add("Error: invalid state " + currentArg);
                elementValid = false;
            }
            if (!nextStateValid) {
                errorsFound.add("Error: invalid state " + nextArg);
                elementValid = false;
            }

            if (currentStateValid && symbolValid) {
                String existingTargetInCommand = transitionsInThisCommand.get(transitionKey);
                String existingTargetOverall = transitions.containsKey(currentState) ?
                        transitions.get(currentState).get(symbol) : null;

                if (existingTargetInCommand != null) {
                    if (!existingTargetInCommand.equals(nextState)) {
                        warningsFound.add("Warning: transition already exists for <" + symbolArg + "," + currentArg + ">");
                    }
                } else if (existingTargetOverall != null) {
                    if (!existingTargetOverall.equals(nextState)) {
                        warningsFound.add("Warning: transition already exists for <" + symbolArg + "," + currentArg + ">");
                    }
                }
            }

            if (elementValid) {
                Map<String, String> transData = new HashMap<>();
                transData.put("symbol", symbol);
                transData.put("currentState", currentState);
                transData.put("nextState", nextState);
                validTransitionsToAdd.add(transData);
                transitionsInThisCommand.put(transitionKey, nextState);
            }
        }

        for (Map<String, String> transData : validTransitionsToAdd) {
            String symbol = transData.get("symbol");
            String currentState = transData.get("currentState");
            String nextState = transData.get("nextState");
            transitions.computeIfAbsent(currentState, k -> new HashMap<>());
            String previousTarget = transitions.get(currentState).put(symbol, nextState);
            if (previousTarget == null || !previousTarget.equals(nextState)) {
                changesMade = true;
            }
        }

        List<String> orderedMessages = new ArrayList<>();

        for (String error : errorsFound) {
            if (error.startsWith("Error: invalid state")) {
                orderedMessages.add(error);
            }
        }

        for (String warning : warningsFound) {
            if (warning.startsWith("Warning: transition already exists")) {
                orderedMessages.add(warning);
            }
        }

        for (String error : errorsFound) {
            if (error.startsWith("Invalid state") && !orderedMessages.contains(error)) {
                orderedMessages.add(error);
            }
        }

        for (String error : errorsFound) {
            if (error.equals("comma or semicolon expected") && !orderedMessages.contains(error)) {
                orderedMessages.add(error);
            }
        }

        for (String error : errorsFound) {
            if (!orderedMessages.contains(error)) {
                orderedMessages.add(error);
            }
        }

        if (!orderedMessages.isEmpty()) {
            return String.join(". ", orderedMessages);
        }

        return "";
    }


private String handlePrintCommand(String arguments) {
        String filename = arguments;
        if (filename.isEmpty()) {

            StringBuilder result = new StringBuilder();
            TreeSet<String> sortedSymbols = new TreeSet<>(symbols);

            TreeSet<String> sortedStates = new TreeSet<>(states);
            TreeSet<String> sortedFinalStates = new TreeSet<>(finalStates);

            result.append("SYMBOLS {"); result.append(String.join(",", sortedSymbols)); result.append("}\n");
            result.append("STATES {"); result.append(String.join(", ", sortedStates)); result.append("}\n");

            if (initialState != null) result.append("INITIAL STATE ").append(initialState).append("\n");
            result.append("FINAL STATES {"); result.append(String.join(", ", sortedFinalStates)); result.append("}\n");
            result.append("TRANSITIONS");

            List<String> transitionStrings = new ArrayList<>();
            List<String> sortedCurrentStates = new ArrayList<>(transitions.keySet()); Collections.sort(sortedCurrentStates);
            for (String state : sortedCurrentStates) {
                Map<String, String> stateTransitions = transitions.get(state);
                List<String> sortedSymbolsForState = new ArrayList<>(stateTransitions.keySet()); Collections.sort(sortedSymbolsForState);
                for (String symbol : sortedSymbolsForState) {

                    transitionStrings.add(symbol + " " + state + " " + stateTransitions.get(symbol));
                }
            }
            if (!transitionStrings.isEmpty()) {
                result.append(" ");
                result.append(String.join(", ", transitionStrings));
            }
            return result.toString();
        } else {

            try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
                TreeSet<String> sortedSymbols = new TreeSet<>(symbols);
                TreeSet<String> sortedStates = new TreeSet<>(states);
                TreeSet<String> sortedFinalStates = new TreeSet<>(finalStates);

                if (!symbols.isEmpty()) { writer.print("SYMBOLS "); writer.print(String.join(" ", sortedSymbols)); writer.println(";"); }
                if (!states.isEmpty()) { writer.print("STATES "); writer.print(String.join(" ", sortedStates)); writer.println(";"); }

                if (initialState != null) writer.println("INITIAL-STATE " + initialState + ";");
                if (!finalStates.isEmpty()) { writer.print("FINAL-STATES "); writer.print(String.join(" ", sortedFinalStates)); writer.println(";"); }

                List<String> transitionStrings = new ArrayList<>();
                List<String> sortedCurrentStates = new ArrayList<>(transitions.keySet()); Collections.sort(sortedCurrentStates);
                for (String state : sortedCurrentStates) {
                    Map<String, String> stateTransitions = transitions.get(state);
                    List<String> sortedSymbolsForState = new ArrayList<>(stateTransitions.keySet()); Collections.sort(sortedSymbolsForState);
                    for (String symbol : sortedSymbolsForState) {
                        transitionStrings.add(symbol + " " + state + " " + stateTransitions.get(symbol));
                    }
                }
                if (!transitionStrings.isEmpty()) {
                    writer.print("TRANSITIONS ");
                    writer.print(String.join(", ", transitionStrings));
                    writer.println(";");
                }
                return "FSM saved to file: " + filename;
            } catch (IOException | SecurityException e) {
                return "ERROR: Failed to write to file: " + e.getMessage();
            }
        }
    }

private String handleCompileCommand(String arguments) {
        String filename = arguments;
        if (filename.isEmpty()) return "ERROR: No filename specified";
        if (filename.contains(" ")) return "ERROR: COMPILE filename cannot contain spaces.";

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(this);
            return "Compile successfull";
        } catch (IOException | SecurityException e) {
            return "ERROR: Failed to compile FSM: " + e.getMessage();
        }
    }

    private String handleClearCommand() {
        symbols.clear();
        states.clear();
        initialState = "null";
        finalStates.clear();
        transitions.clear();
        return "";
    }
private String handleLoadCommand(String arguments) {
        String filename = arguments;
        if (filename.isEmpty()) return "ERROR: No filename specified";
        if (filename.contains(" ")) return "semicolon expected";

        File file = new File(filename);
        if (!file.exists()) return "ERROR: File not found: " + filename;
        if (!file.isFile()) return "ERROR: Not a file: " + filename;
        if (!file.canRead()) return "ERROR: Cannot read file: " + filename;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object loadedObj = in.readObject();
            if (loadedObj instanceof FSM) {
                FSM loaded = (FSM) loadedObj;
                this.symbols = loaded.symbols != null ? new HashSet<>(loaded.symbols) : new HashSet<>();
                this.states = loaded.states != null ? new LinkedHashSet<>(loaded.states) : new LinkedHashSet<>();
                this.initialState = loaded.initialState;
                this.finalStates = loaded.finalStates != null ? new HashSet<>(loaded.finalStates) : new HashSet<>();
                this.transitions = loaded.transitions != null ? new HashMap<>(loaded.transitions) : new HashMap<>();
                return "FSM loaded from binary file: " + filename;
            } else {
                return "ERROR: File is not a valid FSMDesigner binary file: " + filename;
            }
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            StringBuilder commandResults = new StringBuilder();
            String execResult = executeCommandFileInternal(filename, commandResults);
            if (execResult.startsWith("ERROR:")) {
                String combinedResult = commandResults.toString().trim();
                if (!combinedResult.isEmpty()) {
                    return combinedResult + "\n" + execResult;
                } else {
                    return execResult;
                }
            } else {
                String combinedResult = commandResults.toString().trim();
                return "FSM definition loaded from text file: " + filename +
                        (combinedResult.isEmpty() ? "" : "\n" + combinedResult);
            }
        } catch (SecurityException e) {
            return "ERROR: Security error reading file: " + e.getMessage();
        }
    }
 private String handleExecuteCommand(String arguments) {
        return executeInput(arguments);
    }

    private String executeInput(String input) {
        if (initialState == null) {
            return "ERROR: Initial state not defined";
        }

        if (!states.contains(initialState)) {
            return "ERROR: Initial state '" + initialState + "' is not defined in states.";
        }

        String currentState = initialState;
        StringBuilder stateSequence = new StringBuilder(currentState);

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            String symbol = String.valueOf(c).toLowerCase();

            if (!symbols.contains(symbol)) {
                return "ERROR: Invalid symbol '" + c + "'";
            }

            Map<String, String> currentTransitions = transitions.get(currentState);
            if (currentTransitions == null || !currentTransitions.containsKey(symbol)) {
                return stateSequence.toString() + " NO";
            }

            currentState = currentTransitions.get(symbol);
            stateSequence.append(" ").append(currentState);

            if (!states.contains(currentState)) {
                return "ERROR: Transition led to undefined state '" + currentState + "'";
            }
        }

        boolean accepted = finalStates.contains(currentState);
        return stateSequence.toString() + (accepted ? " YES" : " NO");
    }

    private String executeCommandFile(String filename) {
        StringBuilder results = new StringBuilder();
        String finalStatus = executeCommandFileInternal(filename, results);
        if (finalStatus.startsWith("ERROR:") && !results.toString().contains(finalStatus)) {
            results.append(finalStatus).append("\n");
        }
        return results.toString();
    }

    private String executeCommandFileInternal(String filename, StringBuilder results) {
        File file = new File(filename);
        if (!file.exists() || !file.isFile() || !file.canRead()) {
            return "ERROR: Cannot access file: " + filename;
        }

        try (Scanner fileScanner = new Scanner(file)) {
            StringBuilder commandBuilder = new StringBuilder();
            int lineNumber = 0;
            int commandStartLine = 1;

            while (fileScanner.hasNextLine()) {
                lineNumber++;
                String line = fileScanner.nextLine();

                if (line.trim().isEmpty()) continue;
                if (line.trim().startsWith(";")) continue;

                int semicolonPos = line.indexOf(';');
                if (semicolonPos >= 0) {
                    commandBuilder.append(line.substring(0, semicolonPos + 1));
                    String commandToProcess = commandBuilder.toString().trim();

                    if (!commandToProcess.isEmpty()) {
                        if (commandBuilder.length() == line.substring(0, semicolonPos + 1).length()) {
                            commandStartLine = lineNumber;
                        }
                        try {
                            String result = processCommand(commandToProcess);
                            if (result != null && !result.isEmpty()) {
                                results.append(result).append("\n");
                                if (result.equals("TERMINATED BY USER")) {
                                    return "TERMINATED BY USER";
                                }
                            }
                        } catch (Exception e) {
                            results.append("Error at line ").append(commandStartLine)
                                    .append(": Unexpected Exception processing command '")
                                    .append(commandToProcess.split("\\s+")[0])
                                    .append("': ").append(e.getMessage()).append("\n");
                        }
                    }
                    commandBuilder = new StringBuilder();
                    commandStartLine = lineNumber + 1;

                    if (semicolonPos < line.length() - 1) {
                        String remainingLine = line.substring(semicolonPos + 1).trim();
                        if (!remainingLine.isEmpty() && !remainingLine.startsWith(";")) {
                            results.append("Warning: Content ignored after semicolon on line ").append(lineNumber).append(": ").append(remainingLine).append("\n");
                        }
                    }
                } else {
                    commandBuilder.append(line).append("\n");
                    if (commandBuilder.length() == line.length() + 1) {
                        commandStartLine = lineNumber;
                    }
                }
            }

            String finalCommand = commandBuilder.toString().trim();
            if (!finalCommand.isEmpty()) {
                return "Error at line " + commandStartLine + ": Command missing terminator ';' at end of file.";
            }

            return "";
        } catch (FileNotFoundException e) {
            return "ERROR: File not found during processing: " + filename;
        } catch (SecurityException e) {
            return "ERROR: Security error reading file: " + e.getMessage();
        }
    }

     public static void main(String[] args) {
        FSM designer = new FSM();
          if (args.length > 0) {
            String filename = args[0];
            String result = designer.executeCommandFile(filename);
            System.out.println(result.trim());
        } else {
            designer.start(args);
        }
    }

}
