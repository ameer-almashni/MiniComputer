# Test Results

## Build validation

The project was compiled successfully with JDK 21 using `javac --release 11`, which verifies the documented JDK 11+ compatibility target.

## Console program-file tests

| Input file | Scenario | Observed result |
|---|---|---|
| `programs/calculator.txt` | Required example program | Prints `Output: 25`, completes, and releases RAM. |
| `programs/memory_ops.txt` | Extended memory operations | Prints `Output: 25` then `Output: 42`, completes, and releases RAM. |
| `programs/division_error.txt` | Division by zero | Reports a `DivisionByZeroException` at PC 1 and releases RAM. |
| `programs/bad_address.txt` | Illegal program data address | Reports `InvalidMemoryAddressException` and releases RAM. |

## Automated demonstration tests

`com.minicomputer.app.Demo` completed successfully and demonstrated:

- memory access rejection while the computer is off;
- RAM capacity validation and constructor validation;
- HDD and SSD polymorphic read/write behavior;
- refusal to upgrade internal hardware while powered on;
- peripheral connection, operation, duplicate prevention, and disconnection;
- successful program execution and CPU register updates;
- powered-off program execution, insufficient memory, invalid address, invalid opcode, division by zero, and missing HALT failures;
- successful program execution after prior failures.
