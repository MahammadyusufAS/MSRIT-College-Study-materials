# Unit II: Operators and Control Statements

> **Subject:** Object Oriented Programming (Java)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Herbert Schildt — *Java: The Complete Reference*, 13th Ed. (Ch. 4, 5)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./oop-unit-1.md) | **Unit II (Current)** | [Unit III](https://www.google.com/search?q=./oop-unit-3.md) | [Unit IV](https://www.google.com/search?q=./oop-unit-4.md) | [Unit V](https://www.google.com/search?q=./oop-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Exam Focus |
| :--- | :--- | :--- |
| **1. Operators** | Arithmetic, Bitwise (`>>` vs `>>>`), Relational, Boolean Logical (`&` vs `&&`), Assignment, Ternary `? :`, Precedence | Tracing `>>` vs `>>>` on negative ints; short-circuit evaluation |
| **2. Selection Statements** | `if-else`, Nested `if`, `switch` statement, **Switch Expressions** (`->`, `yield`) | Traditional `switch` vs modern Switch Expression |
| **3. Iteration & Jump** | `while`, `do-while`, `for`, **For-Each** loop, `break` (labeled), `continue` (labeled), `return` | Labeled `break`/`continue`; read-only limitation of for-each |

---

## 1. Operators (Chapter 4)

### 1.1 Arithmetic, Relational & Assignment Operators
- **Arithmetic:** `+`, `-`, `*`, `/`, `%` (modulo works on **both integers and floating-point** in Java!), `++`, `--`, compound assignments (`+=`, `-=`, `*=`).
- **Relational:** `==`, `!=`, `>`, `<`, `>=`, `<=` (always return `boolean`).
- **Assignment:** `=` supports **chained assignment** (`x = y = z = 100;`).
- **Ternary Operator (`? :`):** `condition ? expr1 : expr2` (concise `if-else` expression).

### 1.2 Bitwise Operators (Integer Types Only)
- `&` (AND), `|` (OR), `^` (XOR), `~` (Bitwise NOT), `<<` (Left Shift — shifts in `0`s; $\times 2^n$).
- **`>>` (Signed / Arithmetic Right Shift):** Shifts right and **preserves the sign bit** (fills MSB with `1` for negative numbers, `0` for positive).
- **`>>>` (Unsigned / Zero-Fill Right Shift):** Shifts right and **always fills MSB with `0`**, turning negative numbers into large positive numbers!

```java
int a = -8;            // 11111111 11111111 11111111 11111000
int s = a >> 1;        // -4 (sign bit 1 preserved)
int u = a >>> 1;       // 2147483644 (0 filled at MSB)
```

### 1.3 Boolean Logical Operators (`&` vs. `&&`, `|` vs. `||`)
- **`&&` (Short-Circuit AND) & `||` (Short-Circuit OR):** Do **not** evaluate the right-hand operand if the left-hand operand already determines the result (e.g., `if (denom != 0 && num / denom > 2)` safely avoids divide-by-zero).
- **`&` & `|` on `boolean`:** Evaluate **both** sides unconditionally (useful only if right side has an intentional side effect).

### 1.4 Operator Precedence (Highest $\to$ Lowest)
`++ -- ~ !` (Unary) $\to$ `* / %` $\to$ `+ -` $\to$ `<< >> >>>` $\to$ `< <= > >=` $\to$ `== !=` $\to$ `&` $\to$ `^` $\to$ `|` $\to$ `&&` $\to$ `||` $\to$ `?:` $\to$ `= += -=`

---

## 2. Control Statements (Chapter 5)

### 2.1 Selection Statements & Switch Expressions (JDK 14+)
- **Traditional `switch`:** Supports `byte, short, char, int`, `enum`, `String`. Requires `break;` to avoid **fall-through**.
- **Modern Switch Expression (`->` arrow syntax & `yield`):**
  - Returns a value directly; **no fall-through** (no `break` needed); supports comma-separated case labels (`case 1, 2, 3 ->`).
  - Use **`yield`** to return a value from a multi-statement `{ ... }` block inside a switch expression.

```java
int day = 3;
String type = switch (day) {
    case 1, 2, 3, 4, 5 -> "Weekday";
    case 6, 7 -> {
        System.out.println("Weekend!");
        yield "Weekend";
    }
    default -> "Invalid";
};
```

### 2.2 Iteration Statements & For-Each Loop
- **`while (cond)`:** Entry-controlled (0 or more iterations).
- **`do { ... } while (cond);`:** Exit-controlled (executes **at least once**).
- **`for (init; cond; iter)`:** Supports comma-separated init/iteration expressions (`for (a=1, b=4; a<b; a++, b--)`).
- **For-Each (`for (type var : iterable)`):** Cleanly iterates over arrays and collections without index variables.
  - **Key Limitation:** The iteration variable `var` is a **read-only copy** for primitives—modifying `var` inside the loop does **not** modify the array!

### 2.3 Jump Statements (`break`, `continue`, `return`)
- **`break`:** Exits innermost loop/switch. **Labeled `break label;`** jumps out of **nested outer loops** directly.
- **`continue`:** Skips rest of current iteration and jumps to next iteration. **Labeled `continue label;`** continues the specified outer loop.
- **`return`:** Exits the current method immediately (optionally returning a value).

```java
outer: for (int i = 0; i < 3; i++) {
    for (int j = 0; j < 3; j++) {
        if (i == 1 && j == 1) break outer;   // Exits BOTH loops immediately
        System.out.print(i + "," + j + " ");
    }
}
```

---

## 3. University Examination Questions

- **Short (2–4 Marks):** Distinguish `>>` and `>>>`; Distinguish `&` and `&&`; Compare `while` and `do-while`; What is `yield` in Switch Expressions?; Limitation of For-Each loop.
- **Long (6–10 Marks):** Explain all Java bitwise and logical operators with examples; Compare traditional `switch` statements and modern Switch Expressions with code; Demonstrate labeled `break` and `continue` in nested loops.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Operators:** Arithmetic (`%` works on floats), Bitwise (`>>` arithmetic/sign-preserving vs `>>>` unsigned/zero-fill), Logical (`&&`/`||` short-circuit vs `&`/`|` full eval), Ternary (`?:`).
- **Control Flow:** `if-else`, `switch` (fall-through) vs **Switch Expressions** (`->`, no fall-through, `yield`), `while`/`do-while`/`for`, **For-Each** (read-only copy), Jump (`break`/`continue` with labels, `return`).

## 2. Important Definitions
- **Short-Circuit Evaluation:** Skipping right-operand evaluation in `&&`/`||` once left operand determines the outcome.
- **Unsigned Right Shift (`>>>`):** Bitwise right shift that always inserts `0`s at the MSB regardless of sign.
- **Switch Expression:** Modern `switch` form using `->` (and `yield` for blocks) that evaluates to a value without fall-through.

## 3. Key Comparisons
| Operator | Behavior on Negative `int` | Evaluates Both Sides? |
| :--- | :--- | :--- |
| `>>` vs `>>>` | `>>` fills `1` (stays negative); `>>>` fills `0` (becomes positive) | — |
| `&&` vs `&` | — | `&&` short-circuits; `&` evaluates both |

## 4. Important Technical Points
- `for (int x : arr) { x = 0; }` does **not** zero out `arr`!
- A `switch` expression that yields a value must be **exhaustive** (include `default` unless all enum constants are covered).

## 5. Frequently Confused Concepts
- **`break` vs. `continue`:** `break` terminates the loop completely; `continue` skips only the current iteration.

## 6. One-Page Rapid Revision
- **Bitwise:** `>>` preserves sign; `>>>` fills `0`. **Logical:** `&&`/`||` short-circuit.
- **Switch Expr:** `case 1, 2 -> val;` or `{ ... yield val; }` (no `break`, no fall-through).
- **Loops:** `do-while` runs $\ge 1$; For-Each (`for (T x : arr)`) is read-only for primitives; `break label;` exits outer nested loops.
