# Unit IV: Inheritance and String Handling

> **Subject:** Object Oriented Programming (Java)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Herbert Schildt — *Java: The Complete Reference*, 13th Ed. (Ch. 8, 16)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./oop-unit-1.md) | [Unit II](https://www.google.com/search?q=./oop-unit-2.md) | [Unit III](https://www.google.com/search?q=./oop-unit-3.md) | **Unit IV (Current)** | [Unit V](https://www.google.com/search?q=./oop-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Exam Focus |
| :--- | :--- | :--- |
| **1. Inheritance & `super`** | `extends`, `super` (constructor & hidden members), Multilevel Hierarchy, Constructor Call Order | Top-down constructor execution trace |
| **2. Polymorphism & Abstraction** | Method Overriding, **Dynamic Method Dispatch**, `abstract` Classes, `final` with Inheritance | Runtime polymorphism Java program |
| **3. `String` Handling** | Immutability, Constructors, `length()`, Extraction, Comparison, Searching, Modifying | `equals()` vs `==`; `compareTo()`; `substring()` |
| **4. `StringBuilder`** | Mutable Strings, `append`, `insert`, `reverse`, `delete`, `String` vs `StringBuilder` vs `StringBuffer` | Performance & mutability comparison |

---

## 1. Inheritance (Chapter 8)

### 1.1 Basics, `super`, Multilevel Hierarchy & Constructor Order
- **`extends`:** `class Sub extends Super { ... }` — Java supports single, multilevel (`A -> B -> C`), and hierarchical inheritance for classes (**no multiple class inheritance**). Private superclass members exist in the subclass object but are **not directly accessible**.
- **Two Uses of `super`:**
  1. `super(args);` — Calls the immediate superclass constructor (**must be the very first statement** in the subclass constructor).
  2. `super.member` — Accesses a superclass field or overridden method hidden by the subclass.
- **Order of Constructor Execution:** In a multilevel hierarchy `A -> B -> C`, constructors always execute **top-down from superclass to subclass** (`A()` $\to$ `B()` $\to$ `C()`).

### 1.2 Method Overriding & Dynamic Method Dispatch
- **Method Overriding:** Subclass defines a method with the **exact same name, parameter list, and compatible return type** as its superclass (`@Override`).
- **Dynamic Method Dispatch (Runtime Polymorphism):** A **superclass reference variable** can refer to a **subclass object** (`Figure f = new Triangle();`). When an overridden method (`f.area()`) is called, Java decides **at runtime** which version to execute based on the **actual object type**, not the reference type!

```java
abstract class Shape {
    abstract double area();           // Abstract method (no body)
}
class Rectangle extends Shape {
    double l, w;
    Rectangle(double l, double w) { this.l = l; this.w = w; }
    @Override double area() { return l * w; }
}
class Circle extends Shape {
    double r;
    Circle(double r) { this.r = r; }
    @Override double area() { return Math.PI * r * r; }
}
// Dynamic Method Dispatch: Shape s = new Circle(5); s.area(); -> calls Circle.area()
```

### 1.3 `abstract` Classes & `final` with Inheritance
- **`abstract` Class:** Cannot be instantiated directly with `new`; may contain both `abstract` (bodyless) and concrete methods. Any concrete subclass **must** implement all inherited abstract methods.
- **`final` with Inheritance:**
  - `final` **method:** **Cannot be overridden** by subclasses.
  - `final` **class:** **Cannot be inherited/extended** (e.g., `java.lang.String` is `final`).

---

## 2. String Handling (Chapter 16)

In Java, `String` objects are **immutable** (once created, their character sequence cannot be modified; any "modification" creates a **new** `String` object).

### 2.1 Constructors, Length & Special Operations
- **Constructors:** `new String()`, `new String(char[])`, `new String(byte[])`, or literal `"Hello"` (stored in the **String Constant Pool**).
- **`length()`:** Returns number of characters (`"Java".length()` $\to$ `4`).
- **Concatenation (`+`) & `valueOf()`:** `+` joins strings and converts primitives/objects (via `toString()`).

### 2.2 Character Extraction, Comparison, Searching & Modifying
- **Extraction:** `s.charAt(i)`, `s.getChars(srcStart, srcEnd, dst, dstStart)`, `s.toCharArray()`.
- **Comparison:**
  - `s1.equals(s2)` (content equality) vs. `s1 == s2` (**reference/address equality** — never use `==` for String content!).
  - `equalsIgnoreCase()`, `startsWith()`, `endsWith()`, `regionMatches()`.
  - `s1.compareTo(s2)`: Lexicographical comparison returning `< 0`, `0`, or `> 0`.
- **Searching:** `s.indexOf(ch/str)` (first match or `-1`), `s.lastIndexOf(ch/str)`.
- **Modifying (returns a new `String`):** `s.substring(start, end)`, `s.concat(t)`, `s.replace(old, new)`, `s.trim()` / `s.strip()`, `s.toLowerCase()`, `s.toUpperCase()`.

### 2.3 `StringBuilder` (Mutable Strings)
Repeatedly modifying a `String` in a loop creates massive garbage objects. **`StringBuilder`** provides a **mutable, resizable** character buffer:
- Key methods: `append()`, `insert()`, `replace()`, `delete()`, `reverse()`, `toString()`.

| Feature | `String` | `StringBuilder` | `StringBuffer` |
| :--- | :--- | :--- | :--- |
| **Mutability** | **Immutable** | **Mutable** | **Mutable** |
| **Thread Safety** | Thread-safe (immutable) | **Not synchronized** (fastest) | **Synchronized** (thread-safe) |
| **Best Use Case** | Constants, keys, fixed text | Loops & single-thread string building | Multi-threaded string building |

---

## 3. University Examination Questions

- **Short (2–4 Marks):** Two uses of `super`; Constructor call order in multilevel inheritance; `final` method vs. `final` class; Why is `String` immutable?; `equals()` vs `==`; `String` vs `StringBuilder`.
- **Long (6–10 Marks):** Explain Method Overriding and Dynamic Method Dispatch using an `abstract` `Shape` hierarchy; Explain String comparison, searching, and modification methods with examples.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Inheritance:** `extends`, `super(args)` (first line), `super.member`. Constructors run **top-down** (`Super -> Sub`).
- **Polymorphism & Abstraction:** Overriding + Superclass ref $\to$ Subclass object = **Dynamic Method Dispatch**. `abstract` class cannot be instantiated; `final` method prevents overriding; `final` class prevents inheritance.
- **Strings:** `String` is **immutable** (pool); use `.equals()` / `.compareTo()`, never `==`. **`StringBuilder`** is mutable & fast (`append, insert, reverse, delete`).

## 2. Important Definitions
- **Dynamic Method Dispatch:** Runtime resolution of an overridden method call based on the actual object type referenced by a superclass variable.
- **Immutable Object:** An object whose internal state cannot change after construction (`String`).

## 3. Key Comparisons
- **Overriding vs. Overloading:** Overriding = runtime polymorphism (same signature in subclass); Overloading = compile-time (different params).
- **`String` vs. `StringBuilder` vs. `StringBuffer`:** See Section 2.3.

## 4. Important Technical Points
- `super()` must be the **first statement** in a constructor (and cannot be combined with `this()`).
- `s.substring(start, end)` includes `start` and **excludes `end`**.

## 5. Frequently Confused Concepts
- **`==` vs. `.equals()` on Strings:** `"abc" == new String("abc")` is **`false`** (different heap/pool addresses), while `.equals()` is **`true`**.

## 6. One-Page Rapid Revision
- **Inheritance:** `extends`; `super()` first line; constructors run **top-down**.
- **Runtime Polymorphism:** `Super ref = new Sub(); ref.overriddenMethod();` (Dynamic Method Dispatch).
- **`abstract`:** No `new`; **`final` method:** no override; **`final` class:** no `extends`.
- **`String`:** Immutable; `length()`, `charAt()`, `equals()`, `compareTo()`, `indexOf()`, `substring(a, b)`, `trim()`.
- **`StringBuilder`:** Mutable, fast, `append/insert/reverse/delete`.
