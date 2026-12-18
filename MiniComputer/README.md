# MiniComputer – An Object-Oriented Computer System Simulator (Java)

Palestine Polytechnic University – OOP Course Project (Fall 2026). Phases 1, 2 and 3 are integrated in one code base.

## How to run (JDK 11+)
```bash
./build.sh                       # compiles to ./out
java -cp out com.minicomputer.app.Main   # interactive console menu
java -cp out com.minicomputer.app.Demo   # automated demo of all phases (menu option 25 does the same)
```
Programs can also be loaded from text files: menu option 23, e.g. `programs/calculator.txt`.

## Package structure
| Package | Contents |
|---|---|
| `com.minicomputer.hardware` | `Computer`, `CPU`, `ALU`, `RAM`, `Storage` (abstract), `HDD`, `SSD`, `Connectable` (interface), `PeripheralDevice` (abstract), `Printer`, `Keyboard`, `Monitor`, `ExternalDrive` |
| `com.minicomputer.software` | `Program`, `Instruction`, `OpCode` |
| `com.minicomputer.exceptions` | `ComputerException` + 7 specialized exceptions |
| `com.minicomputer.app` | `Main` (console menu), `Demo` (automated demonstration) |

UML: `docs/UML_class_diagram.png` (classes, interfaces, inheritance, composition) and `docs/UML_exceptions.png`.

## Simplified models (documented decisions)
* **RAM** is measured in *words* (1 word = 1 cell, addresses `0..capacity-1`). A cell holds an `Instruction` or a number. Memory is allocated as a contiguous block (first-fit). Reading/writing an unallocated cell raises `InvalidMemoryAddressException`. RAM is volatile – shutting down clears it.
* **Storage** is measured in MB. Files are `name -> size`. Time is *simulated*: HDD = seek/rotational latency + 100–120 MB/s; SSD = 0.1 ms latency + 500–550 MB/s.
* **Program memory layout**: when a program runs, a block of `requiredMemory` words is allocated. Instructions occupy logical addresses `0..n-1`; `STORE`/`LOADM` addresses are logical (relative to the block) and must lie in `[n, requiredMemory)` – a program cannot overwrite its own code or touch memory outside its block.
* **Instruction set**: `LOAD, ADD, SUB, DIV, STORE, PRINT, HALT` (required) + `MUL, LOADM` (extensions).
* **Rules**: RAM/storage operations and program execution need the computer to be ON; replacing CPU/RAM/storage is only allowed when it is OFF (`HardwareException` otherwise).

## OOP design explanation
* **Encapsulation** – all fields are `private`; objects expose small public methods and validate input (constructors throw `IllegalArgumentException` for negative/zero capacities; `RAM.allocate` rejects invalid sizes; no class touches another's private state).
* **Composition (Has-a)** – `Computer` has a `CPU`, `RAM`, `Storage` and a list of `Connectable`; `CPU` has an `ALU`; `Program` has `Instruction`s.
* **Inheritance & abstract classes** – `Storage` is abstract (shared state/bookkeeping + abstract `read`, `write`, `getType`); `HDD` and `SSD` specialize it with different timing. `PeripheralDevice` is an abstract base for all peripherals.
* **Interfaces** – `Connectable` describes any pluggable device; `PeripheralDevice` implements it and `Printer`, `Keyboard`, `Monitor`, `ExternalDrive` extend it.
* **Polymorphism** – `Computer` only knows `Storage` and `Connectable`. `storage.write(...)` behaves differently for HDD/SSD, and `operateAllDevices()` calls `operate()` on every device with a different result for each type.
* **Object collaboration** – `Computer.runProgram` verifies power → allocates RAM → loads instructions → asks the `CPU` to execute → releases RAM in a `finally` block. The CPU runs Fetch → Decode → Execute → advance PC until `HALT`, delegating arithmetic to the `ALU`. Instructions are plain data; only the CPU controls execution.
* **Exception handling** – `ComputerException` (checked) is the base of `ComputerPoweredOffException`, `InsufficientMemoryException`, `InvalidMemoryAddressException`, `InvalidInstructionException`, `StorageFullException`, `HardwareException`, `DivisionByZeroException`. They are thrown with `throw`, declared with `throws`, propagated (`ALU → CPU → Computer → Main`), caught per type, and `finally` guarantees memory release. After any error the menu loop continues, so the user can run another program.

## Test programs (`programs/` and `Demo`)
1. `calculator.txt` – the example from the project description → prints `25`.
2. `memory_ops.txt` – STORE / LOADM / MUL / DIV → prints `25`, `42`.
3. `division_error.txt` – division by zero → `DivisionByZeroException`, memory still released.
4. `bad_address.txt` – STORE to an address outside the data area → `InvalidMemoryAddressException`.

`Demo` also shows: running while OFF, insufficient memory, unsupported instruction (`JUMP`), program without `HALT`, and a successful run right after the failures (recovery).

## Suggested team split / what to be ready to explain
Every member must be able to explain the whole flow in `Computer.runProgram` and `CPU.execute`, why `Storage` is abstract, and why upgrades require power-off.
