# FSM Designer

FSM Designer is a command-line Java program for creating, saving, loading, and testing deterministic finite state machines. It supports both interactive use and batch execution from a text file.

## Requirements

- Java 9 or newer

The project is a single Java source file and does not require Maven, Gradle, or external dependencies.

## Project Structure

```text
.
|-- FSM.java       # Main application source code
|-- TextFile.txt   # Example command file
`-- README.md
```

## Build

Compile the program with `javac`:

```sh
javac FSM.java
```

This creates `FSM.class`, which is ignored by Git.

## Run

Start interactive mode:

```sh
java FSM
```

Run commands from a file:

```sh
java FSM TextFile.txt
```

## Command Format

Every command must end with a semicolon:

```text
COMMAND arguments;
```

Blank lines are ignored. Lines that start with `;` are treated as comments.

## Commands

| Command | Description |
| --- | --- |
| `SYMBOLS [symbols]` | Adds symbols or lists existing symbols when no arguments are provided. Symbols must be single letters or digits. |
| `STATES [states]` | Adds states or lists existing states when no arguments are provided. State names must be alphanumeric. |
| `INITIAL-STATE <state>` | Sets the initial state. If the state was not declared before, it is added with a warning. |
| `FINAL-STATES <states>` | Adds one or more final states. Missing states are added with a warning. |
| `TRANSITIONS <symbol> <from> <to>[, ...]` | Adds transitions. Multiple transitions can be separated with commas. |
| `EXECUTE <input>` | Runs an input string through the current FSM and reports the visited states plus `YES` or `NO`. |
| `PRINT [filename]` | Prints the current FSM, or saves it as text commands when a filename is provided. |
| `COMPILE <filename>` | Saves the current FSM as a serialized binary file. |
| `LOAD <filename>` | Loads an FSM from a binary file, or falls back to loading text commands from the file. |
| `CLEAR` | Clears the current FSM definition. |
| `LOG [filename]` | Starts logging to a file. Running `LOG;` with no filename stops logging. |
| `EXIT` | Exits interactive mode. |

## Example

`TextFile.txt` contains:

```text
SYMBOLS 0 1;
STATES q0 q1 q2;
INITIAL-STATE q0;
FINAL-STATES q2;
TRANSITIONS 0 q0 q1, 1 q1 q2;
EXECUTE 01;
```

After compiling, run:

```sh
java FSM TextFile.txt
```

Expected result:

```text
Q0 Q1 Q2 YES
```

## Saving and Loading

Save a readable FSM definition:

```text
PRINT machine.txt;
```

Load it later:

```text
LOAD machine.txt;
```

Save a serialized binary version:

```text
COMPILE machine.fsm;
```

Load the binary version:

```text
LOAD machine.fsm;
```

Binary files are Java serialized objects, so they are intended for this program and may not be compatible after incompatible source changes.

## Development Notes

- `FSM.java` contains the full application, including command parsing, FSM storage, execution, logging, text loading, and binary serialization.
- Generated `.class`, `.log`, archive, and crash log files are ignored by `.gitignore`.
- There are no automated tests in this repository yet.
