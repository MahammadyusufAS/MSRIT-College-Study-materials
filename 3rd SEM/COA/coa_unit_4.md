# Unit IV: The Memory System & Computer Arithmetic (Multiplication & Division)

> **Subject:** Computer Organization and Architecture (COA)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Carl Hamacher, Zvonko Vranesic, Safwat Zaky — *Computer Organization* (Ch. 5: 5.1, 5.2 [5.2.1, 5.2.2, 5.2.5], 5.3, 5.4, 5.5 [5.5.1]; Ch. 6: 6.3–6.6) & Faculty Reference Slides (`COA_UNIT-4.pptx`)  
> **Navigation:** [Unit III](https://www.google.com/search?q=./coa-unit-3.md) | **Unit IV (Current)**

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Key Diagrams & Problem-Solving |
| :--- | :--- | :--- |
| **1. Memory Basic Concepts** | CPU–Memory connection (`MAR`, `MDR`, `R/W'`, `MFC`), Access/Cycle time, Latency/Bandwidth | CPU–Main Memory block diagram |
| **2. Semiconductor RAM** | Internal Chip Organization ($8\times4$, $1\text{K}\times1$), Static RAM (6T CMOS cell), Structure of Larger Memories | Chip pin-count & $2\text{M}\times32$ expansion design |
| **3. ROMs & Hierarchy** | ROM, PROM, EPROM, EEPROM, Flash Memory; Speed, Size & Cost Hierarchy | Memory Hierarchy pyramid & ROM cell |
| **4. Cache Mapping** | Locality of Reference, Hit/Miss, Write policies, Direct, Associative & Set-Associative Mapping | Physical address bit-splitting & Tag Directory size numericals |
| **5. Multiplication** | Positive Array/Sequential Multiplication, Booth's Algorithm, Bit-Pair Recoding, Carry-Save Addition | Step-by-step Booth & Bit-Pair traces |
| **6. Integer Division** | Restoring Division, Non-Restoring Division | Step-by-step register traces ($A, Q, M$) |

---

# PART A: THE MEMORY SYSTEM

## 1. Basic Concepts (Section 5.1)

The maximum size of main memory is determined by the processor's **addressing scheme**: a **$k$-bit address bus** can address up to **$2^k$ unique memory locations** (e.g., 16-bit $\to 64\text{ K}$, 32-bit $\to 4\text{ G}$, 40-bit $\to 1\text{ T}$), where each location stores a word of **$n$ bits**.

```text
  +---------------+       k-bit Address Bus        +--------------------+
  |   Processor   | =============================> |    Main Memory     |
  |   +-------+   |                                |                    |
  |   |  MAR  |   |       n-bit Data Bus           |  Up to 2^k         |
  |   +-------+   | <============================> |  addressable       |
  |   |  MDR  |   |                                |  locations         |
  |   +-------+   |       Control Lines            |  (Word = n bits)   |
  |               | <==== (R/W', MFC, etc.) =====> |                    |
  +---------------+                                +--------------------+
```

### Key Registers & Control Signals
- **MAR (Memory Address Register):** Holds the $k$-bit address of the memory location to be read or written.
- **MDR (Memory Data Register):** Holds the $n$-bit data being transferred to or from memory.
- **Control Lines:**
  - **`R/W'` (Read/Write):** `1` = Read operation; `0` = Write operation.
  - **`MFC` (Memory Function Completed):** Asserted by memory to signal the processor that the requested Read/Write operation is finished.

### Memory Performance & Classification Terms
- **Memory Access Time:** Time elapsed between the **initiation** of a Read/Write operation and its **completion**.
- **Memory Cycle Time:** Minimum time delay required between the initiation of **two successive** memory operations (always $\ge$ Access Time).
- **Latency vs. Bandwidth:** **Latency** is the initial delay before the first data word arrives; **Bandwidth** is the maximum data transfer rate (bytes/sec).
- **Byte-Addressable vs. Word-Addressable:** Every byte has a unique address (standard in modern CPUs) vs. every multi-byte word has a single address.

---

## 2. Semiconductor RAM Memories (Section 5.2)

### 2.1 Internal Organization of Memory Chips (Section 5.2.1)

Memory cells are arranged in a 2D array where **each cell stores 1 bit**.
- Every **row** of cells forms a **memory word** connected to a common **Word Line** ($W_0, W_1, \dots$).
- Cells in each **column** connect to a **Sense/Write circuit** via **two complementary Bit Lines** ($b$ and $b'$).
- Two essential control pins: **`R/W'`** (specifies Read or Write) and **`CS'` (Chip Select)** (enables one specific chip in a multi-chip system).

```text
           A0..A2  +---------+  W0   [Cell][Cell][Cell][Cell]
          -------> | 3 x 8   |  :      |    |    |    |
                   | Decoder |  W7   [Cell][Cell][Cell][Cell]
                   +---------+         |    |    |    |
                                     [S/W] [S/W] [S/W] [S/W]  <-- R/W', CS'
                                      b3    b2    b1    b0
```

#### External Pin Count Formula (for an $R \times W$ Memory Chip)
$$\text{Total Pins} = \underbrace{\lceil \log_2 R \rceil}_{\text{Address pins}} + \underbrace{W}_{\text{Data pins}} + \underbrace{2}_{\text{R/W' and CS'}} + \underbrace{2}_{\text{Power (}V_{CC}\text{) and Ground}}$$

- **Example 1 ($8 \times 4$ chip):** $3$ address + $4$ data + $2$ control + $2$ power = **$11$ pins**.
- **Example 2 ($256 \times 16$ chip):** $8$ address + $16$ data + $2$ control + $2$ power = **$28$ pins**.
- **2D Square Organization ($1\text{K} \times 1$ chip):** Uses a $32 \times 32$ cell array ($1024$ bits). The 10-bit address is split into a **5-bit Row Address** (to a $5 \times 32$ decoder) and a **5-bit Column Address** (to a $32$-to-$1$ multiplexer/demultiplexer), reducing decoder hardware dramatically.

---

### 2.2 Static Memory — SRAM (Section 5.2.2)

**SRAM (Static RAM)** retains its stored bit indefinitely **as long as power is supplied** (no periodic refresh needed). It uses a **bistable latch (flip-flop)** built from **two cross-coupled CMOS inverters** ($T_3, T_5$ and $T_4, T_6$) plus **two access pass transistors** ($T_1, T_2$) controlled by the **Word Line**—forming a **6-Transistor (6T) CMOS SRAM Cell**.

```text
         Bit line b                                  Bit line b'
             |             V_supply                      |
             |            +----+----+                    |
             |           (T3)      (T4)   (PMOS)         |
             |            |          |                   |
             +---[ T1 ]---+-- X  Y --+---[ T2 ]----------+
             |     |      |    \/    |     |             |
             |     |     (T5)  /\  (T6)   (NMOS)         |
             |     |      |          |     |             |
             |     |     GND        GND    |             |
             |     +------- Word Line -----+             |
```

- **State 1:** $X$ is High (`1`), $Y$ is Low (`0`) $\implies T_3, T_6$ are ON; $T_4, T_5$ are OFF.
- **State 0:** $X$ is Low (`0`), $Y$ is High (`1`) $\implies T_4, T_5$ are ON; $T_3, T_6$ are OFF.
- **Read Operation:** Word line is activated ($= 1$), turning $T_1, T_2$ ON. The Sense/Write circuit reads the voltage difference between $b$ and $b'$.
- **Write Operation:** Sense/Write circuit drives $b$ and $b'$ to the desired bit and its complement (`b=1, b'=0` to write `1`), then activates the Word line to force the latch into that state.
- **Features:** **Very fast** access time (used for **Cache Memory**), simple timing (no refresh), but **high cost** and **lower density** (6 transistors per bit).

> **Additional Knowledge — DRAM & SDRAM (from Faculty Reference Slides):**  
> **Dynamic RAM (DRAM)** stores each bit as electric charge on a **1-transistor, 1-capacitor (1T1C)** cell. Because capacitors leak charge, DRAM requires **periodic refreshing** every few milliseconds, and multiplexes row/column addresses using **`RAS'`** and **`CAS'`** strobes. **SDRAM (Synchronous DRAM)** synchronizes operations with a system clock and uses internal row/column counters for fast burst transfers—forming modern **Main Memory** due to its high density and low cost.

---

### 2.3 Structure of Larger Memories (Section 5.2.5)

Individual memory chips have limited capacity and word width. Larger memory modules are built by combining multiple smaller chips in a 2D grid:
- **Word Width Expansion (Horizontal):** Connect chips in **parallel** sharing the same Address and `CS'` lines, each supplying a slice of the data bus.
- **Word Count / Capacity Expansion (Vertical):** Use high-order address bits fed into an **Address Decoder** to drive the **`CS'` (Chip Select)** pin of each row of chips.

---

#### Solved Problem: Designing a Larger Memory Module

**Problem 1:** Design a **$2\text{M} \times 32$** memory module using **$512\text{K} \times 8$** memory chips.

*Solution:*
1. **Number of Rows (Capacity Expansion):** $\frac{2\text{M}}{512\text{K}} = \frac{2 \times 2^{20}}{512 \times 2^{10}} = \frac{2048\text{K}}{512\text{K}} =$ **$4$ rows**.
2. **Number of Columns (Width Expansion):** $\frac{32\text{ bits}}{8\text{ bits}} =$ **$4$ chips per row**.
3. **Total Chips Required:** $4 \times 4 =$ **$16$ chips**.
4. **Address Bus Splitting:**
   - Total address bits for $2\text{M} = 2^{21}$ words $\implies$ **$21$ address lines** ($A_{20}$–$A_0$).
   - Low-order **$19$ bits** ($A_{18}$–$A_0$, since $512\text{K} = 2^{19}$) connect to **every chip**.
   - High-order **$2$ bits** ($A_{20}, A_{19}$) connect to a **$2 \times 4$ Decoder**, whose 4 outputs drive `CS'` for Rows 0–3.

---

## 3. Read-Only Memories (ROMs) (Section 5.3)

**ROM** is **non-volatile** memory—it retains data when power is turned off (essential for storing boot firmware/BIOS).
- **ROM Cell:** A single transistor $T$ connected to a Word line and Bit line, with a programmable point $P$ to ground. If $P$ is **connected to ground**, activating the Word line pulls the Bit line low (**stores `0`**); if $P$ is **open**, the Bit line stays high (**stores `1`**).

| ROM Type | Programmability & Erasure | Key Characteristics |
| :--- | :--- | :--- |
| **Mask ROM** | Written during chip **manufacturing** | Cannot be modified; cheapest for massive production runs. |
| **PROM** | **One-time user programmable** (burns internal fuses with high-current pulse) | Irreversible; flexible for small batches. |
| **EPROM** | **Erasable via UV light** (trapped charge in special transistor) | Must remove chip from circuit; erases **entire chip** at once. |
| **EEPROM** | **Electrically erasable** and reprogrammable in-circuit | Supports **byte-level selective erasure**; requires multiple voltage levels. |
| **Flash Memory** | **Electrically erasable in blocks** (high-density EEPROM variant) | Single voltage, very high density, low power, shock-resistant (SSDs, USB drives, SD cards); limited write cycles ($\sim 10^6$). |

---

## 4. Speed, Size, and Cost — Memory Hierarchy (Section 5.4)

No single memory technology is simultaneously **fast, huge, and cheap**. Computer systems combine technologies in a **Memory Hierarchy** that exploits **Locality of Reference** to give the illusion of a memory as fast as SRAM and as large/cheap as disk.

```text
        /\         CPU Registers      (Fastest, Highest Cost/bit, Smallest: Bytes)
       /  \        L1 / L2 Cache      (SRAM: ns, High Cost/bit, KB - MB)
      /    \       Main Memory        (DRAM: ~10s of ns, Moderate Cost, GB)
     /______\      Secondary Storage  (SSD / Magnetic Disk: ms, Lowest Cost/bit, TB)
```

---

## 5. Cache Memories & Mapping Functions (Section 5.5.1)

**Cache Memory** is a small, fast **SRAM** buffer placed between the CPU and slower DRAM Main Memory. It works because of **Locality of Reference**:
- **Temporal Locality:** Recently accessed instructions/data (e.g., loop variables) are likely to be accessed again soon.
- **Spatial Locality:** Instructions/data at addresses *near* a recently accessed address (e.g., array elements, sequential code) are likely to be accessed soon $\implies$ fetch an entire **Block** of words on a miss.

### Cache Hit, Miss & Write Policies
- **Cache Hit:** Requested word is in cache $\to$ read directly from cache.
- **Cache Miss:** Requested word is not in cache $\to$ fetch the containing block from main memory into cache (**Load-Through / Early Restart** forwards the requested word to the CPU as soon as it arrives).
- **Write Policies:**
  - **Write-Through:** Updates **both** cache and main memory simultaneously (simple, consistent, slower writes).
  - **Write-Back (Copy-Back):** Updates **only** cache and sets a **Dirty (Modified) bit**; main memory is updated only when that block is evicted.

---

### 5.1 Three Cache Mapping Functions

Let:
- **Main Memory Size ($MS$)** $= 2^{PA}$ bytes $\implies$ **Physical Address ($PA$)** bits $= \log_2(MS)$
- **Cache Size ($CS$)** $= 2^{CA}$ bytes $\implies$ **Cache Address ($CA$)** bits $= \log_2(CS)$
- **Block / Line Size ($BS$)** $= 2^{BO}$ bytes $\implies$ **Block Offset ($BO$)** bits $= \log_2(BS)$
- **Number of Cache Lines ($NL$)** $= \frac{CS}{BS} = 2^{CI}$

#### 1. Direct Mapping
Each main memory block $j$ maps to **exactly one** fixed cache line:
$$\text{Cache Line} = j \bmod NL$$
- **Address Split:** `[ Tag (TB) | Line Number / Cache Index (CI) | Block Offset (BO) ]`
  - $CI = \log_2(NL) = CA - BO$
  - $TB = PA - (CI + BO) = PA - CA$
- **Pros/Cons:** Simplest hardware (only **1 comparator**), low cost; suffers from **conflict misses** if two active blocks map to the same line.

#### 2. Associative (Fully Associative) Mapping
A main memory block can be placed in **any** free cache line.
- **Address Split:** `[ Tag / Block Number (TB) | Block Offset (BO) ]`
  - $TB = PA - BO$ *(no index field!)*
- **Pros/Cons:** Highest flexibility, eliminates conflict misses; **expensive hardware** requiring **$NL$ parallel comparators** to search all tags simultaneously, plus a replacement algorithm (LRU, FIFO, Random) when full.

#### 3. $K$-Way Set-Associative Mapping
A hybrid of Direct and Associative mapping: cache lines are grouped into **$NS = \frac{NL}{K}$ sets** ($K$ lines per set). A block maps to **one fixed set** ($j \bmod NS$), and can occupy **any** of the $K$ lines within that set.
- **Address Split:** `[ Tag (TB) | Set Index (SI) | Block Offset (BO) ]`
  - $SI = \log_2(NS) = CI - \log_2(K)$
  - $TB = PA - (SI + BO)$
- **Pros/Cons:** Balances low conflict misses with reasonable hardware (**$K$ comparators**).

| Feature | Direct Mapped | Fully Associative | $K$-Way Set-Associative |
| :--- | :--- | :--- | :--- |
| **Placement** | 1 fixed line ($j \bmod NL$) | Any line in cache | Any of $K$ lines in set ($j \bmod NS$) |
| **Address Fields** | `Tag \| Line \| Offset` | `Tag \| Offset` | `Tag \| Set \| Offset` |
| **Comparators Needed** | **$1$** | **$NL$** (one per line) | **$K$** |
| **Tag Directory Size** | $NL \times TB$ | $NL \times TB$ | $NL \times TB$ |

---

### 5.2 Solved Problems: Cache Mapping (Matching Faculty PPT)

**Problem 2 (Direct Mapping):**  
Consider a **direct-mapped** cache of size **$16\text{ KB}$** with block size **$256\text{ bytes}$** and main memory of **$128\text{ KB}$**. Find: (a) Physical address bits, (b) Block offset bits, (c) Line number bits, (d) Tag bits, and (e) Tag directory size.

*Solution:*
- $MS = 128\text{ KB} = 2^7 \times 2^{10} = 2^{17}\text{ B} \implies$ **$PA = 17\text{ bits}$**.
- $BS = 256\text{ B} = 2^8\text{ B} \implies$ **$BO = 8\text{ bits}$**.
- $NL = \frac{16\text{ KB}}{256\text{ B}} = \frac{2^{14}}{2^8} = 2^6 = 64\text{ lines} \implies$ **Line Index ($CI$) $= 6\text{ bits}$**.
- **Tag ($TB$)** $= 17 - (6 + 8) =$ **$3\text{ bits}$**.
- **Tag Directory Size** $= NL \times TB = 64 \times 3\text{ bits} = 192\text{ bits} =$ **$24\text{ bytes}$**.

**Problem 3 (Fully Associative Mapping):**  
An **$8\text{ KB}$** fully associative cache has **$32\text{-byte}$** blocks and **$1\text{ GB}$** main memory. Find the tag bits and number/size of comparators.

*Solution:*
- $MS = 1\text{ GB} = 2^{30}\text{ B} \implies PA = 30\text{ bits}$.
- $BS = 32\text{ B} = 2^5\text{ B} \implies BO = 5\text{ bits}$.
- **Tag ($TB$)** $= 30 - 5 =$ **$25\text{ bits}$**.
- $NL = \frac{8\text{ KB}}{32\text{ B}} = \frac{2^{13}}{2^5} = 2^8 = 256\text{ lines} \implies$ **$256$ comparators**, each **$25\text{ bits}$ wide**.

**Problem 4 (2-Way Set-Associative Mapping):**  
A **2-way set-associative** cache ($K = 2$) of size **$16\text{ KB}$** has **$256\text{-byte}$** blocks and **$128\text{ KB}$** main memory. Find Tag bits and Tag directory size.

*Solution:*
- $PA = 17\text{ bits}$, $BO = 8\text{ bits}$, $NL = \frac{2^{14}}{2^8} = 64\text{ lines}$.
- **Number of Sets ($NS$)** $= \frac{NL}{K} = \frac{64}{2} = 32 = 2^5\text{ sets} \implies$ **Set Index ($SI$) $= 5\text{ bits}$**.
- **Tag ($TB$)** $= 17 - (5 + 8) =$ **$4\text{ bits}$**.
- **Tag Directory Size** $= NL \times TB = 64 \times 4\text{ bits} = 256\text{ bits} =$ **$32\text{ bytes}$**.

---

# PART B: COMPUTER ARITHMETIC (MULTIPLICATION & DIVISION)

## 6. Multiplication of Positive Numbers (Section 6.3)

Binary multiplication of two $n$-bit unsigned numbers produces a **$2n$-bit product**. In hardware, a **Sequential Shift-and-Add Multiplier** uses three registers:
- **`M`:** $n$-bit Multiplicand.
- **`Q`:** $n$-bit Multiplier (initially loaded; holds lower $n$ bits of final product).
- **`A`:** $n$-bit Accumulator (initialized to `0`; holds upper $n$ bits of final product), plus a 1-bit carry flip-flop **`C`**.

**Algorithm (Repeat $n$ cycles):**
1. Inspect **`Q_0`** (LSB of `Q`):
   - If $Q_0 = 1$: `C, A = A + M`.
   - If $Q_0 = 0$: Do not add.
2. **Shift Right** the combined `(C, A, Q)` register by 1 bit (inserting `0` into `C`).
3. Repeat for $n$ iterations; final $2n$-bit product is in **`A, Q`**.

---

## 7. Signed Operand Multiplication: Booth's Algorithm (Section 6.4)

**Booth's Algorithm** multiplies **2's complement signed integers** directly (without converting negative numbers to positive) by scanning adjacent multiplier bits **$(Q_0, Q_{-1})$** (where $Q_{-1}$ is an extra 1-bit register initialized to `0`):

| Current Pair $(Q_0, Q_{-1})$ | Action on Accumulator `A` | Shift Step |
| :---: | :--- | :--- |
| **`0 0`** | No arithmetic operation (string of 0s) | **Arithmetic Shift Right (ASR)** `(A, Q, Q_{-1})` |
| **`0 1`** | **`A = A + M`** (end of a string of 1s) | **ASR** `(A, Q, Q_{-1})` |
| **`1 0`** | **`A = A - M`** (start of a string of 1s) | **ASR** `(A, Q, Q_{-1})` |
| **`1 1`** | No arithmetic operation (middle of string of 1s) | **ASR** `(A, Q, Q_{-1})` |

> **Arithmetic Shift Right (ASR):** Shifts all bits right by 1, **preserving (copying) the sign bit $A_{n-1}$** into $A_{n-1}$ so negative partial products stay negative!

---

#### Solved Problem: Booth's Algorithm

**Problem 5:** Multiply **`(+13)` $\times$ `(-6)`** using 5-bit **Booth's Algorithm** ($n = 5$).
- $M = +13 =$ `01101`, $\quad -M = -13 =$ `10011`
- $Q = -6 =$ `11010`, $\quad A =$ `00000`, $\quad Q_{-1} = 0$

| Cycle | Action | `A` | `Q` | $Q_{-1}$ |
| :---: | :--- | :---: | :---: | :---: |
| **Init** | Initial values | `00000` | `11010` | `0` |
| **1** | `Q0 Q-1 = 00` $\to$ Shift only (ASR) | `00000` | `01101` | `0` |
| **2** | `Q0 Q-1 = 10` $\to A = A - M = 10011$<br/>$\to$ ASR | `10011`<br/>`11001` | `01101`<br/>`10110` | `0`<br/>`1` |
| **3** | `Q0 Q-1 = 01` $\to A = A + M = 11001 + 01101 = 00110$<br/>$\to$ ASR | `00110`<br/>`00011` | `10110`<br/>`01011` | `1`<br/>`0` |
| **4** | `Q0 Q-1 = 10` $\to A = A - M = 00011 + 10011 = 10110$<br/>$\to$ ASR | `10110`<br/>`11011` | `01011`<br/>`00101` | `0`<br/>`1` |
| **5** | `Q0 Q-1 = 11` $\to$ Shift only (ASR) | `11101` | `10010` | `1` |

- **Final 10-bit Product (`A, Q`):** `11101 10010`
- **Verification:** `1110110010` in 2's complement $= -128 + 64 + 32 + 16 + 2$? Wait: $-(512 - 434) = -78$! Check: $(+13) \times (-6) = -78$. Exact!

---

## 8. Fast Multiplication (Section 6.5)

### 8.1 Bit-Pair Recoding of Multipliers (Modified Booth)

Standard Booth's algorithm still requires $n$ cycles. **Bit-Pair Recoding** groups the multiplier bits into **overlapping pairs** `(b_{i+1}, b_i | b_{i-1})` (stepping by 2 bits each time), cutting the number of partial products (**summands**) in **half ($\lceil n/2 \rceil$)**!

| $(b_{i+1}, b_i)$ | $b_{i-1}$ | Recoded Multiplier Digit | Action |
| :---: | :---: | :---: | :--- |
| `0 0` | `0` / `1` | **`0`** / **`+1`** | $0$ / $+M$ |
| `0 1` | `0` / `1` | **`+1`** / **`+2`** | $+M$ / $+2M$ (shift left $M$) |
| `1 0` | `0` / `1` | **`-2`** / **`-1`** | $-2M$ / $-M$ |
| `1 1` | `0` / `1` | **`-1`** / **`0`** | $-M$ / $0$ |

- **Example:** 6-bit multiplier `Q = 110101` ($-11$). Pad `0` on right $\to$ pairs `(11|0)`, `(01|1)`, `(01|0)`:
  - `(11|0)` $\to -1$, `(01|1)` $\to +2$, `(01|0)` $\to +1$.
  - Only **3 summands** instead of 6!

### 8.2 Carry-Save Addition (CSA) of Summands

When adding multiple partial products, waiting for carries to ripple across each row is slow. A **Carry-Save Adder (CSA)** takes **three** $n$-bit inputs ($X, Y, Z$) and reduces them in **one Full-Adder delay** into **two** vectors: a **Sum vector ($S$)** and a **Carry vector ($C$)** (shifted left by 1), without propagating carries horizontally. A **Wallace Tree** cascades CSAs until only two vectors remain, then uses a single fast Carry-Lookahead Adder (CLA) at the very end.

---

## 9. Integer Division (Section 6.6)

For unsigned $n$-bit division ($Q \div M$): `A` ($n+1$ bits) is initialized to `0`, `Q` ($n$ bits) holds the **Dividend**, and `M` ($n+1$ bits) holds the **Divisor**.

### 9.1 Restoring Division Algorithm

**Repeat $n$ cycles:**
1. **Shift Left** `(A, Q)` by 1 bit.
2. **`A = A - M`** (subtract divisor).
3. Check sign of `A`:
   - If **`A < 0`** (negative): Set **`Q_0 = 0`**, and **Restore `A = A + M`**.
   - If **`A >= 0`** (non-negative): Set **`Q_0 = 1`**.
4. After $n$ cycles: **Quotient** is in **`Q`**, **Remainder** is in **`A`**.

---

#### Solved Problem: Restoring Division

**Problem 6:** Divide **`8` (`1000`)** by **`3` (`0011`)** using 4-bit **Restoring Division** ($n = 4$).
- $Q = 1000$, $M = 00011$ (5-bit), $-M = 11101$, $A = 00000$.

| Cycle | Operation | `A` (5-bit) | `Q` (4-bit) |
| :---: | :--- | :---: | :---: |
| **Init** | Initial | `00000` | `1000` |
| **1** | Shift Left `AQ`<br/>`A = A - M` (`00001 + 11101 = 11110 < 0`)<br/>Set `Q_0 = 0` & **Restore** `A = A + M` | `00001`<br/>`11110`<br/>`00001` | `000_` -> `0000` |
| **2** | Shift Left `AQ`<br/>`A = A - M` (`00010 + 11101 = 11111 < 0`)<br/>Set `Q_0 = 0` & **Restore** `A = A + M` | `00010`<br/>`11111`<br/>`00010` | `000_` -> `0000` |
| **3** | Shift Left `AQ`<br/>`A = A - M` (`00100 + 11101 = 00001 >= 0`)<br/>Set `Q_0 = 1` (no restore) | `00100`<br/>`00001` | `000_` -> `0001` |
| **4** | Shift Left `AQ`<br/>`A = A - M` (`00010 + 11101 = 11111 < 0`)<br/>Set `Q_0 = 0` & **Restore** `A = A + M` | `00010`<br/>`11111`<br/>`00010` | `001_` -> `0010` |

- **Result:** Quotient **`Q = 0010` (`2`)**, Remainder **`A = 00010` (`2`)**. ($3 \times 2 + 2 = 8$. Exact!)

---

### 9.2 Non-Restoring Division Algorithm

Eliminates the extra `A + M` restore step inside each loop by allowing `A` to remain negative until the next cycle (since $2(A + M) - M = 2A + M$!):

**Repeat $n$ cycles:**
1. Check sign of `A`:
   - If **`A >= 0`**: Shift Left `AQ`, then **`A = A - M`**.
   - If **`A < 0`**: Shift Left `AQ`, then **`A = A + M`**.
2. Set `Q_0`: If new `A >= 0`, set **`Q_0 = 1`**; else set **`Q_0 = 0`**.
3. **Final Correction (after $n$ cycles):** If `A < 0`, perform one final **`A = A + M`** to restore a positive remainder.

---

## 10. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. Distinguish between Memory Access Time and Memory Cycle Time.
2. What is the role of `R/W'` and `MFC` signals?
3. Compare SRAM and DRAM (or SRAM and ROM).
4. Differentiate between PROM, EPROM, EEPROM, and Flash Memory.
5. Define Temporal and Spatial Locality of Reference.
6. Compare Write-Through and Write-Back cache policies.
7. What is the advantage of Bit-Pair Recoding over standard Booth's Algorithm?
8. How does Non-Restoring Division improve on Restoring Division?

### Long-Answer Questions (6–10 Marks)
1. Explain the internal organization of an $8 \times 4$ (or $1\text{K} \times 1$) semiconductor RAM chip with a neat diagram.
2. Draw the 6-transistor CMOS SRAM cell and explain its Read and Write operations.
3. Explain the three Cache Mapping functions (Direct, Associative, Set-Associative) with address bit-splitting diagrams and compare their hardware costs.
4. Explain Booth's Multiplication Algorithm with its recoding rules and trace a signed example.
5. Explain Carry-Save Addition (CSA) for fast multiplication.
6. Write and trace the Restoring and Non-Restoring Integer Division algorithms.

### Numerical / Problem-Solving Questions (5–8 Marks)
1. Design a larger memory module (e.g., $2\text{M} \times 32$) from smaller chips ($512\text{K} \times 8$).
2. Cache mapping numericals: compute Physical Address bits, Block Offset, Line/Set Index, Tag bits, and Tag Directory size for Direct, Associative, and $K$-way Set-Associative caches.
3. Multiply two signed 5-bit numbers using Booth's Algorithm and Bit-Pair Recoding.
4. Divide two 4-bit unsigned numbers using Restoring and Non-Restoring Division.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Memory Basics:** `MAR` ($k$-bit $\to 2^k$ words), `MDR` ($n$-bit), `R/W'`, `MFC`. Access time vs. Cycle time.
- **RAM & Expansion:** Chip array uses Word lines, Bit lines ($b, b'$), Sense/Write, `R/W'`, `CS'`. **SRAM** = 6T CMOS latch (fast, no refresh, cache). Larger memories expand width (parallel chips) and depth (decoder on `CS'`).
- **ROMs & Hierarchy:** **ROM** (mask), **PROM** (fuse), **EPROM** (UV erase), **EEPROM** (electrical byte erase), **Flash** (electrical block erase). Hierarchy: Registers $\to$ L1/L2 Cache (SRAM) $\to$ Main Memory (DRAM) $\to$ Disk.
- **Cache Mapping:** Exploits Temporal & Spatial locality. Write-through vs. Write-back (Dirty bit). **Direct** (`Tag | Line | Offset`, 1 comparator), **Associative** (`Tag | Offset`, $NL$ comparators), **$K$-Way Set-Associative** (`Tag | Set | Offset`, $K$ comparators).
- **Multiplication & Division:** Positive shift-and-add; **Booth's** scans $(Q_0, Q_{-1})$ (`01`$\to +M$, `10`$\to -M$, ASR); **Bit-Pair Recoding** halves summands; **CSA** defers carry propagation. **Restoring Division** restores `A + M` if `A < 0`; **Non-Restoring** shifts first then adds `M` (if `A < 0`) or subtracts `M` (if `A >= 0`), with one final restore if `A < 0`.

## 2. Important Definitions
- **MAR / MDR:** Registers holding the memory address and data word during CPU–memory transfers.
- **MFC (Memory Function Completed):** Control signal confirming memory has completed a read/write.
- **Locality of Reference:** Tendency of programs to access the same (temporal) or nearby (spatial) addresses repeatedly.
- **Dirty Bit:** Flag bit in a Write-Back cache line indicating it was modified and must be written to main memory on eviction.
- **Booth's Algorithm:** Signed 2's-complement multiplication algorithm scanning pairs of multiplier bits to skip runs of `0`s and `1`s.

## 3. Important Formulas and Numerical Concepts
- **Chip Pin Count:** $\lceil \log_2 R \rceil + W + 4$ (`R/W'`, `CS'`, $V_{CC}$, GND).
- **Cache Address Bits:**
  - $PA = \log_2(MS)$, $\quad BO = \log_2(BS)$, $\quad NL = \frac{CS}{BS}$
  - **Direct:** $CI = \log_2(NL)$, $\quad TB = PA - CI - BO$
  - **Associative:** $TB = PA - BO$
  - **$K$-Way Set-Associative:** $NS = \frac{NL}{K}$, $\quad SI = \log_2(NS) = CI - \log_2 K$, $\quad TB = PA - SI - BO$
  - **Tag Directory Size:** $NL \times TB$ (bits).

## 4. Important Diagrams
```text
Direct Mapping:       [    Tag (TB)    | Line Index (CI) | Block Offset (BO) ]
Associative Mapping:  [          Tag (TB)                | Block Offset (BO) ]
Set-Assoc Mapping:    [    Tag (TB)    | Set Index (SI)  | Block Offset (BO) ]
```

## 5. Comparison Tables
- **ROM Types:** Mask ROM vs PROM vs EPROM vs EEPROM vs Flash (Section 3).
- **Cache Mapping:** Direct vs Associative vs $K$-Way Set-Associative (Section 5.1).

## 6. Important Technical Points
- **SRAM** uses **6 transistors/cell** (no refresh); **DRAM** uses **1T + 1C** (needs refresh).
- **Tag Directory Size** always multiplies **Total Cache Lines ($NL$)** $\times$ **Tag Bits ($TB$)**—even in Set-Associative mapping!
- In **Booth's Algorithm**, always use **Arithmetic Shift Right (ASR)** (copy the MSB sign bit).
- In **Non-Restoring Division**, never forget the **final correction** `A = A + M` if `A < 0` after cycle $n$.

## 7. Frequently Confused Concepts
- **Memory Access Time vs. Cycle Time:** Access time is duration of one operation; Cycle time is minimum time between *two consecutive* operations ($\ge$ access time).
- **Write-Through vs. Write-Back:** Write-through writes to cache + RAM immediately; Write-back writes only to cache (sets Dirty bit) until eviction.
- **Restoring vs. Non-Restoring Division:** Restoring fixes negative `A` *inside every cycle*; Non-restoring leaves `A` negative and adds `M` on the *next* cycle (fixing only once at the end if needed).

## 8. Important University Examination Questions
- **Short:** Access vs Cycle time; `R/W'` & `MFC`; SRAM vs DRAM; EPROM vs EEPROM vs Flash; Temporal/Spatial locality; Write-through vs Write-back; Bit-pair advantage.
- **Long:** $8\times4$ / $1\text{K}\times1$ chip org; 6T SRAM cell; 3 Cache mapping functions; Booth's algorithm; CSA; Restoring & Non-Restoring division.
- **Numerical:** Memory expansion ($2\text{M}\times32$); Cache bit-splitting & Tag Directory size; Booth & Bit-Pair traces; Restoring & Non-Restoring division traces.

## 9. One-Page Rapid Revision
- **Memory Basics:** $k$-bit `MAR` $\to 2^k$ words; $n$-bit `MDR`; `R/W'` (`1`=R, `0`=W); `MFC`.
- **SRAM (6T CMOS):** Cross-coupled inverters + $T_1, T_2$; fast, no refresh, cache.
- **Expansion:** Width = parallel chips; Depth = high-order bits $\to$ decoder $\to$ `CS'`.
- **ROMs:** PROM (fuse), EPROM (UV), EEPROM (elec. byte), Flash (elec. block).
- **Cache ($PA = \log_2 MS$, $BO = \log_2 BS$, $NL = CS/BS$):**
  - *Direct:* `Tag | Line (log2 NL) | BO` ($1$ comp).
  - *Assoc:* `Tag | BO` ($NL$ comps).
  - *$K$-Way:* `Tag | Set (log2(NL/K)) | BO` ($K$ comps). Tag Dir $= NL \times TB$.
- **Booth's:** Scan $(Q_0, Q_{-1})$: `00/11` $\to$ ASR; `01` $\to A+M$, ASR; `10` $\to A-M$, ASR.
- **Division:** Restoring (`A-M`; if `<0`, `Q0=0` & `A+M`); Non-Restoring (if `A>=0`: shift, `A-M`; if `A<0`: shift, `A+M`; final `A+M` if `A<0`).
