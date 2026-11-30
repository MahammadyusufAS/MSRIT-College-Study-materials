# Unit III: Classes, Methods, Access Control & `Object` Class

> **Subject:** Object Oriented Programming (Java)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Herbert Schildt — *Java: The Complete Reference*, 13th Ed. (Ch. 6, 7)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./oop-unit-1.md) | [Unit II](https://www.google.com/search?q=./oop-unit-2.md) | **Unit III (Current)** | [Unit IV](https://www.google.com/search?q=./oop-unit-4.md) | [Unit V](https://www.google.com/search?q=./oop-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Exam Focus |
| :--- | :--- | :--- |
| **1. Class Fundamentals** | Class/Object declaration (`new`), Methods, Constructors, `this`, Garbage Collection | Box/Student class; reference vs object in heap |
| **2. Overloading & Parameters** | Method/Constructor Overloading, Objects as Params, Argument Passing, Returning Objects, Recursion | Call-by-Value (primitives vs references) |
| **3. Modifiers & `Object`** | Access Control (`public/private/protected/default`), `static`, `final`, `java.lang.Object` | Access matrix; `static` block; `equals`/`toString` |

---

## 1. Introducing Classes (Chapter 6)

- **Class:** Logical blueprint/template defining **instance variables (state)** and **methods (behavior)**.
- **Declaring Objects:**
  `Box b1 = new Box();` — `b1` is a **reference variable** on the stack pointing to the actual `Box` **object** allocated on the **Heap** by `new`. Assigning `Box b2 = b1;` copies the *reference*, so both point to the **same** object.
- **Constructors:** Special methods with the **exact same name as the class** and **no return type** (not even `void`), called automatically by `new` to initialize an object. If you define *any* constructor, Java stops generating the default no-arg constructor.
- **`this` Keyword:** Refers to the **current invoking object**—used to resolve name collisions between instance variables and parameters (`this.width = width;`) or call another constructor (`this(1, 2, 3);`).
- **Garbage Collection (GC):** Java automatically reclaims heap objects that have **zero live references** pointing to them (`b1 = null;`). *(Note: `finalize()` was deprecated in JDK 9 and marked for removal in JDK 18; use `try-with-resources` for cleanup instead.)*

---

## 2. A Closer Look at Methods and Classes (Chapter 7)

### 2.1 Method & Constructor Overloading
Defining **multiple methods (or constructors) in the same class with the same name** but **different parameter lists** (number, type, or order of parameters).
- **Important Rule:** Return type alone does **not** distinguish overloaded methods! Java may apply **automatic widening** (e.g., `int` $\to$ `double`) if no exact match exists.

### 2.2 Argument Passing & Returning Objects
- **Java is STRICTLY Call-by-Value:**
  - For **primitives** (`int, double`): A copy of the value is passed; changes inside the method do **not** affect the caller's variable.
  - For **objects**: A copy of the **reference** is passed by value. The method *can* mutate the object's fields (`obj.x = 99;`), but reassigning the parameter (`obj = new Box();`) does **not** affect the caller's reference.
- **Recursion:** A method calling itself (requires a **base case** to prevent `StackOverflowError`), e.g., `fact(n)`.

### 2.3 Access Control Modifiers

| Modifier | Same Class | Same Package | Subclass (Diff. Pkg) | World (Diff. Pkg) |
| :--- | :---: | :---: | :---: | :---: |
| **`private`** | Yes | No | No | No |
| **Default (no keyword)** | Yes | Yes | No | No |
| **`protected`** | Yes | Yes | **Yes** | No |
| **`public`** | Yes | Yes | Yes | Yes |

### 2.4 `static`, `final`, and `The Object Class`
- **`static`:** Belongs to the **class**, not individual objects (shared single copy across all instances).
  - `static` methods can be called via `ClassName.method()`, **cannot** access non-static instance fields directly, and **cannot** use `this` or `super`.
  - **`static { ... }` block:** Executes **once** when the class is first loaded into memory (before `main`).
- **`final` Variable:** Value cannot be changed once initialized (**constant**, e.g., `final double PI = 3.14159;`).
- **`java.lang.Object` Class:** Every class in Java implicitly inherits from `Object`. Key methods:
  - `toString()`: String representation of the object (called automatically by `System.out.println(obj)`).
  - `equals(Object o)`: Content equality (default checks `==` reference equality; override for logical equality).
  - `hashCode()`: Integer hash code (must be consistent with `equals()`).
  - `getClass()`: Returns runtime `Class<?>` metadata.

```java
class Box {
    double w, h, d;
    static int count = 0;

    Box() { this(1, 1, 1); }                       // Constructor chaining via this()
    Box(double w, double h, double d) {
        this.w = w; this.h = h; this.d = d;
        count++;
    }
    double volume() { return w * h * d; }
    @Override
    public String toString() { return "Box(" + w + "x" + h + "x" + d + ")"; }
}
```

---

## 3. University Examination Questions

- **Short (2–4 Marks):** Constructor vs. Method; Purpose of `this` and `static`; Why can't `static` methods access instance variables?; Explain Java's Call-by-Value for objects; List 4 methods of `Object`.
- **Long (6–10 Marks):** Explain Method & Constructor Overloading with a complete Java program; Explain Access Control modifiers with the visibility matrix; Demonstrate `static` variables/methods/blocks and `final` constants.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Classes & Objects:** `new` allocates on heap; `this` refers to current object; Garbage Collector frees unreferenced objects.
- **Overloading & Passing:** Same name, different parameter signatures (not return type). Java passes **everything by value** (primitives = value copy; objects = reference copy).
- **Modifiers & `Object`:** `private < default < protected < public`; `static` belongs to class (no `this`); `final` variable = constant; `Object` is universal superclass (`toString`, `equals`, `hashCode`, `getClass`).

## 2. Important Definitions
- **Constructor:** Special initializer method sharing the class name with no return type.
- **Method Overloading:** Multiple methods in a class sharing a name with distinct parameter lists.
- **Garbage Collection:** Automatic JVM reclamation of unreachable heap objects.

## 3. Access Control Matrix
- `private` (class) $<$ `default` (package) $<$ `protected` (package + subclass) $<$ `public` (everywhere).

## 4. Important Technical Points
- `static` block runs **once** at class load time.
- Overloading is resolved at **compile time** (static polymorphism).

## 5. Frequently Confused Concepts
- **Overloading vs. Overriding:** Overloading = same class, same name, **different params**; Overriding = subclass, **same signature**.
- **`==` vs. `.equals()`:** `==` compares references (memory addresses); `.equals()` (when overridden) compares object contents.

## 6. One-Page Rapid Revision
- **Object:** `Box b = new Box();` (`b` ref on stack $\to$ object on heap). **`this`:** resolves shadowing & chains `this(...)`.
- **Overloading:** Different param count/type/order. **Passing:** Always Call-by-Value.
- **Access:** `private` (class), default (pkg), `protected` (pkg+sub), `public` (all).
- **`static`:** Class-level, no `this`. **`final`:** Constant. **`Object`:** Root class (`toString, equals, hashCode, getClass`).
