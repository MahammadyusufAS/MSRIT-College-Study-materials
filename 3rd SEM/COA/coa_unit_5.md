# Unit V: Basic Processing Unit & Pipelining

> **Subject:** Computer Organization and Architecture (COA)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Carl Hamacher, Zvonko Vranesic, Safwat Zaky — *Computer Organization* (Ch. 7: 7.1–7.5.1; Ch. 8: 8.1–8.3) & Faculty Reference Slides (`unit 5- Basic Processing Unit.ppt`, `unit 5- Pipelining.ppt`)  
> **Navigation:** [Unit III](https://www.google.com/search?q=./coa-unit-3.md) | [Unit IV](https://www.google.com/search?q=./coa-unit-4.md) | **Unit V (Current)**

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Key Diagrams & Problem-Solving |
| :--- | :--- | :--- |
| **1. Fundamental Concepts** | Fetch/Execute cycle, Single-Bus Datapath, Register Gating, ALU Ops, Memory Read (`MDR`, `MFC`) | Single-bus datapath, `MDR` 4-port gating, Read timing |
| **2. Instruction Execution** | Complete Control Sequence for `Add (R3), R1`, Unconditional & Conditional Branch Execution | Step-by-step control sequences (`Step 1–7`, `Step 1–5`) |
| **3. Multiple Bus Organization** | 3-Bus Datapath (`Bus A, B, C`), `Incrementer`, Control Sequence for `Add R4, R5, R6` | 3-bus datapath & 4-step execution comparison |
| **4. Control Unit Design** | Hard-Wired Control (Step/Instr Decoders, Encoder, `Z_in` & `End` logic) vs. Microprogrammed Control (`CW`, Control Store, $\mu\text{PC}$) | Hard-wired gate logic & Microinstruction binary table |
| **5. Pipelining Basics** | 2-Stage & 4-Stage Pipelines (`F, D, E, W`), Role of Cache Memory, Pipeline Performance & Speedup | Pipeline timing grids, Speedup & Stall cycle numericals |
| **6. Pipeline Hazards** | Data Hazards (Operand Forwarding, Compiler `NOP`/Scheduling, Side Effects) & Instruction Hazards (Branch Penalty, Prefetch Queue, Delayed Branch, Static Branch Prediction) | Stalled vs. Forwarded timing, Delayed branch loop reordering |

---

# PART A: BASIC PROCESSING UNIT (CHAPTER 7)

## 1. Fundamental Concepts (Section 7.1)

To execute a program, the CPU repeatedly performs two phases for each instruction:
1. **Fetch Phase:** Read the instruction from memory at `PC` into the Instruction Register (`IR <- [[PC]]`), and increment `PC` (`PC <- [PC] + 4` for 32-bit byte-addressable memory).
2. **Execution Phase:** Carry out the operation specified in `IR` using elementary **register transfers**, **ALU operations**, and **memory reads/writes**.

### 1.1 Single-Bus Datapath Organization

All registers (`PC`, `MAR`, `MDR`, `Y`, `Z`, `IR`, `R0..R(n-1)`, `TEMP`) and the ALU share **one internal processor bus**.

```text
  Memory Bus <==> [MAR]  [MDR] <==> +---+
                   ^       ^        | I |
                   |       |        | n | <==> [PC]
                   +-------+------->| t | <==> [IR] ---> [Decoder & Control]
                                    | e | <==> [R0 .. R(n-1)]
           [Constant 4]             | r | <==> [TEMP]
                |                   | n |
           +----v----+              | a |
    [Y] -->|   MUX   |              | l |
     ^     +----+----+              |   |
     |          | A                 | B |
     |     +----v----+              | u |
     |     |   ALU   |<----- B -----| s |
     |     +----+----+              |   |
     |          |                   |   |
     +----------+-------> [Z] ----->+---+
```

- **Register Input/Output Gating:** Each register $R_i$ connects to the bus via two control switches: **`R_i_in`** (loads bus data into $R_i$ on clock edge) and **`R_i_out`** (drives $R_i$'s contents onto the bus via tri-state buffers).
- **Why `Y` and `Z` Registers Exist:** Because the **ALU is combinational** (has no internal storage) and **only one value can be on the single internal bus at a time**, `Y` latches one ALU operand beforehand, `MUX` selects `Y` or `Constant 4` for input `A`, the bus supplies input `B`, and `Z` latches the ALU result before driving it back onto the bus.

#### Performing an ALU Operation (`Add R1, R2, R3`)
1. `R1_out, Y_in` *(Move `[R1]` into `Y`)*
2. `R2_out, SelectY, Add, Z_in` *(Put `[R2]` on bus, select `Y`, add, store in `Z`)*
3. `Z_out, R3_in` *(Move sum from `Z` into `R3`)*

### 1.2 Fetching a Word from Memory (`Move (R1), R2`)

`MDR` has **four** control signals: `MDR_in`, `MDR_out` (internal bus) and `MDR_inE`, `MDR_outE` (external memory bus). Because memory speed varies (cache hit vs. miss), the CPU uses **`WMFC` (Wait for Memory Function Completed)**:
1. `MAR <- [R1]` (`R1_out, MAR_in`) and assert `Read`.
2. Wait for **`MFC`** from memory (`WMFC`); load data from memory bus into `MDR` (`MDR_inE` active during read).
3. `R2 <- [MDR]` (`MDR_out, R2_in`).

---

## 2. Execution of a Complete Instruction (Section 7.2)

### 2.1 Control Sequence for `Add (R3), R1`
*(Adds the contents of the memory location pointed to by `R3` to `R1`, storing the result in `R1`.)*

| Step | Action (Control Signals Asserted) | Purpose |
| :---: | :--- | :--- |
| **1** | `PC_out, MAR_in, Read, Select4, Add, Z_in` | **Fetch:** Put `PC` in `MAR`, start `Read`, compute `PC + 4` in `Z`. |
| **2** | `Z_out, PC_in, Y_in, WMFC` | Update `PC <- PC + 4` (and `Y`), wait for memory `MFC`. |
| **3** | `MDR_out, IR_in` | Load fetched instruction into `IR` (end of Fetch). |
| **4** | `R3_out, MAR_in, Read` | **Execute:** Put pointer `[R3]` in `MAR`, start operand `Read`. |
| **5** | `R1_out, Y_in, WMFC` | Move `[R1]` to `Y` while waiting for operand `MFC`. |
| **6** | `MDR_out, SelectY, Add, Z_in` | Add fetched operand (`MDR`) + `[R1]` (`Y`), store in `Z`. |
| **7** | `Z_out, R1_in, End` | Store sum in `R1`, signal `End` (resets step counter). |

### 2.2 Execution of Branch Instructions

- **Unconditional Branch:** Replaces `PC` with `PC + Offset` (where `PC` already holds `PC + 4` from Step 2):
  - **Steps 1–3:** Same instruction fetch (`Y` already holds updated `PC` from Step 2!).
  - **Step 4:** `Offset-field-of-IR_out, SelectY, Add, Z_in`
  - **Step 5:** `Z_out, PC_in, End`
- **Conditional Branch (`Branch<0`):** Tests condition code flag `N` at Step 4. If `N = 0` (condition false), assert **`End` immediately** at Step 4; if `N = 1`, proceed to Steps 4–5 to update `PC`.

---

## 3. Multiple-Bus Organization (Section 7.3)

A single bus forces sequential data transfers (taking 7 steps for `Add (R3), R1`). A **3-Bus Organization** (`Bus A`, `Bus B`, `Bus C`) with a **dual-port Register File** and a dedicated **`Incrementer`** for `PC` executes register operations in **a single clock cycle**:

```text
  Bus A    Bus B                                  Bus C
    |        |      +-------------+                 ^
    |        +----->| Incrementer |                 |
    |        |      +------+------+                 |
    |<-------+-------------| [PC] |<----------------+
    |<-------+------| Register File |<--------------+
    |        |      +-------------+                 |
    +--->[MUX]---> [A]                              |
             |      |   ALU   |---- [R] ----------->+
             +-----> [B]                            |
```

#### Control Sequence for `Add R4, R5, R6` (3-Bus Organization)

| Step | Action | Purpose |
| :---: | :--- | :--- |
| **1** | `PC_out, R=B, MAR_in, Read, IncPC` | Send `PC` via `Bus B` through ALU (`R=B`) to `MAR`, start `Read`, increment `PC`. |
| **2** | `WMFC` | Wait for memory instruction fetch. |
| **3** | `MDR_outB, R=B, IR_in` | Move instruction from `MDR` via `Bus B` to `IR` via `Bus C`. |
| **4** | `R4_outA, R5_outB, SelectA, Add, R6_in, End` | Read `R4` & `R5` simultaneously onto `Bus A` & `Bus B`, add, write to `R6` via `Bus C`! |

---

## 4. Hard-Wired Control (Section 7.4)

To generate control signals in the exact step order, **Hard-Wired Control** uses combinational logic gates driven by:
1. **Control Step Counter** + **Step Decoder** ($T_1, T_2, \dots, T_n$) driven by the Clock (`CLK`).
2. **Instruction Decoder** ($INS_1, INS_2, \dots, INS_m$) decoding `IR`.
3. **Condition Codes** (`N, Z, V, C`) and **External Inputs** (`MFC`, `INTR`).

```text
  [CLK] --> [Step Counter] --> [Step Decoder (T1..Tn)] --+
                                                         v
  [IR] ---> [Instr Decoder (INS1..INSm)] ---------> [ ENCODER ] --> Control Signals
                                                         ^          (Z_in, PC_in,
  [Condition Codes & External Inputs] -------------------+           Run, End -> Reset)
```

#### Boolean Logic Synthesis Examples (Single-Bus)
- **`Z_in`** is asserted at Step 1 (all instructions), Step 6 of `ADD`, Step 4 of `BR`, etc.:
  $$Z_{\text{in}} = T_1 + T_6 \cdot \text{ADD} + T_4 \cdot \text{BR} + \dots$$
- **`End`** resets the step counter:
  $$\text{End} = T_7 \cdot \text{ADD} + T_5 \cdot \text{BR} + (T_5 \cdot N + T_4 \cdot \overline{N}) \cdot \text{BRN} + \dots$$

- **Pros/Cons:** **Very fast** execution, but **rigid**—changing or adding instructions requires redesigning physical gate wiring.

---

## 5. Microprogrammed Control — Microinstructions (Section 7.5.1)

**Microprogrammed Control** replaces fixed combinational logic with a software-like **Control Store (ROM)** holding **Microroutines** (sequences of **Microinstructions**, each outputting one **Control Word `CW`**).

| $\mu$-Instr | `PC_in` | `PC_out` | `MAR_in` | `Read` | `MDR_out` | `IR_in` | `Y_in` | `Select` | `Add` | `Z_in` | `Z_out` | `R1_out` | `R1_in` | `R3_out` | `WMFC` | `End` |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **1** | `0` | `1` | `1` | `1` | `0` | `0` | `0` | `1` | `1` | `1` | `0` | `0` | `0` | `0` | `0` | `0` |
| **2** | `1` | `0` | `0` | `0` | `0` | `0` | `1` | `0` | `0` | `0` | `1` | `0` | `0` | `0` | `1` | `0` |
| **3** | `0` | `0` | `0` | `0` | `1` | `1` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `0` |
| **4** | `0` | `0` | `1` | `1` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `1` | `0` | `0` |
| **5** | `0` | `0` | `0` | `0` | `0` | `0` | `1` | `0` | `0` | `0` | `0` | `1` | `0` | `0` | `1` | `0` |
| **6** | `0` | `0` | `0` | `0` | `1` | `0` | `0` | `0` | `1` | `1` | `0` | `0` | `0` | `0` | `0` | `0` |
| **7** | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `0` | `1` | `0` | `1` | `0` | `0` | `1` |

#### Organization Supporting Conditional Branching
- **`IR`** feeds the **Starting & Branch Address Generator**, which loads the starting address of the instruction's microroutine into the **$\mu\text{PC}$ (Microprogram Counter)**.
- **Clock** increments $\mu\text{PC}$ sequentially through the **Control Store**, outputting each `CW`.
- To handle conditional instructions (like `Branch<0` at address `25: If N=0, branch to 0`), **Condition Codes**, **External Inputs**, and branch-address bits from the `CW` feed back into the **Starting & Branch Address Generator** to modify $\mu\text{PC}$.

### Comparison: Hard-Wired vs. Microprogrammed Control

| Feature | Hard-Wired Control | Microprogrammed Control |
| :--- | :--- | :--- |
| **Implementation** | Combinational logic gates & flip-flops | Control Store (ROM) + $\mu\text{PC}$ |
| **Speed** | **Faster** (no control-store lookup delay) | Slower (must read `CW` from Control Store) |
| **Flexibility** | Low (hard to modify) | **High** (update microcode in Control Store) |
| **Best Suited For** | **RISC** processors | **CISC** processors with complex instructions |

---

# PART B: PIPELINING (CHAPTER 8)

## 6. Basic Concepts of Pipelining (Section 8.1)

**Pipelining** overlaps the execution of multiple instructions in an assembly-line fashion. Just as pipelining 4 laundry loads (Wash 30m, Dry 40m, Fold 20m) cuts total time from **6 hours** (sequential) to **3.5 hours** (overlapped), a **4-stage instruction pipeline** splits execution into:
- **`F` (Fetch):** Fetch instruction from cache.
- **`D` (Decode):** Decode instruction & read register operands.
- **`E` (Execute):** Perform ALU operation.
- **`W` (Write):** Write result back to register file.

**Interstage Buffers (`B1, B2, B3`)** sit between adjacent stages to hold intermediate results cleanly across clock edges:

```text
  Clock Cycle:   1     2     3     4     5     6     7
  I1:          [ F1 ][ D1 ][ E1 ][ W1 ]
  I2:                [ F2 ][ D2 ][ E2 ][ W2 ]
  I3:                      [ F3 ][ D3 ][ E3 ][ W3 ]
  I4:                            [ F4 ][ D4 ][ E4 ][ W4 ]
```

### 6.1 Role of Cache Memory (Section 8.1.1)
Every pipeline stage is designed to complete in **one clock cycle** (whose period is set by the slowest stage). Fetching an instruction directly from slow main memory takes tens of clock cycles, which would stall the `F` stage and make pipelining useless. **On-chip Instruction & Data Caches** supply 1-cycle access, making pipelining practical.

### 6.2 Pipeline Performance & Hazards (Section 8.1.2)
- **Key Rule:** Pipelining **does not reduce the latency of a single instruction**; it increases **instruction throughput** (instructions completed per second).
- **Ideal Speedup ($S$):** For $k$ balanced stages and $N$ instructions:
  $$\text{Sequential Time} = N \cdot k \text{ cycles}, \qquad \text{Pipelined Time} = k + (N - 1) \text{ cycles}$$
  $$S = \frac{N \cdot k}{k + N - 1} \xrightarrow{N \to \infty} k$$
- **Why Speedup < $k$ in Practice:**
  1. Unbalanced stage durations (e.g., an `E` stage taking 3 cycles stalls following instructions).
  2. Time to fill and drain the pipeline.
  3. **Pipeline Hazards** (any condition causing a stall / **bubble**):
     - **Data Hazard:** Needed source/destination operand is not yet ready.
     - **Instruction (Control) Hazard:** Delay in fetching the next instruction (cache miss or branch).
     - **Structural Hazard:** Two instructions need the same hardware resource simultaneously (e.g., `Load` needing a Memory stage `M` while another instruction uses memory/register write port).

---

#### Solved Problem: Pipeline Stall Cycles (Faculty PPT Quiz)

**Problem 1:** Four instructions ($I_1$–$I_4$) execute in a 4-stage pipeline (`F, D, E, W`). Instruction $I_2$ takes **2 clock cycles** in the `E` stage; all other stages take 1 cycle. Draw the pipeline diagram and find total clock cycles needed.

*Solution:*
```text
  Cycle:   1    2    3    4    5    6    7    8
  I1:     [F1] [D1] [E1] [W1]
  I2:          [F2] [D2] [E2  E2] [W2]
  I3:               [F3] [D3] [--] [E3] [W3]   <-- 1 stall cycle (--)
  I4:                    [F4] [--] [D4] [E4] [W4]
```
- **Total Clock Cycles = `8` cycles** (vs. 7 cycles without the stall).

---

## 7. Data Hazards (Section 8.2)

A **Data Hazard** occurs when two instructions share a data dependency and overlapping them would produce an incorrect result (e.g., **RAW — Read After Write**):
```text
  I1: Mul R2, R3, R4    (Writes R4 in W1 at Cycle 4)
  I2: Add R5, R4, R6    (Reads R4 in D2 at Cycle 3 -- BEFORE W1!)
```
Without mitigation, `I2` must **stall** in `D2` until `W1` completes (2 stall cycles).

### Mitigation Techniques
1. **Operand Forwarding (Hardware Bypassing):** Add multiplexing paths that **forward the ALU output (`RSLT` register)** directly back to the ALU's input registers (`SRC1`/`SRC2`) at the start of the next cycle—eliminating the stall without waiting for `W1`!
   ```text
     [SRC1, SRC2] ---> [ E: ALU ] ---> [ RSLT ] ---> [ W: Register File ]
          ^                                |
          +------ Forwarding Path ---------+
   ```
2. **Software Handling (Compiler):** If hardware forwarding isn't available (or for a Load-Use delay), the compiler inserts **`NOP`** instructions or **reorders** independent instructions into the stall slots.
3. **Side Effects:** Instructions that implicitly modify unlisted registers or **condition code flags** (e.g., `Add R1, R3` followed by `AddWithCarry R2, R4`) create hidden dependencies; pipelined ISAs minimize side effects.

---

## 8. Instruction (Control) Hazards (Section 8.3)

An **Instruction Hazard** occurs whenever the stream of fetched instructions is interrupted—by an **Instruction Cache Miss** or a **Branch Instruction** (~20% of dynamic instructions).

### 8.1 Unconditional Branches & Branch Penalty
In a 4-stage pipeline, if `I2` is an unconditional branch to `I_k`:
- If the branch target address is computed in **`E2`**, instructions `I3` and `I4` have already been fetched/decoded and must be **flushed (`X`)** $\implies$ **2-cycle branch penalty**.
- **Reducing Penalty:** Compute the branch target address earlier in the **`D` (Decode) stage** $\implies$ only `I3` is flushed (**1-cycle penalty**).

### 8.2 Instruction Queue & Prefetching
Placing an **Instruction Queue** between the Fetch unit (`F`) and Decode/Dispatch unit (`D`) allows `F` to prefetch instructions ahead of `D`, absorbing brief cache/branch fetch delays without stalling `D, E, W`.

### 8.3 Conditional Branches: Delayed Branch & Branch Prediction

Conditional branches depend on the result/flags of a preceding instruction. Two key techniques reduce their penalty:

1. **Delayed Branch (Compiler Technique):**
   The instruction immediately following a branch (**delay slot**) is *always* fetched and executed whether the branch is taken or not. The compiler moves a useful independent instruction into this slot:
   ```text
   Original Loop:                 Reordered (Delayed Branch):
   LOOP: Shift_left R1            LOOP: Decrement R2
         Decrement R2                   Branch=0 LOOP
         Branch=0 LOOP                  Shift_left R1   <-- Delay slot (always runs!)
   NEXT: Add R1, R3               NEXT: Add R1, R3
   ```

2. **Branch Prediction (Hardware/Static):**
   Instead of stalling, the CPU **predicts** the branch outcome and **speculatively executes** along the predicted path (without committing results to registers/memory until the branch is verified; if mispredicted, flush `X` and refetch):
   - **Static Prediction:** Always predict **not-taken** (continue sequential fetch), or predict **taken** for backward branches (loops) and **not-taken** for forward branches, or use a compiler-set **prediction bit** in the opcode.

---

## 9. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. Why are `Y` and `Z` registers needed in a single-bus processor organization?
2. What is the function of `MDR_inE`, `MDR_outE`, and `WMFC`?
3. Compare Hard-Wired Control and Microprogrammed Control.
4. Define Control Word, Microinstruction, and Control Store.
5. Why is Cache Memory essential for an instruction pipeline?
6. Define Structural, Data, and Instruction (Control) Hazards.
7. What is Operand Forwarding?
8. Explain Delayed Branching with a short loop example.

### Long-Answer Questions (6–10 Marks)
1. Draw the single-bus organization of a processor datapath and write the complete control sequence for `Add (R3), R1`.
2. Draw the 3-bus processor organization and write the control sequence for `Add R4, R5, R6`.
3. Explain Hard-Wired Control Unit organization with a block diagram and derive the logic for `Z_in` and `End`.
4. Explain Microprogrammed Control Unit organization supporting conditional branching.
5. Explain a 4-stage instruction pipeline (`F, D, E, W`) and discuss how Data Hazards are resolved using Operand Forwarding and Compiler Scheduling.
6. Explain Instruction (Control) Hazards caused by branches, and describe Branch Penalty reduction, Delayed Branching, and Branch Prediction.

### Numerical / Timing Questions (5–8 Marks)
1. Compute pipeline speedup and total clock cycles for $N$ instructions in a $k$-stage pipeline with stalls.
2. Draw the pipeline timing diagram for instructions with multi-cycle `E` stages or RAW data dependencies (with and without forwarding).

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Basic Processing Unit:** Fetch (`IR <- [[PC]]`, `PC <- [PC]+4`) + Execute. **Single-bus** uses `Y`, `MUX (4/Y)`, `ALU`, `Z`, and 4-port `MDR` with `WMFC`. **`Add (R3), R1`** takes 7 steps. **3-Bus (`A, B, C`)** + `Incrementer` executes `Add R4, R5, R6` in 4 steps.
- **Control Units:** **Hard-wired** uses Step Counter/Decoder ($T_i$), Instruction Decoder ($INS_j$), Condition Codes $\to$ Encoder (fast, rigid; e.g., $Z_{\text{in}} = T_1 + T_6\cdot\text{ADD} + T_4\cdot\text{BR}$). **Microprogrammed** stores `CW`s in a **Control Store** addressed by $\mu\text{PC}$, supporting conditional branches via feedback to the Branch Address Generator (flexible, slower).
- **Pipelining:** 4 stages (`F, D, E, W`) separated by interstage buffers (`B1–B3`). **Cache** enables 1-cycle fetch. Improves **throughput**, not single-instruction latency; ideal speedup $= k$.
- **Hazards:** **Structural** (resource conflict), **Data** (RAW dependency; fixed by **Operand Forwarding** or compiler `NOP`/reordering; beware **side effects**), **Instruction/Control** (cache miss or branches; fixed by computing target in `D` stage, **Instruction Queue**, **Delayed Branch**, and **Branch Prediction**).

## 2. Important Definitions
- **WMFC (Wait for Memory Function Completed):** Control step causing the CPU to wait until memory asserts `MFC`.
- **Control Word (CW):** A binary word whose bits represent the active control signals in one microinstruction step.
- **Pipeline Bubble (Stall):** An idle clock cycle inserted into a pipeline stage to resolve a hazard.
- **Operand Forwarding:** Hardware bypass feeding an ALU result directly to the next instruction's ALU input before register write-back.
- **Delay Slot:** The instruction slot immediately following a branch instruction that executes regardless of branch outcome.

## 3. Important Formulas and Numerical Concepts
- **Single-Instruction Fetch:** `IR <- [[PC]]`, `PC <- [PC] + 4`
- **Hard-Wired Equations:**
  - $Z_{\text{in}} = T_1 + T_6 \cdot \text{ADD} + T_4 \cdot \text{BR} + \dots$
  - $\text{End} = T_7 \cdot \text{ADD} + T_5 \cdot \text{BR} + (T_5 \cdot N + T_4 \cdot \overline{N}) \cdot \text{BRN} + \dots$
- **Ideal Pipeline Cycles ($k$ stages, $N$ instructions):** $T_{\text{pipe}} = k + (N - 1)$
- **Pipeline Speedup:** $S = \frac{N \cdot k}{k + N - 1}$ (approaches $k$ for large $N$).

## 4. Important Diagrams
```text
4-Stage Pipeline:  [F] --> [B1] --> [D] --> [B2] --> [E] --> [B3] --> [W]
Forwarding Path:   [RSLT after E] ====> [MUX at ALU input before E]
```

## 5. Comparison Tables
- **Hard-Wired vs. Microprogrammed Control:** See Section 5.
- **Single-Bus vs. 3-Bus Execution:** Single-bus needs 3 steps just for `Add R1, R2, R3`; 3-bus does `Add R4, R5, R6` in **1 step** (Step 4).

## 6. Important Technical Points
- `MDR` needs **4 gating signals**: `MDR_in`, `MDR_out` (CPU bus) and `MDR_inE`, `MDR_outE` (Memory bus).
- In **Unconditional Branch**, `Y` already holds `PC + 4` from Step 2, so Step 4 immediately adds `Offset + Y`.
- Computing branch target in **`D` stage** instead of **`E` stage** cuts the branch penalty from **2 cycles to 1 cycle**.
- Speculative execution along a predicted branch must **never** update registers/memory until the branch condition is confirmed.

## 7. Frequently Confused Concepts
- **Pipeline Latency vs. Throughput:** Pipelining does **not** make one instruction finish faster (latency stays $\ge k$ cycles); it increases **throughput** (completions/sec).
- **Data Hazard vs. Structural Hazard:** Data hazard = dependency on a value not yet produced; Structural hazard = two instructions fighting for the same hardware unit.
- **Hard-Wired vs. Microprogrammed:** Hard-wired = fast hardware gates (RISC); Microprogrammed = flexible Control Store ROM (CISC).

## 8. Important University Examination Questions
- **Short:** Role of `Y`/`Z`; `WMFC`; Hard-wired vs Microprogrammed; `CW`/Control Store; Role of Cache; 3 Hazard types; Forwarding; Delayed Branch.
- **Long:** Single-bus `Add (R3), R1`; 3-bus `Add R4, R5, R6`; Hard-wired logic (`Z_in`, `End`); Microprogrammed conditional branching; 4-stage pipeline + Data/Control hazards.
- **Numerical:** Pipeline speedup & total cycles with multi-cycle `E` or RAW stalls.

## 9. One-Page Rapid Revision
- **Single-Bus:** `Y` + `MUX(4/Y)` + `ALU` + `Z`; 4-port `MDR` + `WMFC`. `Add (R3), R1` = 7 steps; Uncond. Branch = 5 steps.
- **3-Bus (`A, B, C`):** Dual-port RegFile + `Incrementer`; `Add R4, R5, R6` = 4 steps (`R4_outA, R5_outB, SelectA, Add, R6_in, End`).
- **Control Unit:** *Hard-wired* ($T_i$, $INS_j$, flags $\to$ gates; fast, rigid) vs *Microprogrammed* (`CW` in Control Store, $\mu\text{PC}$; flexible, slower).
- **Pipelining (`F, D, E, W`):** Cache gives 1-cycle `F`; $T = k + N - 1$, $S_{\max} = k$. Increases **throughput**, not single-instruction latency.
- **Hazards:** *Structural* (resource clash) | *Data* (RAW $\to$ **Operand Forwarding** `RSLT`$\to$`ALU`, compiler `NOP`/reorder, avoid side effects) | *Control* (Branches $\to$ target in `D` stage, **Instruction Queue**, **Delayed Branch** slot, **Static Prediction**).
