# Unit I: Overview of Java, Data Types, Variables & Arrays

> **Subject:** Object Oriented Programming (Java)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Herbert Schildt — *Java: The Complete Reference*, 13th Ed. (Ch. 1, 2, 3)  
> **Navigation:** **Unit I (Current)** | [Unit II](https://www.google.com/search?q=./oop-unit-2.md) | [Unit III](https://www.google.com/search?q=./oop-unit-3.md) | [Unit IV](https://www.google.com/search?q=./oop-unit-4.md) | [Unit V](https://www.google.com/search?q=./oop-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Exam Focus |
| :--- | :--- | :--- |
| **1. Overview of Java** | Bytecode & JVM, OOP Principles, First & Second Programs, `if` & `for` Control Statements | Compile/Run flow (`javac` $\to$ `java`); 3 pillars of OOP |
| **2. Primitive Data Types** | Strongly Typed Language, `byte/short/int/long`, `float/double`, `char` (Unicode), `boolean`, Literals | Bit widths, ranges, literal suffixes (`L`, `f`, `0b`, `_`) |
| **3. Variables & Type Casting** | Scope/Lifetime, Widening Conversion, Narrowing Casting, Automatic Type Promotion in Expressions | Tracing `byte`/`short`/`char` promotion to `int` |
| **4. Arrays & `var`** | 1D Arrays, Multidimensional & Jagged Arrays, Local Variable Type Inference (`var`) | `int[] a` vs `int a[]`; `var` restrictions |

---

## 1. An Overview of Java (Chapters 1 & 2)

### 1.1 Java's Magic: The Bytecode
Unlike C/C++ which compile directly to platform-specific machine code, the Java compiler (`javac`) translates `.java` source code into a highly optimized, platform-independent intermediate instruction set called **Bytecode** (`.class` file).
- **JVM (Java Virtual Machine):** An abstract computing machine that interprets/executes Bytecode on any OS/CPU, achieving **"Write Once, Run Anywhere" (WORA)**.
- **JIT (Just-In-Time) Compiler:** Part of the JVM that compiles hot Bytecode paths into native machine code at runtime for near-native speed.

```text
  Hello.java  --[javac compiler]-->  Hello.class (Bytecode)  --[JVM / JIT]-->  Native Execution (Win/Linux/Mac)
```

### 1.2 Object-Oriented Programming (Three Core Principles)
1. **Encapsulation:** Binding data (fields) and code (methods) together inside a `class` while hiding internal state (`private`) behind a controlled public interface.
2. **Inheritance:** Mechanism by which one class (`subclass`) acquires properties and behaviors of another (`superclass`), supporting hierarchical classification and code reuse.
3. **Polymorphism:** *"One interface, multiple methods"*—allowing the same method name or reference type to perform different actions based on the runtime object or parameter types.

### 1.3 First Programs & Two Control Statements
```java
public class FirstProgram {
    public static void main(String[] args) {
        int x = 10, y = 20;
        if (x < y) System.out.println("x is less than y");

        for (int i = 0; i < 3; i++) {
            System.out.println("Count: " + i);
        }
    }
}
```
- `public`: Accessible to the JVM from outside the class.
- `static`: JVM calls `main()` without instantiating `FirstProgram`.
- `String[] args`: Command-line arguments array.

---

## 2. Data Types, Variables, and Arrays (Chapter 3)

### 2.1 Java Is a Strongly Typed Language
Every variable and expression has a strictly checked type at compile time; incompatible assignments require explicit casting.

### 2.2 The 8 Primitive Data Types

| Category | Type | Size | Range / Values | Default (Field) |
| :--- | :--- | :---: | :--- | :---: |
| **Integer** | `byte` | 8 bits | $-128$ to $+127$ | `0` |
| **Integer** | `short` | 16 bits | $-32{,}768$ to $+32{,}767$ | `0` |
| **Integer** | `int` | 32 bits | $-2^{31}$ to $2^{31}-1$ ($\approx \pm 2.14 \times 10^9$) | `0` |
| **Integer** | `long` | 64 bits | $-2^{63}$ to $2^{63}-1$ | `0L` |
| **Floating** | `float` | 32 bits | IEEE 754 single precision (~6–7 decimal digits) | `0.0f` |
| **Floating** | `double` | 64 bits | IEEE 754 double precision (~15 decimal digits) | `0.0d` |
| **Character** | `char` | 16 bits | **Unsigned Unicode** (`0` to `65,535`, `\u0000`–`\uffff`) | `\u0000` |
| **Boolean** | `boolean` | 1 bit (logical) | Strictly `true` or `false` (cannot cast to/from `int`!) | `false` |

### 2.3 Literals & Variables
- **Integer Literals:** Decimal (`42`), Hex (`0x2A`), Octal (`052`), Binary (`0b101010`), Long suffix (`42L`), Underscores for readability (`1_000_000`).
- **Floating Literals:** Default is `double`; append `f`/`F` for `float` (`3.14f`).
- **Variables:** Declared as `type name = value;` (supports **dynamic initialization**, e.g., `double c = Math.sqrt(a*a + b*b);`). Variables live only within their enclosing `{ ... }` **block scope**.

### 2.4 Type Conversion, Casting & Automatic Type Promotion
1. **Widening (Automatic) Conversion:** Destination type is larger than source type and types are compatible (`byte` $\to$ `short` $\to$ `int` $\to$ `long` $\to$ `float` $\to$ `double`). Safe, no cast needed.
2. **Narrowing (Explicit) Casting:** Assigning a larger type to a smaller type requires `(target-type) value` (e.g., `int x = (int) 3.99;` $\to$ truncates to `3`; casting `int` to `byte` reduces modulo 256).
3. **Automatic Type Promotion in Expressions:**
   - Inside any arithmetic expression, all `byte`, `short`, and `char` operands are **automatically promoted to `int`**!
   - *Classic Exam Trap:* `byte b = 50; b = b * 2;` **fails to compile** because `b * 2` produces an `int`, which cannot fit back into `byte` without `b = (byte)(b * 2);`.
   - If one operand is `long`, `float`, or `double`, the entire expression promotes to that largest type.

### 2.5 Arrays & Local Variable Type Inference (`var`)
- **1D Array:** `int[] nums = new int[5];` or initialized `int[] nums = {10, 20, 30};` (`nums.length` gives size).
- **2D / Jagged Arrays:** Java implements 2D arrays as **arrays of arrays**, allowing uneven row lengths:
  ```java
  int[][] jagged = new int[3][];
  jagged[0] = new int[2];
  jagged[1] = new int[4];
  ```
- **Local Variable Type Inference (`var` — JDK 10+):** Lets the compiler infer the type of a **local variable** from its initializer:
  ```java
  var avg = 10.5;          // Inferred as double
  var list = new int[5];   // Inferred as int[] (NO brackets on var!)
  ```
  - **Restrictions on `var`:** Must have an initializer (`var x;` is invalid); cannot be initialized to `null`; cannot be used for class fields, method parameters, or return types.

---

## 3. University Examination Questions

- **Short (2–4 Marks):** Explain Bytecode & JVM; List the 8 primitive types with sizes; Why is `boolean` incompatible with `int`?; What is automatic type promotion?; List three restrictions on `var`.
- **Long (6–10 Marks):** Explain the 3 OOP principles with Java examples; Explain Widening, Narrowing Casting, and Type Promotion rules with code traps; Write a Java program using jagged 2D arrays.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Java Overview:** `javac` compiles `.java` $\to$ `.class` **Bytecode**; **JVM** (+ JIT) runs it anywhere. OOP = Encapsulation, Inheritance, Polymorphism.
- **Primitives (8):** `byte(1B), short(2B), int(4B), long(8B), float(4B), double(8B), char(2B Unicode), boolean(true/false)`.
- **Conversions:** Widening is automatic; Narrowing requires `(type)`. Expressions promote `byte/short/char` $\to$ `int`.
- **Arrays & `var`:** Heap-allocated via `new`, `.length` field, jagged 2D supported. `var` infers local variable types from initializers.

## 2. Important Definitions
- **Bytecode:** Platform-independent intermediate code executed by the JVM.
- **Type Casting:** Explicit conversion of a value from one compatible type to a narrower type.
- **Type Inference (`var`):** Compiler determination of a local variable's static type from its initializer.

## 3. Key Rules & Gotchas
- `byte b = 10; b = b + 1;` $\to$ **Compile Error** (`b + 1` is `int`).
- `char` in Java is **16-bit unsigned Unicode** (not 8-bit ASCII).
- `var` is **only** for initialized local variables.

## 4. Important Diagrams
```text
Widening: byte -> short -> int -> long -> float -> double  (and char -> int)
```

## 5. Comparison Tables
- **Widening vs. Narrowing:** Widening = implicit, lossless (mostly); Narrowing = explicit cast `(T)`, may truncate/overflow.

## 6. Important Technical Points
- `String[] args` and `String args[]` are both valid, but `String[] args` is preferred.
- Array indices are bounds-checked at runtime (`ArrayIndexOutOfBoundsException`).

## 7. Frequently Confused Concepts
- **`var` vs. Dynamic Typing:** `var` is still **statically typed**—once inferred as `int`, you cannot reassign a `String` to it!

## 8. Important University Examination Questions
- **Short:** JVM/Bytecode; 8 primitives; Type promotion; `var` rules.
- **Long:** OOP pillars; Casting & promotion; Jagged arrays in Java.

## 9. One-Page Rapid Revision
- **Flow:** `.java` $\xrightarrow{\text{javac}}$ `.class` (Bytecode) $\xrightarrow{\text{JVM}}$ Execution.
- **Types:** `byte(8), short(16), int(32), long(64), float(32), double(64), char(16 Unicode), boolean(t/f)`.
- **Promotion:** `byte/short/char` $\to$ `int` in expressions. Narrowing needs `(type)`.
- **Arrays:** `int[][] a = new int[3][];` (jagged). **`var`:** local + initialized only.
