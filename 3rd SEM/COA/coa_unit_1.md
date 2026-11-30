# Unit I: Fundamentals of Digital Logic and Logic Circuits

> **Subject:** Computer Organization and Architecture (COA)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** M. Morris Mano & Michael D. Ciletti — *Digital Design* (Ch. 1: 1.9; Ch. 2: 2.4, 2.5, 2.6, 2.8; Ch. 3: 3.1, 3.2, 3.6, 3.7; Ch. 4: 4.2, 4.5; Ch. 5: 5.2, 5.3, 5.4)  
> **Navigation:** **Unit I (Current)** | [Unit II](https://www.google.com/search?q=./coa-unit-2.md) | [Unit III](https://www.google.com/search?q=./coa-unit-3.md) | [Unit IV](https://www.google.com/search?q=./coa-unit-4.md) | [Unit V](https://www.google.com/search?q=./coa-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Problem-Solving & Design Focus |
| :--- | :--- | :--- |
| **1. Boolean Algebra & Gates** | Binary Logic, Theorems & Properties, Boolean Functions, Canonical & Standard Forms, Digital Logic Gates | Algebraic simplification; SOP/POS & Minterm/Maxterm conversions |
| **2. K-Map Minimization** | Map Method, 2- & 3-Variable Maps, Don't-Care Conditions, NAND & NOR Implementations | Minimizing Boolean functions with K-maps; converting to all-NAND / all-NOR |
| **3. Combinational Circuits** | Combinational Design, Half/Full Adder, 4-Bit Binary Adder-Subtractor | Truth tables, gate diagrams, 2's-complement adder-subtractor mode logic |
| **4. Sequential Circuits** | Sequential Block Model, Latches (SR, D), Flip-Flops (D, JK, T) | Characteristic tables, excitation tables, edge vs. level triggering |

---

## 1. Binary Logic & Boolean Algebra (Ch. 1.9, 2.4, 2.5)

### 1.1 Binary Logic
**Binary logic** deals with variables that take only two discrete values (**`0` / False / Low** and **`1` / True / High**) and three fundamental logical operations:
1. **AND ($x \cdot y$ or $xy$):** Output is `1` **only if** all inputs are `1`.
2. **OR ($x + y$):** Output is `1` if **at least one** input is `1`.
3. **NOT ($x'$ or $\overline{x}$):** Inverts the input (`0` $\to$ `1`, `1` $\to$ `0`).

### 1.2 Basic Theorems & Properties of Boolean Algebra

| Law / Property | Expression (Form A) | Dual Expression (Form B) |
| :--- | :--- | :--- |
| **Identity Law** | $x + 0 = x$ | $x \cdot 1 = x$ |
| **Null / Dominance Law** | $x + 1 = 1$ | $x \cdot 0 = 0$ |
| **Idempotent Law** | $x + x = x$ | $x \cdot x = x$ |
| **Complement Law** | $x + x' = 1$ | $x \cdot x' = 0$ |
| **Involution Law** | $(x')' = x$ | — |
| **Commutative Law** | $x + y = y + x$ | $xy = yx$ |
| **Associative Law** | $(x + y) + z = x + (y + z)$ | $(xy)z = x(yz)$ |
| **Distributive Law** | $x(y + z) = xy + xz$ | $x + yz = (x + y)(x + z)$ |
| **Absorption Law** | $x + xy = x$ | $x(x + y) = x$ |
| **De Morgan's Theorem** | **$(x + y)' = x'y'$** | **$(xy)' = x' + y'$** |
| **Consensus Theorem** | $xy + x'z + yz = xy + x'z$ | $(x+y)(x'+z)(y+z) = (x+y)(x'+z)$ |

> **Principle of Duality:** Every valid Boolean identity remains valid if you interchange **`+` $\leftrightarrow$ `·`** and **`0` $\leftrightarrow$ `1`** simultaneously (without complementing variables).

### 1.3 Boolean Functions & Complement
A **Boolean function** $F(x, y, z)$ maps binary inputs to `{0, 1}` and can be represented as an **algebraic expression**, a **truth table** ($2^n$ rows for $n$ variables), or a **logic gate diagram**.
- **Complement of a Function ($F'$):** Apply De Morgan's theorem (interchange `+` $\leftrightarrow$ `·` and complement every literal).
  - *Example:* If $F = x'yz' + x'y'z$, then $F' = (x + y' + z)(x + y + z')$.

---

## 2. Canonical and Standard Forms (Ch. 2.6)

### 2.1 Minterms & Maxterms (3-Variable Example)

| Decimal ($i$) | $x$ | $y$ | $z$ | Minterm ($m_i$) — Product (`1` = unprimed) | Maxterm ($M_i$) — Sum (`0` = unprimed) |
| :---: | :---: | :---: | :---: | :---: | :---: |
| `0` | 0 | 0 | 0 | $m_0 = x'y'z'$ | $M_0 = x + y + z$ |
| `1` | 0 | 0 | 1 | $m_1 = x'y'z$ | $M_1 = x + y + z'$ |
| `2` | 0 | 1 | 0 | $m_2 = x'yz'$ | $M_2 = x + y' + z$ |
| `3` | 0 | 1 | 1 | $m_3 = x'yz$ | $M_3 = x + y' + z'$ |
| `4` | 1 | 0 | 0 | $m_4 = xy'z'$ | $M_4 = x' + y + z$ |
| `5` | 1 | 0 | 1 | $m_5 = xy'z$ | $M_5 = x' + y + z'$ |
| `6` | 1 | 1 | 0 | $m_6 = xyz'$ | $M_6 = x' + y' + z$ |
| `7` | 1 | 1 | 1 | $m_7 = xyz$ | $M_7 = x' + y' + z'$ |

- **Canonical SOP (Sum of Minterms):** Sum of all minterms where $F = 1$: e.g., $F(x,y,z) = \sum m(1, 3, 5, 7)$.
- **Canonical POS (Product of Maxterms):** Product of all maxterms where $F = 0$: e.g., $F(x,y,z) = \prod M(0, 2, 4, 6)$.
- **Conversion Shortcut:** The indices of $\prod M$ are simply the **missing indices** from $\sum m$ (since $m_i' = M_i$)!
- **Standard Forms:** **Standard SOP** (sum of product terms, not necessarily containing every variable, e.g., $y' + xy + x'yz'$) and **Standard POS** (product of sum terms, e.g., $x(y' + z)(x' + y + z')$).

---

## 3. Digital Logic Gates (Ch. 2.8)

| Gate | Boolean Function | Output is `1` When... | Key Property |
| :--- | :--- | :--- | :--- |
| **AND** | $F = xy$ | All inputs are `1` | Basic gate |
| **OR** | $F = x + y$ | Any input is `1` | Basic gate |
| **NOT** | $F = x'$ | Input is `0` | Inverter |
| **NAND** | $F = (xy)'$ | Any input is `0` | **Universal Gate** |
| **NOR** | $F = (x + y)'$ | All inputs are `0` | **Universal Gate** |
| **XOR** | $F = x \oplus y = x'y + xy'$ | Inputs are **different** (odd # of `1`s) | Used in Adders & Parity |
| **XNOR** | $F = (x \oplus y)' = xy + x'y'$ | Inputs are **equal** (even # of `1`s) | Equivalence / Comparator |

---

## 4. The Map Method (K-Maps), Don't-Cares & NAND/NOR Implementation (Ch. 3.1, 3.2, 3.6, 3.7)

### 4.1 Karnaugh Map (K-Map) Fundamentals

A **K-map** is a visual grid of minterms arranged in **Gray Code** order (`00, 01, 11, 10`) so that any two physically adjacent cells (including wrap-around edges) differ in **exactly 1 variable**.

```text
  2-Variable K-Map:               3-Variable K-Map:
         y'=0   y=1                      y'z'   y'z    yz    yz'
       +------+------+                    00    01    11    10
  x'=0 |  m0  |  m1  |          x'=0  +-----+-----+-----+-----+
       +------+------+                | m0  | m1  | m3  | m2  |
  x =1 |  m2  |  m3  |                +-----+-----+-----+-----+
       +------+------+          x =1  | m4  | m5  | m7  | m6  |
                                      +-----+-----+-----+-----+
```

#### K-Map Grouping Rules
1. Group only `1`s (for SOP) in rectangular blocks of size **$2^k$** (`1, 2, 4, 8`).
2. Make every group **as large as possible** (fewer literals per term) and use the **minimum number of groups** (fewer terms) to cover all `1`s.
3. Overlapping groups and **wrap-around edges** (left-to-right, top-to-bottom) are allowed and encouraged.
4. **Prime Implicant (PI):** A maximal valid group that cannot be enclosed in any larger group. **Essential Prime Implicant (EPI):** A PI that covers at least one `1` not covered by any other PI (must be included in the final expression).

### 4.2 Don't-Care Conditions (Ch. 3.6)
Some input combinations never occur in a system (e.g., binary `1010`–`1111` in BCD) or their outputs do not matter. These cells are marked **`X`** (or `d`) on the K-map.
- **Rule:** Treat an `X` as **`1`** *only if* it helps enlarge a group of `1`s; otherwise treat it as **`0`**. Never create a group containing *only* `X`s.

---

#### Solved Problem: 3-Variable K-Map with Don't-Cares

**Problem 1:** Simplify $F(x, y, z) = \sum m(0, 2, 4, 5, 6)$ with don't-care $d(x, y, z) = \sum m(1, 7)$.

*Solution:*
```text
           yz
       00   01   11   10
      +----+----+----+----+
  x=0 |  1 |  X |  0 |  1 |   (m0=1, m1=X, m3=0, m2=1)
      +----+----+----+----+
  x=1 |  1 |  1 |  X |  1 |   (m4=1, m5=1, m7=X, m6=1)
      +----+----+----+----+
```
1. **Group 1 (Quad — bottom row `{m4, m5, m7(X), m6}`):** Covers `m4, m5, m6` using `m7(X)` $\implies$ **$x$**.
2. **Group 2 (Quad — wrap-around columns `00` and `10`: `{m0, m2, m4, m6}`):** Covers `m0, m2` $\implies$ **$z'$**.
- **Minimal SOP:** **$F(x, y, z) = x + z'$**. *(Notice `m1(X)` wasn't needed, so we treated it as `0`!)*

---

### 4.3 NAND and NOR Implementation (Ch. 3.7)

Because NAND and NOR are **universal gates**, any Boolean function can be built using only one gate type:
- **NOT from NAND / NOR:** Tie both inputs together: $(x \cdot x)' = x'$ and $(x + x)' = x'$.
- **Two-Level SOP $\to$ All-NAND Implementation:**
  1. Simplify $F$ into **SOP** form (AND-OR).
  2. Replace every **AND** gate and the final **OR** gate with **NAND** gates (since double-inverting the wires between levels cancels out: $(AB + CD) = ((AB)' \cdot (CD)')'$).
  3. Any single literal feeding the final NAND gate directly must be **inverted** first.
- **Two-Level POS $\to$ All-NOR Implementation:**
  1. Simplify $F$ into **POS** form (OR-AND).
  2. Replace every **OR** gate and the final **AND** gate with **NOR** gates.
  3. Invert any single literal feeding the final NOR gate directly.

---

## 5. Combinational Circuits & Binary Adder-Subtractor (Ch. 4.2, 4.5)

A **Combinational Circuit** has outputs that depend **solely on the current inputs** (no memory/feedback).

### 5.1 Half Adder (HA) & Full Adder (FA)
- **Half Adder:** Adds 2 bits ($x, y$):
  $$S = x \oplus y, \qquad C = xy$$
- **Full Adder:** Adds 3 bits ($x, y, z$ where $z = C_{\text{in}}$); built from **two Half Adders + one OR gate**:
  $$S = x \oplus y \oplus z, \qquad C_{\text{out}} = xy + z(x \oplus y)$$

### 5.2 4-Bit Binary Adder-Subtractor
Cascading 4 Full Adders with 4 **XOR gates** controlled by a mode input **`M`** performs both addition and 2's-complement subtraction:
- **`M = 0` (Add):** $B_i \oplus 0 = B_i$ and $C_0 = 0 \implies S = A + B$.
- **`M = 1` (Subtract):** $B_i \oplus 1 = B_i'$ and $C_0 = 1 \implies S = A + B' + 1 = A - B$.
- **Overflow Flag:** $V = C_4 \oplus C_3$.

```text
  Mode M ---+-------------+-------------+-------------+-----> C0
            |             |             |             |
          (XOR) B3      (XOR) B2      (XOR) B1      (XOR) B0
            |             |             |             |
        +---v---+     +---v---+     +---v---+     +---v---+
  C4 <--| FA 3  |<----| FA 2  |<----| FA 1  |<----| FA 0  |<-- C0
        +-------+     +-------+     +-------+     +-------+
            |             |             |             |
           S3            S2            S1            S0
```

---

## 6. Sequential Circuits, Latches & Flip-Flops (Ch. 5.2, 5.3, 5.4)

A **Sequential Circuit** contains **combinational logic** plus **storage elements (memory)** fed back to the input—so outputs depend on **both current inputs and past state**.

```text
  Inputs -----> +---------------------+ -----> Outputs
                | Combinational Logic |
           +--> +---------------------+ --+
           |                              |
   Present |    +---------------------+   | Next
    State  +----|  Storage Elements   |<--+ State
                | (Latches/Flip-Flops)|
                +---------------------+
```

- **Asynchronous Sequential:** State changes immediately whenever inputs change (uses latches).
- **Synchronous Sequential:** State changes **only at discrete clock edges** (uses flip-flops).

### 6.1 Storage Elements: Latches (Level-Sensitive — Ch. 5.3)

Latches respond continuously while the **Enable / Clock level** is active (`1`).

1. **SR Latch (Cross-Coupled NOR Gates):**
   - `S=0, R=0` $\to$ **Hold** (no change); `S=1, R=0` $\to$ **Set** ($Q=1$); `S=0, R=1` $\to$ **Reset** ($Q=0$); `S=1, R=1` $\to$ **Forbidden/Invalid** ($Q = Q' = 0$).
   - *(In NAND-based $\overline{S}\overline{R}$ latch, inputs are active-low: `00` is forbidden and `11` is hold.)*
2. **D Latch (Transparent Latch):** Connects `D` to `S` and `D'` to `R` through an Enable (`En`) gate—**eliminating the invalid `S=R=1` state**. When `En = 1`, $Q$ follows $D$; when `En = 0`, $Q$ holds its value.

### 6.2 Storage Elements: Flip-Flops (Edge-Triggered — Ch. 5.4)

**Flip-Flops** sample inputs and change state **strictly on a clock transition** (positive rising edge $\uparrow$ or negative falling edge $\downarrow$), preventing race-around glitches in synchronous pipelines.

| Flip-Flop | Inputs | Characteristic Equation $Q(t+1)$ | Behavior Summary |
| :--- | :---: | :--- | :--- |
| **D Flip-Flop** | `D` | **$Q(t+1) = D$** | Stores/delays input `D` on clock edge. |
| **JK Flip-Flop** | `J, K` | **$Q(t+1) = JQ' + K'Q$** | `00` Hold, `01` Reset, `10` Set, **`11` Toggle** ($Q'$). |
| **T Flip-Flop** | `T` | **$Q(t+1) = T \oplus Q$** | `T=0` Hold, `T=1` **Toggle** (built by tying $J=K=T$). |

#### Excitation Tables (Used in Sequential Circuit Design)

| $Q(t) \to Q(t+1)$ | `D` | `J` | `K` | `T` |
| :---: | :---: | :---: | :---: | :---: |
| `0` $\to$ `0` | `0` | `0` | `X` | `0` |
| `0` $\to$ `1` | `1` | `1` | `X` | `1` |
| `1` $\to$ `0` | `0` | `X` | `1` | `1` |
| `1` $\to$ `1` | `1` | `X` | `0` | `0` |

---

## 7. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. State and prove De Morgan's Theorems using truth tables.
2. Distinguish between Canonical SOP/POS and Standard SOP/POS.
3. Why are NAND and NOR called universal gates?
4. What is a Don't-Care condition in K-map minimization?
5. Differentiate between Combinational and Sequential circuits.
6. Compare Latches and Flip-Flops (level-sensitive vs. edge-triggered).
7. Write the characteristic equations and excitation tables for D, JK, and T flip-flops.

### Long-Answer Questions (6–10 Marks)
1. Simplify a 3-variable Boolean function with Don't-Care conditions using a K-map, and implement the minimized function using only NAND gates (and only NOR gates).
2. Design a Full Adder using two Half Adders and an OR gate, and explain the 4-bit Binary Adder-Subtractor with overflow detection.
3. Explain NOR-based SR Latch, D Latch, and Master-Slave / Edge-Triggered D, JK, and T Flip-Flops with truth tables and characteristic equations.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Boolean Algebra & Gates:** Identity, Null, Idempotent, Involution, Distributive, Absorption, **De Morgan's** (`(x+y)'=x'y'`, `(xy)'=x'+y'`). **Canonical SOP** ($\sum m$, where $F=1$) & **Canonical POS** ($\prod M$, where $F=0$). **Universal Gates:** NAND, NOR.
- **K-Maps:** 2-var (4 cells) & 3-var (8 cells) in **Gray Code** (`00, 01, 11, 10`). Group `1`s in $2^k$ blocks; use Don't-Cares (`X`) only to make larger groups. SOP $\to$ **NAND-NAND**; POS $\to$ **NOR-NOR**.
- **Combinational:** Outputs depend only on current inputs. **HA** ($S=x\oplus y, C=xy$), **FA** ($S=x\oplus y\oplus z, C=xy+z(x\oplus y)$), **4-Bit Adder-Subtractor** (`M=0` add, `M=1` subtract via XOR + `C0=1`, $V=C_4\oplus C_3$).
- **Sequential:** Combinational + memory feedback. **Latches** (level-sensitive: SR, D) vs. **Flip-Flops** (edge-triggered: D, JK, T).

## 2. Important Definitions
- **Minterm ($m_i$):** Product term containing all $n$ variables (primed if `0`, unprimed if `1`).
- **Maxterm ($M_i$):** Sum term containing all $n$ variables (primed if `1`, unprimed if `0`).
- **Universal Gate:** A gate (NAND or NOR) capable of implementing any Boolean function alone.
- **Latch vs. Flip-Flop:** Latch is level-sensitive; Flip-Flop is clock edge-triggered.

## 3. Important Formulas and Numerical Concepts
- **De Morgan's:** $(x+y)' = x'y'$, $\quad (xy)' = x'+y'$
- **Full Adder:** $S = x \oplus y \oplus z$, $\quad C_{\text{out}} = xy + z(x \oplus y)$
- **Flip-Flop Characteristic Equations:** $Q_{D}^+ = D$, $\quad Q_{JK}^+ = JQ' + K'Q$, $\quad Q_{T}^+ = T \oplus Q$

## 4. Important Diagrams
```text
3-Var K-Map Cells:   x=0: [0, 1, 3, 2]  |  x=1: [4, 5, 7, 6]   (Gray code columns: 00, 01, 11, 10)
```

## 5. Comparison Tables
- **Latches vs. Flip-Flops:** Latches = level-triggered, asynchronous/transparent; Flip-Flops = edge-triggered, synchronous, immune to level-time glitches.

## 6. Important Technical Points
- Always label K-map columns in **Gray Code (`00, 01, 11, 10`)**, never binary (`00, 01, 10, 11`).
- In a **JK Flip-Flop**, `J=1, K=1` **toggles** $Q$, solving the SR latch's forbidden `S=1, R=1` state.
- **XOR** detects odd parity; **XNOR** checks equality.

## 7. Frequently Confused Concepts
- **Minterm vs. Maxterm Priming:** Minterm `0` = primed ($x'$); Maxterm `1` = primed ($x'$).
- **Latch vs. Flip-Flop:** A D-latch passes `D` whenever `Clock = 1`; a D-flip-flop captures `D` *only* at the rising/falling clock edge.

## 8. Important University Examination Questions
- **Short:** De Morgan's; Canonical vs Standard; Universal gates; Don't-Care; Latch vs Flip-Flop; Characteristic equations.
- **Long:** 3-var K-map + NAND/NOR realization; Full Adder & 4-bit Adder-Subtractor; SR/D Latches & D/JK/T Flip-Flops.

## 9. One-Page Rapid Revision
- **De Morgan:** $(x+y)'=x'y'$, $(xy)'=x'+y'$ | **Duality:** `+`$\leftrightarrow$`·`, `0`$\leftrightarrow$`1`.
- **Canonical:** $\sum m$ (1s) $\leftrightarrow$ $\prod M$ (0s, missing indices).
- **K-Map (Gray `00,01,11,10`):** Group $2^k$ `1`s; use `X` only to grow groups. SOP $\to$ NAND-NAND; POS $\to$ NOR-NOR.
- **Adders:** HA ($x\oplus y, xy$); FA ($x\oplus y\oplus z, xy+z(x\oplus y)$); Adder-Subtractor (`XOR` + `M=C0`, $V=C_4\oplus C_3$).
- **Flip-Flops (Edge-Triggered):** `D` ($Q^+=D$), `JK` ($Q^+=JQ'+K'Q$; `11`=Toggle), `T` ($Q^+=T\oplus Q$).
