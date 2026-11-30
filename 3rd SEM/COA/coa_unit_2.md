# Unit II: Basic Structure of Computers & Machine Instructions and Programs

> **Subject:** Computer Organization and Architecture (COA)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Carl Hamacher, Zvonko Vranesic, Safwat Zaky — *Computer Organization* (Ch. 1: 1.3, 1.4, 1.6 [1.6.1–1.6.4, 1.6.7]; Ch. 2: 2.2–2.10)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./coa-unit-1.md) | **Unit II (Current)** | [Unit III](https://www.google.com/search?q=./coa-unit-3.md) | [Unit IV](https://www.google.com/search?q=./coa-unit-4.md) | [Unit V](https://www.google.com/search?q=./coa-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Key Diagrams & Problem-Solving |
| :--- | :--- | :--- |
| **1. Basic Structure & Performance** | Operational Concepts, Single/Multiple Bus Structures, Processor Clock, Basic Performance Equation, Clock Rate, SPEC Measurement | CPU–Memory register diagram; $T = (N \times S) / R$ numericals |
| **2. Memory & Instructions** | Memory Locations/Addresses (Endianness), Load/Store, RTN, 3/2/1/0-Address Formats, Sequencing & Branching | Big- vs. Little-Endian byte layout; `C = A + B` in 4 formats |
| **3. Addressing Modes & Assembly** | All Addressing Modes (`Immediate` to `Autodecrement`), Assembler Directives, Program-Controlled I/O (`SIN`/`SOUT`) | Effective Address ($EA$) table & polling loop code |
| **4. Stacks, Subroutines & Logic Ops** | Stacks (`SP`) & Queues, Subroutines (`Call`/`Return`), Nesting, Parameter Passing, Shift/Rotate/Logic Instructions | Stack frame layout; Logical vs. Arithmetic shifts |

---

# PART A: BASIC STRUCTURE OF COMPUTERS (CHAPTER 1)

## 1. Basic Operational Concepts (Section 1.3)

A computer executes programs stored in **Main Memory** one instruction at a time inside the **Processor (CPU)**.

```text
  +-----------------------------------------+
  |                Processor                |
  |  +-------+  +-------+  +-------------+  |
  |  |  PC   |  |  IR   |  | Control Unit|  |
  |  +-------+  +-------+  +-------------+  |
  |  +-------+  +-------+  +-------------+  |
  |  |  R0   |  |  ...  |  |     ALU     |  |
  |  +-------+  +-------+  +-------------+  |
  |  +-------+  +-------+                   |
  |  |  MAR  |  |  MDR  |                   |
  +--+---+---+--+---+---+-------------------+
         |          ^
         v          v
  +-----------------------------------------+
  |              Main Memory                |
  +-----------------------------------------+
```

### Essential Processor Registers
- **`PC` (Program Counter):** Holds the memory address of the **next instruction** to be fetched.
- **`IR` (Instruction Register):** Holds the **current instruction** being decoded and executed.
- **`MAR` (Memory Address Register):** Holds the address of the memory location to be read or written.
- **`MDR` (Memory Data Register):** Holds data read from or to be written into memory.
- **General-Purpose Registers (`R0` – `R_{n-1}`):** Fast temporary storage for operands and results.

### Step-by-Step Execution Example (`Add LOCA, R0`)
1. Fetch instruction at `[PC]` via `MAR`/`MDR` into `IR`; increment `PC`.
2. Decode `IR` (recognizes `Add` with memory operand `LOCA` and register `R0`).
3. Send `LOCA` to `MAR`, issue a Read, and receive operand into `MDR`.
4. Add `[MDR]` + `[R0]` in the **ALU** and store the sum back into `R0`.

---

## 2. Bus Structures (Section 1.4)

A **Bus** is a shared group of wires connecting functional units (Input, Output, Memory, Processor) carrying Address, Data, and Control signals.
- **Single-Bus Structure:** All units connect to one common bus.
  - *Advantages:* Low cost, flexible for attaching peripheral devices.
  - *Limitation:* Only **two units** can communicate at any instant (lower throughput). **Buffer registers** are attached to slow I/O devices so they don't tie up the bus during long transfers.
- **Multiple-Bus Structure:** Provides separate paths (e.g., dedicated Memory Bus and I/O Bus), allowing simultaneous transfers and much higher concurrency at higher hardware cost.

---

## 3. Performance (Section 1.6)

### 3.1 Processor Clock & Clock Rate (1.6.1, 1.6.4)
Processor operations are synchronized by a regular timing signal called the **Clock**.
- **Clock Cycle / Period ($P$):** Duration of one tick (in seconds or ns).
- **Clock Rate ($R$):** Cycles per second (Hertz, MHz, GHz):
  $$R = \frac{1}{P}$$

### 3.2 Basic Performance Equation (1.6.2)

The total CPU execution time $T$ required to run a program is:

$$T = \frac{N \times S}{R}$$

Where:
- **$T$** = Execution time (seconds)
- **$N$** = Actual (**dynamic**) number of machine instructions executed (including loop iterations)
- **$S$** = Average number of basic steps (**Cycles Per Instruction, CPI**) needed per instruction
- **$R$** = Clock rate (cycles/second, Hz)

> **How to Reduce $T$ (Increase Performance):**  
> Decrease **$N$** (better compiler/ISA), decrease **$S$** (pipelining/superscalar execution), or increase **$R$** (faster VLSI circuits/shorter clock period). Note that these three parameters are **interdependent**—reducing $N$ with complex instructions often increases $S$!

---

#### Solved Problem: Basic Performance Equation

**Problem 1:** A program executes $N = 10^6$ instructions on a $2\text{ GHz}$ processor with an average CPI of $S = 2.5$. Find the execution time $T$. If an optimizing compiler reduces $N$ by $20\%$ while slightly increasing $S$ to $2.8$, what is the new execution time and speedup?

*Solution:*
1. **Original Execution Time:**
   $$T_1 = \frac{10^6 \times 2.5}{2 \times 10^9} = 1.25 \times 10^{-3}\text{ s} = 1.25\text{ ms}$$
2. **Optimized Execution Time:** ($N_2 = 0.8 \times 10^6$, $S_2 = 2.8$)
   $$T_2 = \frac{0.8 \times 10^6 \times 2.8}{2 \times 10^9} = 1.12 \times 10^{-3}\text{ s} = 1.12\text{ ms}$$
3. **Speedup:** $\frac{T_1}{T_2} = \frac{1.25}{1.12} \approx \mathbf{1.116\times}$ ($11.6\%$ faster).

---

### 3.3 Performance Measurement — SPEC Rating (1.6.7)
Clock rate alone is misleading because different ISAs have different $N$ and $S$. Industry uses standardized **Benchmark Suites** (e.g., **SPEC — System Performance Evaluation Corporation**):
$$\text{SPEC Rating} = \frac{\text{Running Time on Reference Computer}}{\text{Running Time on Computer Under Test}}$$
For a suite of $n$ benchmark programs, the overall rating is the **Geometric Mean**:
$$\text{Overall SPEC Rating} = \left( \prod_{i=1}^{n} \text{SPEC}_i \right)^{1/n}$$

---

# PART B: MACHINE INSTRUCTIONS AND PROGRAMS (CHAPTER 2)

## 4. Memory Locations, Addresses & Byte Ordering (Sections 2.2 & 2.3)

- **Word Length:** Typical CPU word size is 32 bits (4 bytes) or 64 bits (8 bytes).
- **Byte-Addressable Memory:** Every individual byte has a unique address; successive 32-bit words sit at **word-aligned** addresses `0, 4, 8, 12...`.

### Big-Endian vs. Little-Endian Assignment
Suppose the 32-bit hex word **`0x12345678`** (`MSB = 0x12`, `LSB = 0x78`) is stored at Word Address `0` (bytes `0, 1, 2, 3`):

```text
  Address:        0      1      2      3
  Big-Endian:   [ 12 ] [ 34 ] [ 56 ] [ 78 ]   <-- MSB at lowest address (Motorola, Network order)
  Little-Endian:[ 78 ] [ 56 ] [ 34 ] [ 12 ]   <-- LSB at lowest address (Intel x86, ARM default)
```

### Memory Operations (Section 2.3)
1. **Load (Read / Fetch):** Transfers a copy of a word from Main Memory to the CPU (`MAR` $\leftarrow$ address; Memory $\to$ `MDR` $\to$ CPU Register). Memory contents remain unchanged.
2. **Store (Write):** Transfers a word from the CPU to Main Memory (`MAR` $\leftarrow$ address; `MDR` $\leftarrow$ data; overwrites memory location).

---

## 5. Instructions & Instruction Sequencing (Section 2.4)

### 5.1 Four Basic Instruction Formats (Computing `C = A + B`)

| Format | Syntax | Example Program for `C = A + B` | Notes |
| :--- | :--- | :--- | :--- |
| **Three-Address** | `Op Src1, Src2, Dst` | `Add A, B, C` | Shortest program; very wide instructions. |
| **Two-Address** | `Op Src, Dst` | `Move B, C`<br/>`Add A, C` | Overwrites destination; common in CISC. |
| **One-Address** | `Op Operand` (uses `Accumulator`) | `Load A`<br/>`Add B`<br/>`Store C` | Implicit Accumulator (`AC`) register. |
| **Zero-Address** | `Op` (uses Hardware `Stack`) | `Push A`<br/>`Push B`<br/>`Add`<br/>`Pop C` | Operands popped/pushed on top of stack. |

### 5.2 Straight-Line Sequencing, Branching & Condition Codes
- **Straight-Line Sequencing:** Instructions sit in consecutive memory words (`i, i+4, i+8...`); the CPU increments `PC <- PC + 4` automatically.
- **Branching:** Changes `PC` to a **Branch Target** to implement loops and conditionals.
- **Condition Code Flags (Status Register):**
  - **`N` (Negative):** `1` if result $< 0$.
  - **`Z` (Zero):** `1` if result $= 0$.
  - **`V` (Overflow):** `1` if signed arithmetic overflow occurred.
  - **`C` (Carry):** `1` if carry-out occurred from MSB.

---

## 6. Addressing Modes (Section 2.5)

**Addressing Modes** specify how the CPU computes the **Effective Address (`EA`)** of an operand.

| Addressing Mode | Assembler Syntax | Effective Address (`EA`) / Value | Typical Use |
| :--- | :--- | :--- | :--- |
| **Immediate** | `#Value` | Operand is `Value` inside instruction | Constants (`Add #5, R0`) |
| **Register** | `Ri` | `EA = Ri` (value inside register) | Fast local variables |
| **Absolute (Direct)** | `LOC` | `EA = LOC` (address in instruction) | Global variables |
| **Indirect** | `(Ri)` or `(A)` | `EA = [Ri]` or `EA = [A]` | **Pointers** |
| **Index** | `X(Ri)` | **`EA = [Ri] + X`** | **Arrays & Struct fields** |
| **Base with Index** | `(Ri, Rj)` | `EA = [Ri] + [Rj]` | 2D arrays |
| **Base + Index + Offset** | `X(Ri, Rj)` | `EA = [Ri] + [Rj] + X` | 3D arrays / complex structs |
| **Relative** | `X(PC)` | **`EA = [PC] + X`** | Position-independent **Branches** |
| **Autoincrement** | `(Ri)+` | `EA = [Ri]`; then `Ri <- [Ri] + d` | Stepping forward through arrays / **Pop** |
| **Autodecrement** | `-(Ri)` | `Ri <- [Ri] - d`; then `EA = [Ri]` | Stepping backward / **Push** |

*(Here $d$ is the operand size in bytes: $1$ for byte, $4$ for 32-bit word.)*

---

## 7. Assembly Language & Basic I/O Operations (Sections 2.6 & 2.7)

### 7.1 Assembly Language & Directives (2.6)
An **Assembler** translates human-readable mnemonics into binary machine code (typically in **Two Passes**: Pass 1 builds the **Symbol Table** of label addresses; Pass 2 emits machine code).
- **Common Assembler Directives (not executed by CPU):**
  - `EQU`: Equates a symbolic name to a constant (`SUM EQU 200`).
  - `ORIGIN`: Sets the starting memory address for subsequent code/data.
  - `DATAWORD`: Places an initial integer value in memory.
  - `RESERVE`: Reserves a block of empty bytes for arrays/buffers.
  - `END`: Marks the end of the source program.

### 7.2 Basic Input/Output Operations (2.7)
Program-controlled I/O synchronizes the fast CPU with a slow Keyboard (`DATAIN`, `SIN` status bit) and Display (`DATAOUT`, `SOUT` status bit) via polling loops:

```asm
READWAIT: TestBit  #3, STATUS      ; Check SIN flag (1 = key pressed)
          Branch=0 READWAIT        ; Loop until character arrives
          MoveByte DATAIN, R1      ; Read character (auto-clears SIN)

WRITEWAIT: TestBit  #3, STATUS     ; Check SOUT flag (1 = display ready)
           Branch=0 WRITEWAIT      ; Loop until display is ready
           MoveByte R1, DATAOUT    ; Send character (auto-clears SOUT)
```

---

## 8. Stacks, Queues & Subroutines (Sections 2.8 & 2.9)

### 8.1 Stacks & Queues (2.8)
- **Stack (LIFO — Last-In, First-Out):** Accessed at one end (**Top**) tracked by the **Stack Pointer (`SP`)**. By convention in Hamacher, the stack grows toward **lower memory addresses**:
  - **Push:** `Move NEWITEM, -(SP)` *(decrement `SP` by 4, then store)*
  - **Pop:** `Move (SP)+, ITEM` *(read from `SP`, then increment `SP` by 4)*
- **Queue (FIFO — First-In, First-Out):** Elements added at the **Back/Rear** and removed from the **Front** (typically implemented as a circular buffer in memory).

### 8.2 Subroutines, Nesting & Parameter Passing (2.9.1, 2.9.2)
- **`Call SUB`:** Saves return address (`PC`) in the **Link Register (`LR`)**, then loads `SUB`'s address into `PC`.
- **`Return`:** Loads `[LR]` back into `PC`.
- **Subroutine Nesting & Processor Stack (2.9.1):** If `SUB1` calls `SUB2`, the second `Call` would **overwrite `LR`**, losing `SUB1`'s return address! Solution: **Push `LR` onto the Processor Stack** on entry to a subroutine, and **Pop it** before returning (also enables **recursion**).
- **Parameter Passing (2.9.2):**
  1. **By Value** (pass actual data) vs. **By Reference** (pass memory address/pointer).
  2. **Via Registers:** Fastest, but limited when many parameters or deep nesting occur.
  3. **Via Processor Stack (Stack Frame):** Caller pushes parameters onto the stack; callee accesses them at fixed offsets from a **Frame Pointer (`FP`)** while saving local variables and `LR` cleanly.

---

## 9. Additional Instructions (Section 2.10)

- **Logical Instructions:** Bitwise `AND` (clearing/masking bits), `OR` (setting bits), `NOT` (inverting bits).
- **Shift & Rotate Instructions:**
  - **Logical Shift Left (`LShiftL`) / Right (`LShiftR`):** Shifts bits and fills vacated end with **`0`** (used for unsigned $\times 2$ / $\div 2$ and bit extraction).
  - **Arithmetic Shift Right (`AShiftR`):** Shifts right while **copying the MSB sign bit** into the vacated MSB (preserves sign for signed $\div 2$).
  - **Rotate Left/Right (`RotateL`, `RotateR`):** Bit shifted out one end wraps around to the other end (either directly or through the Carry flag `C` in `RotateLC`/`RotateRC`).
- **Multiplication & Division:** `Multiply Ri, Rj` (produces $2n$-bit product) and `Divide Ri, Rj` (produces quotient and remainder).

---

## 10. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. State the functions of `PC`, `IR`, `MAR`, and `MDR`.
2. Write the Basic Performance Equation and explain each term.
3. Differentiate between Big-Endian and Little-Endian byte ordering with an example.
4. Define Effective Address (`EA`) and compare Indirect vs. Indexed addressing modes.
5. Distinguish between `LShiftR` and `AShiftR`.
6. Why is a Processor Stack required for Subroutine Nesting?

### Long-Answer Questions (6–10 Marks)
1. Explain the basic operational concepts of a computer with a neat diagram of CPU–Memory connections.
2. Explain the factors affecting computer performance, the Basic Performance Equation, and SPEC ratings.
3. Write assembly code to compute `C = A + B` using 3-address, 2-address, 1-address, and 0-address formats.
4. Explain any six Addressing Modes with syntax, Effective Address calculation, and examples.
5. Explain Stack operations (`Push`/`Pop`), Subroutine Nesting, and Parameter Passing via the Processor Stack (Stack Frame).

### Numerical Questions (5–8 Marks)
1. Solve execution time, CPI, and speedup problems using $T = \frac{N \times S}{R}$.
2. Compute Effective Addresses for a given set of registers, memory contents, and addressing modes.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Basic Structure:** CPU uses `PC`, `IR`, `MAR`, `MDR`, `R0..Rn-1`, ALU, Control Unit. **Single-bus** (cheap, sequential) vs. **Multiple-bus** (parallel, fast). **Performance:** $T = \frac{N \times S}{R}$; **SPEC** measures real-world benchmarks via geometric mean.
- **Memory & Instructions:** Byte-addressable; **Big-Endian** (MSB at lowest address) vs. **Little-Endian** (LSB at lowest address). Operations: `Load` (Read) & `Store` (Write). Formats: 3-, 2-, 1- (Accumulator), and 0-address (Stack). Condition flags: `N, Z, V, C`.
- **Addressing Modes:** Immediate (`#val`), Register (`Ri`), Direct (`LOC`), Indirect (`(Ri)`), Indexed (`X(Ri)`), Relative (`X(PC)`), Autoincrement (`(Ri)+`), Autodecrement (`-(Ri)`).
- **Assembly, I/O, Stacks & Subroutines:** Directives (`EQU, ORIGIN, DATAWORD, RESERVE, END`); Polling I/O (`SIN`/`SOUT`); LIFO Stack (`SP` grows downward: Push `-(SP)`, Pop `(SP)+`); Subroutines (`Call`/`Return`, `LR` pushed to stack for nesting/recursion; Parameter passing via registers or Stack Frames using `FP`); Shifts (`LShift`, `AShiftR` preserves sign) & Rotates.

## 2. Important Definitions
- **Basic Performance Equation:** $T = \frac{N \times S}{R}$, linking execution time to instruction count, CPI, and clock rate.
- **Big-Endian / Little-Endian:** Byte-ordering conventions placing MSB or LSB at the lowest byte address.
- **Effective Address (`EA`):** The actual memory address of an operand calculated by an addressing mode.
- **Stack Frame:** Memory area on the processor stack allocated to a subroutine for parameters, return address, saved registers, and local variables.

## 3. Important Formulas and Numerical Concepts
- **Clock Rate:** $R = \frac{1}{P}$
- **CPU Execution Time:** $T = \frac{N \times S}{R}$
- **SPEC Rating:** $\frac{T_{\text{ref}}}{T_{\text{test}}}$ (Overall = Geometric Mean $\left(\prod \text{SPEC}_i\right)^{1/n}$)
- **Key Effective Addresses:** Indexed $= [R_i] + X$; Relative $= [PC] + X$; Indirect $= [R_i]$.

## 4. Important Diagrams
```text
Endianness (0x12345678):  Big = [12][34][56][78]   |   Little = [78][56][34][12]
Stack (grows down):       Push = Move X, -(SP)     |   Pop    = Move (SP)+, X
```

## 5. Comparison Tables
- **3/2/1/0-Address Formats:** See Section 5.1.
- **All Addressing Modes:** See Section 6.

## 6. Important Technical Points
- **Autodecrement `-(SP)`** decrements *before* accessing memory (matches **Push**); **Autoincrement `(SP)+`** accesses memory *before* incrementing (matches **Pop**).
- **`AShiftR`** preserves the sign bit (for signed division by 2); **`LShiftR`** shifts in `0` (for unsigned division by 2).
- Improving one term in $T = \frac{N \times S}{R}$ can negatively affect another (e.g., complex instructions lower $N$ but raise $S$).

## 7. Frequently Confused Concepts
- **Immediate vs. Direct Addressing:** `#200` means the literal number `200`; `200` (Direct) means the value *stored at memory address `200`*.
- **Logical vs. Arithmetic Right Shift:** `LShiftR` inserts `0` at MSB; `AShiftR` copies the existing MSB sign bit.
- **Call-by-Value vs. Call-by-Reference:** Value passes a copy of data; Reference passes the memory address (pointer) so the subroutine can modify the original.

## 8. Important University Examination Questions
- **Short:** `PC/IR/MAR/MDR`; $T=(N\times S)/R$; Big vs Little Endian; `EA` modes; `LShiftR` vs `AShiftR`; Stack for nesting.
- **Long:** CPU operational concepts; Performance & SPEC; 3/2/1/0-address `C=A+B`; Addressing modes; Subroutines, nesting & stack frames.
- **Numerical:** $T=(N\times S)/R$ speedup; Effective Address evaluation.

## 9. One-Page Rapid Revision
- **CPU Regs:** `PC` (next instr), `IR` (curr instr), `MAR` (addr), `MDR` (data).
- **Performance:** $T = \frac{N \times S}{R}$; SPEC $= T_{\text{ref}}/T_{\text{test}}$ (Geo Mean).
- **Endianness (`0x12345678`):** Big (`12 34 56 78`), Little (`78 56 34 12`). Flags: `N, Z, V, C`.
- **Formats:** 3-addr (`Add A,B,C`), 2-addr (`Move B,C; Add A,C`), 1-addr (`AC`), 0-addr (`Stack`).
- **Modes:** Imm `#v`, Reg `Ri`, Direct `LOC`, Indirect `(Ri)`, Index `X(Ri)`, Rel `X(PC)`, Autoinc `(Ri)+`, Autodec `-(Ri)`.
- **Stack/Subroutines:** Push `-(SP)`, Pop `(SP)+`; Nesting pushes `LR` to stack; Stack Frame uses `FP`.
- **Shifts:** `LShiftR` fills `0`; `AShiftR` copies MSB sign bit; `Rotate` wraps bits around.
