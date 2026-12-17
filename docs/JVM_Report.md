# JVM Report

## 1. Class Loader

The class loader is the part of the JVM that finds `.class` files and loads them into memory when a program first needs them. Loading happens in three phases:

1. **Loading:** the bytecode is read and a class object is created.
2. **Linking:** the bytecode is verified for safety, memory for static fields is allocated with default values and symbolic references are resolved to real ones.
3. **Initialization:** static variables get their assigned values and `static` blocks run.

Java uses three built-in loaders:

- **Bootstrap loader:** loads core classes such as `java.lang.String`.
- **Platform loader:** loads the remaining standard platform modules.
- **Application loader:** loads classes from the classpath, which is where the MediTrack classes come from.

They follow **parent delegation**: a loader first asks its parent to load a class and only tries itself if the parent can't. 
This stops application code from replacing core classes like `String`.

In this project, the `static` blocks planned for configuration and counters run during the initialization phase, the first time their class is used.

## 2. Runtime Data Areas

When the JVM runs, it divides memory into areas:

- **Heap:** stores all objects, such as `Patient`, `Doctor` and `Appointment` instances. 
It is shared by all threads and is cleaned by the garbage collector.
- **Stack:** each thread has its own stack. Every method call adds a frame holding local variables, and the frame is removed when the method returns.
- **Method Area:** holds class-level data: metadata, method code, static variables and constants. Since Java 8 it is implemented as Metaspace, which uses native memory instead of the heap.
- **PC Register:** each thread has a program counter that records which bytecode instruction it is executing next.
- **Native Method Stack:** used when Java calls native code written in C or C++.

## 3. Execution Engine

The execution engine runs the bytecode. It has three main parts:

- **Interpreter:** reads and executes bytecode one instruction at a time.
- **JIT compiler:** compiles frequently used code into native machine code.
- **Garbage collector:** frees heap memory used by objects that nothing refers to anymore.

## 4. JIT Compiler vs Interpreter

| | Interpreter | JIT compiler |
|---|---|---|
| How it works | Executes bytecode instruction by instruction | Compiles hot methods to native code |
| Startup | Fast, no compile wait | Slower, needs time to profile and compile |
| Peak speed | Slower | Much faster once code is compiled |
| Best for | Code that runs once | Code in loops or called repeatedly |

The JVM starts by interpreting. It counts how often methods and loops run, and when something becomes "hot" the JIT compiles it. HotSpot uses tiered compilation: a quick compiler (C1) first, then an optimizing compiler (C2) for the hottest code. The result is fast startup and high speed for long-running work.

## 5. Write Once, Run Anywhere

`javac` compiles Java source into **bytecode**, which is not tied to any operating system or CPU. Each platform has its own JVM that turns the same bytecode into native instructions. So the same `.class` files built on Windows can run on Linux or macOS, as long as a JVM is installed there. The portability comes from the JVM, not from changing the program.

## 6. Bytecode of this project

Command used:

```
javap -c -cp out\cli com.airtribe.meditrack.Main
```
![javap output](images/cli_java.png)
