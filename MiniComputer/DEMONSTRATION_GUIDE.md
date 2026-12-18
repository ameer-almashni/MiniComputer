# Final Demonstration Guide

## Recommended 8-10 minute sequence

1. Run `java -cp out com.minicomputer.app.Demo`.
2. Explain the Phase 1 output: Computer owns CPU, RAM, and Storage; power state and invalid allocations are validated.
3. Explain the Phase 2 output: `Storage` is abstract, HDD and SSD override the same operations with different timing, and peripherals share the `Connectable` interface.
4. Point out that CPU, RAM, and Storage replacement is rejected while power is on and accepted after shutdown.
5. Explain the Phase 3 output: `Computer.runProgram` allocates RAM, loads instructions, asks CPU to execute, and releases RAM in `finally`.
6. Highlight ACC and PC and describe the Fetch-Decode-Execute cycle.
7. Show successful Calculator output `25` and the MemoryOps outputs `25` and `42`.
8. Show at least three error cases: powered-off execution, division by zero, invalid memory address, insufficient memory, unsupported instruction, or missing HALT.
9. Show the recovery Calculator run after failures.
10. Open `docs/FINAL_UML_DIAGRAM_SET.pdf` and explain composition, inheritance, interface realization, and the exception hierarchy.

## Questions to be ready for

- Why is `Storage` abstract? It shares capacity/file bookkeeping while each storage type implements distinct access timing.
- Why does `Computer` store peripherals as `Connectable`? It lets the computer manage different device classes through one shared capability.
- Why does `Instruction` not execute itself? CPU owns the program counter and the execution cycle, keeping responsibilities separate.
- How is RAM released after an error? `Computer.runProgram` releases the allocated block in a `finally` clause.
- Why are upgrades allowed only when powered off? This is a business rule enforced by `Computer.requireOff` and `HardwareException`.
