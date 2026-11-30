# Unit V: Packages, Interfaces & Exception Handling

> **Subject:** Object Oriented Programming (Java)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Herbert Schildt — *Java: The Complete Reference*, 13th Ed. (Ch. 9, 10)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./oop-unit-1.md) | [Unit II](https://www.google.com/search?q=./oop-unit-2.md) | [Unit III](https://www.google.com/search?q=./oop-unit-3.md) | [Unit IV](https://www.google.com/search?q=./oop-unit-4.md) | **Unit V (Current)**

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Exam Focus |
| :--- | :--- | :--- |
| **1. Packages** | Defining Packages (`package`), Directory Hierarchy & CLASSPATH, `import` & `static import` | Package structure & cross-package access |
| **2. Interfaces** | `interface`, `implements`, Interface Variables, Extending Interfaces, `default` & `static` Methods, Multiple Inheritance Issues | Diamond resolution rules (`InterfaceName.super.m()`) |
| **3. Exception Handling** | `Throwable` Hierarchy, Checked vs. Unchecked, `try/catch`, Multiple `catch`, `throw`, `throws`, `finally`, Custom Exceptions | Order of `catch` blocks; custom `Exception` subclass |
| **4. Additional Features** | Chained Exceptions, `try-with-resources` (`AutoCloseable`), Multi-catch (`A \| B`) | Resource auto-closing syntax |

---

## 1. Packages (Chapter 9)

A **Package** is a namespace that organizes related classes and interfaces into logical groups, preventing naming collisions and controlling access visibility.
- **Defining a Package:** Place `package pkgName;` (e.g., `package com.msrit.aiml;`) as the **very first statement** in the `.java` file. The file must reside in a matching directory (`com/msrit/aiml/`).
- **Importing Packages:**
  - Specific class: `import java.util.Scanner;`
  - Entire package: `import java.util.*;` (does *not* import subpackages).
  - **Static Import:** `import static java.lang.Math.PI;` lets you use `PI` directly without `Math.`.
  - *(Note: `java.lang` is imported **automatically** in every Java program.)*

---

## 2. Interfaces (Chapter 9)

An **Interface** defines a pure behavioral contract ("what a class must do, not how"). A class can `implement` **multiple** interfaces (`class SmartPhone implements Camera, GPS`).

- **Variables in Interfaces:** All fields declared in an interface are implicitly **`public static final`** (constants—must be initialized).
- **Abstract Methods:** Implicitly **`public abstract`** (unless marked `default`, `static`, or `private`).
- **Extending Interfaces:** An interface can inherit from one or more interfaces using **`extends`** (`interface B extends A1, A2`).
- **Default Interface Methods (JDK 8+):** Marked with **`default`**, providing a concrete fallback implementation so new methods can be added to existing interfaces without breaking legacy implementing classes.
- **`static` Methods in an Interface (JDK 8+):** Belong strictly to the interface itself (`MyInterface.helper()`), **not inherited** by implementing classes.

### Multiple Inheritance Issues (Diamond Problem Resolution)
If a class `C` implements two interfaces `A` and `B` that both define a `default` method `show()`:
1. **Rule 1 (Class Wins):** If `C` (or its superclass) defines `show()`, the class implementation wins.
2. **Rule 2 (More Specific Interface Wins):** If `B extends A` and overrides `show()`, `B.show()` wins.
3. **Rule 3 (Explicit Disambiguation):** Otherwise, `C` **must** override `show()` and explicitly choose via **`A.super.show();`** (or `B.super.show();`), else a compile error occurs.

```java
interface A { default void greet() { System.out.println("Hello from A"); } }
interface B { default void greet() { System.out.println("Hello from B"); } }

class Demo implements A, B {
    @Override
    public void greet() {
        A.super.greet();   // Explicitly resolves diamond ambiguity
    }
}
```

---

## 3. Exception Handling (Chapter 10)

An **Exception** is an abnormal runtime condition that disrupts normal program flow.

### 3.1 Exception Hierarchy (`java.lang.Throwable`)
```text
                         Throwable
                        /         \
                     Error       Exception
                 (JVM/Fatal)     /        \
                          Checked        RuntimeException (Unchecked)
                      (IOException,      (ArithmeticException,
                       SQLException)      NullPointerException,
                                          ArrayIndexOutOfBoundsException)
```
- **Checked Exceptions:** Checked at **compile time**; must be caught (`try-catch`) or declared (`throws`).
- **Unchecked Exceptions (`RuntimeException` & `Error`):** Not checked at compile time (usually logic/bugs).
- **Uncaught Exceptions:** Halt the current thread and print a **stack trace** via the JVM's default handler.

### 3.2 `try`, `catch`, Multiple `catch`, `throw`, `throws` & `finally`
- **`try { ... } catch (ExType e) { ... }`:** Encloses risky code and handles matching exceptions.
- **Multiple `catch` Clauses:** Order matters—**always place subclass exceptions BEFORE superclass exceptions** (e.g., `ArithmeticException` before `Exception`), or compilation fails with *"unreachable catch block"*.
- **`throw`:** Explicitly throws a single exception object (`throw new IllegalArgumentException("Invalid age");`).
- **`throws`:** Declares in a method signature that the method *may* propagate checked exception(s) to its caller (`void read() throws IOException`).
- **`finally { ... }`:** Always executes whether an exception occurred or not (used for cleanup).

### 3.3 Creating Custom Exception Subclasses
Extend `Exception` (for a checked exception) or `RuntimeException` (for unchecked):
```java
class InvalidAgeException extends Exception {
    InvalidAgeException(String msg) { super(msg); }
}

public class VoterCheck {
    static void check(int age) throws InvalidAgeException {
        if (age < 18) throw new InvalidAgeException("Age must be >= 18");
    }
    public static void main(String[] args) {
        try { check(16); }
        catch (InvalidAgeException e) { System.out.println("Caught: " + e.getMessage()); }
        finally { System.out.println("Verification complete."); }
    }
}
```

### 3.4 Three Additional Exception Features (JDK 7+)
1. **Multi-Catch (`catch (IOException | SQLException e)`):** Handles multiple unrelated exceptions in one `catch` block (`e` is implicitly `final`).
2. **`try-with-resources`:** Automatically closes any resource implementing `AutoCloseable` (like `Scanner`, `FileReader`) when the `try` block exits:
   `try (Scanner sc = new Scanner(System.in)) { ... }`
3. **Chained Exceptions:** Associates a root-cause exception with a higher-level exception via `initCause()` / `getCause()` or constructor `new MyException("msg", cause)`.

---

## 4. University Examination Questions

- **Short (2–4 Marks):** What is a package and CLASSPATH?; Interface vs. Abstract Class; Why are interface variables `public static final`?; Checked vs. Unchecked exceptions; `throw` vs. `throws`; Role of `finally`.
- **Long (6–10 Marks):** Explain Default and Static methods in interfaces and how Java resolves Multiple Inheritance conflicts; Explain the `Throwable` hierarchy, `try-catch-finally`, and create a Custom Exception subclass; Explain `try-with-resources`, multi-catch, and chained exceptions.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Packages:** `package` (first line) + `import` (`static import` for static members).
- **Interfaces:** `interface` + `implements`; variables = `public static final`; supports `extends`, **`default`** methods, and **`static`** methods (not inherited). Multiple inheritance conflict resolved via **Class wins > Specific interface > `InterfaceName.super.method()`**.
- **Exceptions:** `Throwable` $\to$ `Error` + `Exception` (**Checked** vs **Unchecked `RuntimeException`**). `try`, ordered `catch` (subclass first!), `throw` (raise), `throws` (declare), `finally` (always runs). Extras: **Multi-catch (`|`)**, **`try-with-resources`**, **Chained exceptions**.

## 2. Important Definitions
- **Package:** Hierarchical namespace grouping related classes and interfaces.
- **Default Method:** Concrete method inside an interface (prefixed `default`) providing backward-compatible behavior.
- **Checked Exception:** Compile-time enforced `Exception` (non-`RuntimeException`) that must be caught or declared with `throws`.

## 3. Key Comparisons
| Feature | `abstract` Class | `interface` |
| :--- | :--- | :--- |
| **Inheritance** | Single (`extends` 1 class) | Multiple (`implements` many) |
| **Variables** | Any (instance, static, non-final) | **`public static final` only** |
| **Constructors** | Yes | **No** |

| Keyword | `throw` | `throws` |
| :--- | :--- | :--- |
| **Location** | Inside method body | In method **signature** |
| **Purpose** | Actually throws 1 exception object | Declares exception types caller must handle |

## 4. Important Technical Points
- Always order `catch` blocks from **most specific (subclass) to most general (superclass)**.
- `finally` executes even if `try` or `catch` has a `return` statement.

## 5. Frequently Confused Concepts
- **`final` vs. `finally`:** `final` = modifier (constant/no override/no extend); `finally` = exception cleanup block.
- **Interface `default` vs. `static`:** `default` methods are inherited by implementing classes; `static` interface methods are **not** inherited.

## 6. One-Page Rapid Revision
- **Packages:** `package p;` (1st line); `import p.*;`; `java.lang` auto-imported.
- **Interfaces:** Fields = `public static final`; `default` (inherited) & `static` (not inherited). Diamond fix: `A.super.m()`.
- **Exceptions:** `Throwable` $\to$ `Error` / `Exception` (Checked) / `RuntimeException` (Unchecked).
- **Blocks:** `try` $\to$ `catch (Sub)` $\to$ `catch (Super)` $\to$ `finally`. `throw obj;` vs `throws ExType`.
- **JDK 7+ Extras:** `catch (A | B e)`, `try (Resource r = ...)`, Chained (`getCause()`).
