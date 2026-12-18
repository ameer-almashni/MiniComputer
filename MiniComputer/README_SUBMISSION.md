# MiniComputer - Final Submission

This folder contains the complete final submission for the Object-Oriented Programming course project.

## Contents

- `src/` - complete Java source code, organized by hardware, software, exceptions, and application packages.
- `programs/` - four supplied test programs covering successful execution, memory operations, division by zero, and invalid memory access.
- `docs/UML_class_diagram.png` - domain class model.
- `docs/UML_exceptions.png` - checked-exception hierarchy.
- `docs/UML_application_diagram.png` - Main and Demo application classes.
- `docs/FINAL_UML_DIAGRAM_SET.pdf` - all UML views in one printable document.
- `FINAL_PROJECT_REPORT.pdf` - final report covering design, OOP principles, execution, tests, and operation.
- `DEMONSTRATION_GUIDE.md` - concise sequence for the live final demonstration.
- `TEST_RESULTS.md` - validated test cases and expected results.

## Run on Windows

Prerequisite: JDK 11 or newer must be available on the command line.

```bat
build.bat
java -cp out com.minicomputer.app.Main
java -cp out com.minicomputer.app.Demo
```

## Run on Linux or macOS

```sh
chmod +x build.sh
./build.sh
java -cp out com.minicomputer.app.Main
java -cp out com.minicomputer.app.Demo
```

## Interactive program loading

1. Start `Main` and choose option `1` to power on the computer.
2. Choose option `23`.
3. Enter a file such as `programs/calculator.txt`.

The memory model is documented in the final report and original README. Program addresses for `STORE` and `LOADM` are logical addresses in the allocated program block's data area.
