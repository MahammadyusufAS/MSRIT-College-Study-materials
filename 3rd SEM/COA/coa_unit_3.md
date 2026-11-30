# Unit III: Input/Output Organization & Computer Arithmetic

> **Subject:** Computer Organization and Architecture (COA)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Carl Hamacher, Zvonko Vranesic, Safwat Zaky — *Computer Organization* (Ch. 4: 4.1, 4.2, 4.4, 4.5, 4.7.1; Ch. 2: 2.1; Ch. 6: 6.1, 6.2) & Faculty Reference Slides (`unit 3-io organization.ppt`)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Key Diagrams & Problem-Solving |
| :--- | :--- | :--- |
| **1. Accessing I/O Devices** | Single-bus architecture, Memory-Mapped vs. Isolated I/O, I/O Interface Circuit, Program-Controlled I/O | Bus & I/O Interface block diagram |
| **2. Interrupts** | Interrupt Hardware, Enabling/Disabling Interrupts, Handling Multiple Devices (Polling, Vectored, Priority, Daisy Chain) | ISR flow, Priority Arbitration & Daisy Chain diagrams |
| **3. Direct Memory Access (DMA)** | DMA Controller, Cycle Stealing vs. Burst Mode, Centralized & Distributed Bus Arbitration | Centralized (`BR`/`BG`/`BBSY`) & Distributed (`ARB0–3`) arbitration traces |
| **4. Buses & PCI Interface** | Synchronous Bus (single & multi-cycle), Asynchronous Bus (full handshake), PCI Bus signals & Read operation | Timing diagrams for Sync, Async, and PCI Read |
| **5. Numbers & Signed Arithmetic** | Number Representation (SM, 1's, 2's Comp.), Positive Addition, Signed Add/Sub, Overflow | Step-by-step 2's complement & overflow problems |
| **6. Fast Adders** | Ripple-Carry Adder, Adder-Subtractor Circuit, Carry-Lookahead Adder (CLA) | $G_i, P_i$ equations & gate-delay comparisons |

---

# PART A: INPUT AND OUTPUT ORGANIZATION

## 1. Accessing I/O Devices (Section 4.1)

A computer system connects the **Processor**, **Main Memory**, and **multiple I/O devices** using a shared **System Bus** consisting of three sets of lines: **Address lines**, **Data lines**, and **Control lines**.

```text
  +-------------+         +-------------+
  |  Processor  |         |   Memory    |
  +------+------+         +------+------+
         |                       |
  =======+===========+===========+===========+=======  System Bus (Address, Data, Control)
                     |                       |
              +------+------+         +------+------+
              | I/O Device 1|   ...   | I/O Device n|
              +-------------+         +-------------+
```

Each I/O device is assigned a **unique address**. To access a device, the processor places its address on the address lines; the target device recognizes its address and responds to the read/write control signals.

### 1.1 Memory-Mapped I/O vs. I/O-Mapped (Isolated) I/O

| Feature | Memory-Mapped I/O | I/O-Mapped (Isolated) I/O |
| :--- | :--- | :--- |
| **Address Space** | I/O devices and main memory **share the same** address space. | I/O devices and main memory have **separate** address spaces. |
| **Instructions Used** | Any standard memory instruction (`LOAD`, `STORE`, `MOVE`) can access I/O. | Requires **special I/O instructions** (e.g., `IN`, `OUT`). |
| **Control Signals** | Same `MemRead` / `MemWrite` signals. | Dedicated `IORead` / `IOWrite` control lines (or an `M/IO#` pin). |
| **Software Complexity** | Simpler software; full addressing modes available. | Separate I/O instruction set. |
| **Address Range Impact** | Reduces available memory address space slightly. | Full memory address space remains available. |

### 1.2 I/O Interface Circuit

An I/O device connects to the bus through an **I/O interface circuit** containing three functional blocks:
1. **Address Decoder:** Monitors the address lines and enables the interface when its unique address appears.
2. **Control Circuits:** Interpret Read/Write commands and coordinate timing with the bus.
3. **Data and Status Registers:**
   - **Data Register (`DATAIN` / `DATAOUT`):** Temporarily holds data being transferred to/from the processor.
   - **Status Register:** Holds status flags (e.g., `SIN` = keyboard data ready, `SOUT` = display ready, `IRQ` = interrupt request).

```text
  =================================================  Address Lines
         |
         v
  +--------------+   +---------------+   +----------------------+
  |   Address    |   |    Control    |   |   Data & Status      |  <==> Data Lines
  |   Decoder    |   |   Circuits    |   |      Registers       |
  +--------------+   +---------------+   +----------------------+
                           ^                     ^
                           |                     |
                     +-----+---------------------+-----+
                     |           I/O Device            |
                     +---------------------------------+
```

### 1.3 Program-Controlled I/O (Polling)

Because I/O devices are orders of magnitude slower than the processor, synchronization is required. In **Program-Controlled I/O**, the processor **repeatedly checks (polls)** the device's status flag in a tight wait loop until the device is ready, wasting valuable CPU cycles. Two superior alternatives are **Interrupts** and **DMA**.

---

## 2. Interrupts (Section 4.2)

Instead of the CPU wasting time polling a slow device, an **interrupt** allows the I/O device to **alert the processor** by asserting a hardware control signal (**Interrupt-Request line, `INTR`**) only when it becomes ready.

### 2.1 Interrupt Hardware & Working Mechanism (Section 4.2.1)

```text
  Program 1 (Main)                    Interrupt Service Routine (ISR)
  +--------------+                    +-----------------------------+
  | Instr 1      |                    | Save additional registers   |
  | ...          |                    | Service the I/O device      |
  | Instr i      |--- Interrupt ----->| Restore registers           |
  | Instr i+1    |<-- Return (RETI) --| Return-from-interrupt       |
  | ...          |                    +-----------------------------+
  +--------------+
```

1. **Interrupt Request:** While executing instruction $i$, an I/O device asserts `INTR`.
2. **Finish Current Instruction:** The processor completes instruction $i$ before responding.
3. **Save Context:** The processor saves the **Program Counter (`PC = i + 1`)** and **Processor Status Register (`PS`)** onto the **stack** (minimal automatic save to keep **interrupt latency** low).
4. **Interrupt Acknowledge:** The processor informs the device that its request is recognized—either via an explicit **`INTA` (Interrupt-Acknowledge)** control signal or implicitly by reading/writing the device's data register.
5. **Execute ISR:** Control transfers to the **Interrupt Service Routine (ISR)**.
6. **Return:** The `Return-from-interrupt` (`RETI`) instruction restores `PS` and `PC`, resuming Program 1 at instruction $i + 1$.

> **Interrupt Latency:** The delay between the time an interrupt request is received and the start of execution of the ISR. Saving only minimal registers (`PC` and `PS`) in hardware minimizes interrupt latency; any extra registers used by the ISR are saved explicitly by software at the start of the ISR.

#### Subroutine vs. Interrupt Service Routine (ISR)

| Feature | Subroutine | Interrupt Service Routine (ISR) |
| :--- | :--- | :--- |
| **Initiation** | Explicitly called by software (`CALL` instruction). | Triggered asynchronously by a hardware/external event. |
| **Relation to Program** | Performs a task required by the calling program. | May have nothing in common with the interrupted program (can belong to different users). |
| **State Saved** | Usually only return address (`PC`). | Must save `PC`, **condition code flags (`PS`)**, and any shared registers. |

### 2.2 Enabling and Disabling Interrupts (Section 4.2.2)

Uncontrolled interrupts can disrupt critical code or cause an ISR to be interrupted repeatedly by the same device. Processors control interrupts at **two levels**:
1. **Device Level:** Each I/O device interface has an **Interrupt-Enable (`IE`) bit**. Setting `IE = 1` allows the device to assert `INTR`.
2. **Processor Level:** The Processor Status (`PS`) register has a global **Interrupt-Enable bit** (controlled via machine instructions like `Interrupt-enable` and `Interrupt-disable`, or a **priority threshold**).
   - *Preventing re-interruption by the same device:* The first instruction of an ISR can be `Interrupt-disable` (or hardware clears the `IE` bit automatically on entry), and the last instruction before `RETI` is `Interrupt-enable`.

> **Additional Knowledge — Exceptions (from Faculty Reference Slides):**  
> An **exception** is any event that causes an interruption of normal execution. Alongside I/O interrupts, exceptions include:
> - **Error Recovery:** Hardware/arithmetic errors (e.g., division by zero, memory parity error) where the current instruction usually *cannot* finish.
> - **Debugging:** **Trace mode** (exception after every instruction) and **Breakpoints** (exception at user-selected addresses).
> - **Privilege Exception:** Attempting to execute a supervisor-only **privileged instruction** (like changing processor priority) in user mode triggers a switch to supervisor mode.

### 2.3 Handling Multiple Devices (Section 4.2.3)

When multiple I/O devices share the bus, four key questions arise: *(1) Which device interrupted? (2) Which ISR should run? (3) Can a device interrupt an active ISR? (4) How to break simultaneous ties?*

#### 1. Identifying the Interrupting Device
- **Polling Scheme (Shared `INTR` line):** All devices share one `INTR` line. The ISR polls the `IRQ` bit in each device's status register in order; the first device with `IRQ = 1` is serviced. *Simple, but slow if many devices exist.*
- **Vectored Interrupts:** The interrupting device identifies itself directly by placing a **4-to-8-bit interrupt vector code** onto the data bus when `INTA` is asserted. The processor uses this vector to look up the ISR's starting address in an **Interrupt Vector Table**—eliminating polling delay.

#### 2. Interrupt Nesting & Priority Structure
- Devices are assigned **priority levels** (e.g., disk/network > keyboard > printer).
- The processor itself has a **current priority level** stored in the `PS` register (modifiable only in supervisor mode).
- While executing an ISR for device $D$, the processor raises its priority to $D$'s level. Only a device with **strictly higher priority** can interrupt the running ISR (**interrupt nesting**).

#### 3. Simultaneous Requests: Hardware Priority & Daisy Chain

1. **Separate `INTR` / `INTA` Lines (Priority Arbitration):**
   Each device has its own `INTR_i` and `INTA_i` line connected to a **priority arbitration circuit** inside the processor.

```text
  +-------------+   INTR1 .. INTRp    +----------+       +----------+
  |  Processor  |<--------------------| Device 1 |  ...  | Device p |
  | [Priority   |-------------------->|          |  ...  |          |
  |  Arbiter]   |   INTA1 .. INTAp    +----------+       +----------+
  +-------------+
```

2. **Daisy Chain Scheme (Shared `INTR`, Chained `INTA`):**
   Devices share a single `INTR` line, while `INTA` passes serially from the processor through `Device 1` $\to$ `Device 2` $\to \dots \to$ `Device n`.
   - If `Device 1` did *not* request an interrupt, it forwards `INTA` to `Device 2`.
   - If `Device 1` *did* request an interrupt, it blocks `INTA` and places its vector on the bus.
   - **Priority Rule:** The device **electrically closest to the processor** has the **highest priority**.

```text
  +-----------+   INTR (Shared)   +----------+    +----------+    +----------+
  | Processor |<------------------| Device 1 |----| Device 2 |----| Device n |
  |           |--- INTA --------->|          |--->|          |--->|          |
  +-----------+                   +----------+    +----------+    +----------+
```

3. **Combined Priority + Daisy Chain:** Devices are grouped by priority level; each group has its own `INTR_k`/`INTA_k` pair, and devices within a group are daisy-chained.

---

## 3. Direct Memory Access (DMA) (Section 4.4)

### 3.1 Concept & Working Mechanism

For high-speed block transfers (e.g., disk drives, network interfaces), interrupting the CPU for every single byte/word is far too slow. **Direct Memory Access (DMA)** uses a dedicated **DMA Controller** to transfer blocks of data **directly between an I/O device and Main Memory** without continuous CPU intervention.

#### DMA Controller Registers
To initiate a transfer, the processor writes three parameters to the DMA controller:
1. **Starting Memory Address Register:** Base address in RAM for the transfer.
2. **Word Count Register:** Number of words to transfer (decremented after each word).
3. **Control & Status Register:** Direction of transfer (Read/Write), `Start` bit, `IRQ` flag, and `Done` flag.

**Transfer Lifecycle:**
1. Processor programs the DMA controller and continues executing other tasks.
2. DMA controller requests the system bus, generates memory addresses and read/write signals for each word, increments the address, and decrements the word count.
3. When `Word Count == 0`, the DMA controller **raises an interrupt** to notify the processor that the block transfer is complete.

#### Modes of DMA Transfer
- **Cycle Stealing:** The DMA controller has higher priority than the CPU and "steals" individual memory bus cycles intermittently while the CPU runs.
- **Block (Burst) Mode:** The DMA controller acquires exclusive control of the bus and transfers an entire block of data continuously before releasing the bus.

### 3.2 Bus Arbitration

Because both the **Processor** and **DMA Controllers** need to initiate transfers on the shared system bus, only **one Bus Master** may control the bus at any instant. **Bus Arbitration** is the process of selecting the next bus master.

#### A. Centralized Bus Arbitration

A single **Bus Arbiter** (often inside the processor) manages three control lines:
- **$\overline{\text{BR}}$ (Bus Request):** Asserted (active low) by any DMA controller requesting the bus.
- **`BG1`, `BG2` (Bus Grant):** Daisy-chained from the arbiter through DMA controllers (`BG1` $\to$ DMA1 $\to$ `BG2` $\to$ DMA2).
- **$\overline{\text{BBSY}}$ (Bus Busy):** Active low; `0` means bus is busy, `1` means bus is free.

```text
  +-----------+   <--- BR (Shared, Active Low) -----------------+
  | Processor |   <--- BBSY (Shared, Active Low) ---------------+
  | (Arbiter) |--- BG1 ---> [ DMA 1 ] --- BG2 ---> [ DMA 2 ] ---+
  +-----------+
```

**Sequence of Events (DMA 2 requesting the bus):**
1. DMA 2 asserts $\overline{\text{BR}}$ (pulls it low).
2. Arbiter asserts `BG1` (goes high).
3. DMA 1 does not need the bus, so it forwards `BG1` as `BG2` to DMA 2.
4. Once current bus master finishes and releases $\overline{\text{BBSY}}$ (goes high), DMA 2 asserts $\overline{\text{BBSY}}$ (pulls low) and becomes **Bus Master**.
5. When done, DMA 2 releases $\overline{\text{BBSY}}$ and control returns to the processor.

#### B. Distributed Bus Arbitration

Eliminates the central arbiter for higher reliability. All devices share **5 arbitration lines**: 4 open-collector ID lines ($\overline{\text{ARB3}}$–$\overline{\text{ARB0}}$) and a $\overline{\text{Start-Arbitration}}$ line.
- Each device has a unique **4-bit ID** (`0` to `15`). Higher ID = higher priority.
- The bus lines form a **logical OR** of all active IDs placed on them.
- Each requesting device compares the bus pattern against its own ID **from MSB to LSB**; if it detects a `1` on a bit where its own ID has `0`, it stops driving that bit and all lower bits (`0`s).

---

#### Solved Problem: Distributed Bus Arbitration

**Problem 1 (From Faculty Reference Slides):**  
Device A (`ID = 5`, binary `0101`) and Device B (`ID = 6`, binary `0110`) request the bus simultaneously. Trace the distributed arbitration process and determine the winner.

*Solution:*
1. Both devices assert $\overline{\text{Start-Arbitration}}$ and place their IDs on `ARB3..ARB0`:
   - Device A places `0101`; Device B places `0110`.
2. **Logical-OR on the bus:** `0101 OR 0110 = 0111`.
3. **Compare from MSB (`bit 3`) to LSB (`bit 0`):**
   - `bit 3`: Bus `0`, A `0`, B `0` (tie).
   - `bit 2`: Bus `1`, A `1`, B `1` (tie).
   - `bit 1`: Bus `1`, A has `0` (**mismatch!**), B has `1`.
   - Device A drops out at `bit 1` and drives `0` on `bit 1` and all lower bits, transmitting `0100`.
4. **New Logical-OR on the bus:** `0100 OR 0110 = 0110`.
5. `0110` matches **Device B's ID (`6`)** $\implies$ **Device B wins arbitration** and becomes bus master.

---

## 4. Buses (Section 4.5)

A **bus protocol** defines the rules governing when devices place addresses, data, and control signals on the bus. Timing schemes fall into two categories: **Synchronous** and **Asynchronous**.

### 4.1 Synchronous Bus

All devices derive timing from a **common Bus Clock**.

#### Single-Cycle Synchronous Read
- **$t_0$:** Master places Address + Read command on the bus.
- **$t_1$:** Addressed slave decodes address and places Data on data lines.
- **$t_2$:** Master **strobes** (latches) Data into its input buffer.
- *Timing Constraints:*
  - $t_1 - t_0 \ge \text{Max propagation delay} + \text{Address decode time}$.
  - $t_2 - t_1 \ge \text{Max propagation delay} + \text{Master buffer setup time}$.
- *Limitation:* Clock period $t_2 - t_0$ must accommodate the **slowest device** on the bus, forcing fast devices to run slowly. Also, the master blindly assumes data is valid at $t_2$.

#### Multi-Cycle Synchronous Bus (with `Slave-ready`)
Uses a high-frequency clock and a **`Slave-ready`** control line so data transfers span multiple clock cycles and adjust dynamically to slave speed.

### 4.2 Asynchronous Bus

Removes the shared clock entirely, replacing it with a **full 4-edge handshake** using two control lines: **`Master-ready`** and **`Slave-ready`**.

```text
  Address/Cmd :  ___/===================================\___
  Master-ready:  ________/===================\______________
  Slave-ready :  _______________/===================\_______
  Data        :  _______________/===================\_______
                 t0     t1      t2           t3     t4  t5
```

- **$t_0$:** Master places Address and Command on the bus.
- **$t_1$:** Master asserts **`Master-ready`** (waited $t_1 - t_0$ to deskew address lines).
- **$t_2$:** Slave decodes address, places Data on bus, and asserts **`Slave-ready`**.
- **$t_3$:** Master sees `Slave-ready`, strobes Data, and deasserts **`Master-ready`**.
- **$t_4$:** Master removes Address and Command from the bus.
- **$t_5$:** Slave sees `Master-ready` drop to `0`, removes Data, and deasserts **`Slave-ready`**.

### Comparison: Synchronous vs. Asynchronous Bus

| Feature | Synchronous Bus | Asynchronous Bus |
| :--- | :--- | :--- |
| **Timing Reference** | Common **Bus Clock** | **Handshake** (`Master-ready`, `Slave-ready`) |
| **Device Speed Flexibility** | Fixed to slowest device (unless `Slave-ready` added) | **Automatically adapts** to any device speed |
| **Transfer Rate** | **Faster** (1 round-trip delay per transfer) | Slower (2 round-trip delays for full handshake) |
| **Clock Skew Issue** | Yes (limits maximum bus length) | **None** (self-timed) |

---

## 5. Standard I/O Interfaces — PCI Bus (Section 4.7.1)

The **PCI (Peripheral Component Interconnect)** bus (introduced in 1992) is a high-speed, processor-independent, **plug-and-play** expansion bus designed primarily for **burst data transfers**.

### Key Architectural Features
1. **Multiplexed Address/Data (`AD`) Lines:** Uses 32 (or 64) shared `AD` lines. The address is placed on `AD` for **only 1 clock cycle**, freeing those same lines to transfer burst data in subsequent cycles (dramatically reducing pin count and cost).
2. **Three Independent Address Spaces:** **Memory**, **I/O**, and **Configuration** (each device has a small Configuration ROM read during boot using `IDSEL#` for plug-and-play setup).
3. **Terminology:** Bus master = **Initiator**; addressed responder = **Target**.

### Essential PCI Bus Signals

| Signal | Direction / Width | Function |
| :--- | :--- | :--- |
| **`CLK`** | System clock | 33 MHz or 66 MHz clock synchronizing all transactions. |
| **`FRAME#`** | Initiator $\to$ Bus | Active low; indicates the start and duration of a transaction. |
| **`AD[31:0]`** | Bidirectional (32/64) | Multiplexed Address (cycle 1) and Data (subsequent cycles). |
| **`C/BE#[3:0]`** | Initiator $\to$ Bus | Command (cycle 1: Read/Write) and Byte-Enable (subsequent cycles). |
| **`IRDY#`** | Initiator $\to$ Target | **Initiator Ready** (ready to send/receive data). |
| **`TRDY#`** | Target $\to$ Initiator | **Target Ready** (data valid on Read, or ready to accept on Write). |
| **`DEVSEL#`** | Target $\to$ Initiator | **Device Select**; target asserts to claim the address. |
| **`IDSEL#`** | System $\to$ Device | **Initialization Device Select**; used during boot configuration. |

### PCI Read Transaction Timing
1. **Cycle 1 (Address Phase):** Initiator asserts `FRAME#`, places Address on `AD`, and Read Command on `C/BE#`.
2. **Cycle 2 (Turnaround):** `AD` floats (high-Z) for 1 cycle; `C/BE#` switches to Byte-Enable; Target asserts `DEVSEL#`.
3. **Cycles 3–6 (Data Phase):** Both `IRDY#` and `TRDY#` are asserted low; one 32-bit word is transferred per clock (`#1, #2, #3, #4`). Initiator deasserts `FRAME#` one cycle before the last word (`#4`) to signal completion.

---

# PART B: COMPUTER ARITHMETIC

## 6. Numbers, Arithmetic Operations & Characters (Section 2.1)

### 6.1 Number Representation (Section 2.1.1)

For an $n$-bit binary integer $B = b_{n-1} b_{n-2} \dots b_1 b_0$:
- **Unsigned Integer Range:** $0$ to $2^n - 1$.
- **Signed Integer Representations** (MSB $b_{n-1}$ is the **sign bit**: `0` = positive, `1` = negative):

| Representation | Rule for Negative Numbers (`-X`) | $n$-Bit Range | Zeros |
| :--- | :--- | :--- | :--- |
| **Sign-and-Magnitude** | Flip MSB ($b_{n-1} = 1$); magnitude bits unchanged. | $-(2^{n-1}-1)$ to $+(2^{n-1}-1)$ | Two (`+0`, `-0`) |
| **1's Complement** | Invert every bit of $+X$ (bitwise NOT). | $-(2^{n-1}-1)$ to $+(2^{n-1}-1)$ | Two (`0000`, `1111`) |
| **2's Complement** | Take **1's complement of $+X$ and add `1`**. | **$-2^{n-1}$ to $+(2^{n-1}-1)$** | **Unique (`0000`)** |

> **Why 2's Complement is Universal:** It has a **single representation for zero**, covers one extra negative number ($-2^{n-1}$), and uses the **exact same addition hardware** for both positive and negative numbers!

- **Character Representation (ASCII):** Standard 7-bit ASCII encodes 128 characters (`'0'` = `0x30` = `48`, `'A'` = `0x41` = `65`, `'a'` = `0x61` = `97`), stored in 8-bit bytes.

### 6.2 Addition of Positive Numbers (Section 2.1.2)

Single-bit binary addition produces a **Sum ($s_i$)** and **Carry-out ($c_{i+1}$)**:
$$s_i = x_i \oplus y_i \oplus c_i$$
$$c_{i+1} = x_i y_i + x_i c_i + y_i c_i$$

- **Half Adder (HA):** Adds 2 bits ($x_i, y_i$) without carry-in: $s = x \oplus y$, $c = xy$.
- **Full Adder (FA):** Adds 3 bits ($x_i, y_i, c_i$) using the equations above.

### 6.3 Addition & Subtraction of Signed Numbers (Section 2.1.3 & 6.1)

In **2's complement** arithmetic:
1. **Addition:** Add $X + Y$ bit-by-bit including sign bits; **discard any carry-out** beyond the MSB.
2. **Subtraction ($X - Y$):** Compute **$X + (-Y)$**, where $-Y$ is the 2's complement of $Y$ ($\overline{Y} + 1$).
3. **Sign Extension:** To extend an $n$-bit 2's complement number to $m$ bits ($m > n$), replicate the **sign bit ($b_{n-1}$)** into all new upper bit positions (e.g., 4-bit `-3` = `1101` $\to$ 8-bit `11111101`).

### 6.4 Overflow in Integer Arithmetic (Section 2.1.4)

**Overflow** occurs when the true arithmetic result falls outside the representable $n$-bit range ($[-2^{n-1}, +2^{n-1}-1]$).
- **Rule 1 (Sign Rule):** Overflow occurs **if and only if** two numbers with the **same sign** are added and the result has the **opposite sign** (adding numbers of *opposite* signs can **never** overflow).
- **Rule 2 (Hardware Carry Rule):**
  $$V = c_n \oplus c_{n-1}$$
  Where $c_{n-1}$ is the carry **into** the sign bit and $c_n$ is the carry **out of** the sign bit.

---

#### Solved Problems: Signed Arithmetic & Overflow

**Problem 2 (4-Bit 2's Complement Operations, Range `[-8, +7]`):**
1. **$(+3) + (+4)$:** `0011 + 0100 = 0111` ($+7$). $c_3 = 0, c_4 = 0 \implies V = 0 \oplus 0 = 0$ (**No overflow**).
2. **$(+5) + (+4)$:** `0101 + 0100 = 1001` ($-7$!). Two positives gave a negative! $c_3 = 1, c_4 = 0 \implies V = 1 \oplus 0 = 1$ (**Overflow!**).
3. **$(-6) - (+4) = (-6) + (-4)$:**  
   `-6` = `1010`, `-4` = `1100`.  
   `1010 + 1100 = (1) 0110` ($+6$!). Two negatives gave a positive! $c_3 = 0, c_4 = 1 \implies V = 0 \oplus 1 = 1$ (**Overflow!**).

---

## 7. Hardware Adder-Subtractor & Design of Fast Adders (Sections 6.1 & 6.2)

### 7.1 $n$-Bit Ripple-Carry Adder-Subtractor (Section 6.1)

Cascading $n$ Full Adders creates an **$n$-bit Ripple-Carry Adder**. Adding an `Add/Sub` control line with $n$ **XOR gates** turns it into a combined **Adder-Subtractor**:
- When **`Add/Sub = 0`:** $y_i \oplus 0 = y_i$ and $c_0 = 0 \implies S = X + Y$.
- When **`Add/Sub = 1`:** $y_i \oplus 1 = \overline{y_i}$ (1's complement) and $c_0 = 1$ (adds $+1$) $\implies S = X + \overline{Y} + 1 = X - Y$.

```text
  Add/Sub ----+------------------+------------------+
              |                  |                  |
            (XOR) y_{n-1}      (XOR) y_1          (XOR) y_0
              |                  |                  |
          +---v---+          +---v---+          +---v---+
   c_n <--|  FA   |<-- ... --|  FA   |<-- c_1 --|  FA   |<-- c_0 = Add/Sub
          +-------+          +-------+          +-------+
              |                  |                  |
           s_{n-1}              s_1                s_0
```

**Delay Limitation of Ripple-Carry Adder:** Each Full Adder must wait for the carry from the previous stage. For an $n$-bit ripple-carry adder (2 gate delays per carry stage), total carry propagation delay is **$2n$ gate delays** ($O(n)$—too slow for 32/64-bit CPUs).

---

### 7.2 Design of Fast Adders: Carry-Lookahead Adder (CLA) (Section 6.2)

A **Carry-Lookahead Adder (CLA)** eliminates ripple delay by computing all carries **in parallel** using two intermediate functions of inputs $x_i, y_i$:
- **Carry Generate ($G_i$):** $G_i = x_i y_i$ *(stage $i$ generates a carry regardless of $c_i$)*.
- **Carry Propagate ($P_i$):** $P_i = x_i \oplus y_i$ *(or $x_i + y_i$; stage $i$ passes $c_i$ through to $c_{i+1}$)*.

The carry-out equation becomes:
$$c_{i+1} = G_i + P_i c_i$$

#### Expanding for a 4-Bit CLA (All Carries Computed in Constant Time!)
- $c_1 = G_0 + P_0 c_0$
- $c_2 = G_1 + P_1 G_0 + P_1 P_0 c_0$
- $c_3 = G_2 + P_2 G_1 + P_2 P_1 G_0 + P_2 P_1 P_0 c_0$
- $c_4 = G_3 + P_3 G_2 + P_3 P_2 G_1 + P_3 P_2 P_1 G_0 + P_3 P_2 P_1 P_0 c_0$

**Gate Delay Analysis (4-Bit CLA):**
1. **1 gate delay** to compute all $G_i, P_i$ simultaneously.
2. **2 gate delays** (AND-OR two-level logic) to compute all carries $c_1, c_2, c_3, c_4$ simultaneously.
3. **1 XOR delay** to compute sums $s_i = P_i \oplus c_i$.
- **Total = 4 gate delays** regardless of $n=4$ (vs. $2(4)+1 = 9$ gate delays for a 4-bit ripple-carry adder). For wider adders (16-bit or 64-bit), 4-bit CLA blocks are grouped hierarchically with second-level group $G^*, P^*$ logic, achieving **$O(\log n)$** delay.

---

## 8. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. Differentiate between Memory-Mapped I/O and Isolated I/O.
2. What is interrupt latency? How do processors minimize it?
3. Compare a Subroutine and an Interrupt Service Routine (ISR).
4. Distinguish between Cycle Stealing and Burst Mode in DMA.
5. Compare Synchronous and Asynchronous buses.
6. What is the advantage of multiplexed `AD` lines on the PCI bus?
7. State the two conditions for Overflow in 2's complement arithmetic.
8. Define Generate ($G_i$) and Propagate ($P_i$) in a Carry-Lookahead Adder.

### Long-Answer Questions (6–10 Marks)
1. Explain Interrupt Hardware and how multiple interrupting devices are handled using Polling, Vectored Interrupts, Priority Arbitration, and Daisy Chaining.
2. Explain DMA operation with a block diagram, and trace both Centralized and Distributed Bus Arbitration.
3. Draw and explain the timing diagram of an Asynchronous Bus Read/Write handshake (`t0`–`t5`).
4. Explain PCI Bus signals and trace a PCI Read operation with a timing diagram.
5. Design and explain an $n$-bit Binary Adder-Subtractor with overflow detection.
6. Derive the Carry-Lookahead Adder equations for 4 bits and compare its delay with a Ripple-Carry Adder.

### Numerical / Problem-Solving Questions (5–8 Marks)
1. Trace Distributed Bus Arbitration for two or more competing device IDs.
2. Perform 2's complement addition/subtraction and check for overflow ($V = c_n \oplus c_{n-1}$).
3. Compute $G_i, P_i$, and lookahead carries $c_1$–$c_4$ for two 4-bit binary inputs.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Accessing I/O:** Shared bus (Address, Data, Control). **Memory-mapped I/O** shares address space (standard `LOAD/STORE`) vs **Isolated I/O** (separate `IN/OUT`). Interface has Address Decoder, Control Circuits, Data/Status Registers. Polling wastes CPU cycles.
- **Interrupts:** Device asserts `INTR`; CPU finishes current instruction, saves `PC` + `PS` on stack, sends `INTA`, runs **ISR**, returns via `RETI`. Enabled/disabled via device `IE` bit and `PS` register. Multiple devices handled via **Polling**, **Vectored Interrupts**, **Priority Structure** (nesting), and **Daisy Chain** (closest = highest priority).
- **DMA & Arbitration:** DMA controller transfers blocks directly between I/O and RAM (registers: Start Address, Word Count, Control/Status), raising an interrupt when done. Modes: **Cycle Stealing** vs **Burst**. **Centralized Arbitration** (`BR`, daisy-chained `BG`, `BBSY`) vs **Distributed Arbitration** (4-bit IDs on `ARB0–3`, logical-OR, MSB-to-LSB comparison).
- **Buses & PCI:** **Synchronous** (common clock, fast, fixed to slowest device) vs **Asynchronous** (`Master-ready`/`Slave-ready` 4-edge handshake, adapts to any speed). **PCI Bus**: 33/66 MHz, multiplexed `AD[31:0]`, `FRAME#`, `C/BE#`, `IRDY#`, `TRDY#`, `DEVSEL#`, `IDSEL#` (plug-and-play Config ROM).
- **Arithmetic & Fast Adders:** 2's complement range $[-2^{n-1}, +2^{n-1}-1]$, unique zero, subtraction via $X + \overline{Y} + 1$. Overflow $V = c_n \oplus c_{n-1}$ (same-sign inputs give opposite-sign output). **Adder-Subtractor** uses XOR gates + `Add/Sub` line. **CLA** uses $G_i = x_i y_i$, $P_i = x_i \oplus y_i$, $c_{i+1} = G_i + P_i c_i$ for constant/logarithmic carry delay.

## 2. Important Definitions
- **Interrupt Latency:** Time between receiving an interrupt request and starting execution of the ISR.
- **Daisy Chain:** Hardware priority scheme where `INTA` propagates serially from device to device; electrically closest device has highest priority.
- **DMA (Direct Memory Access):** Block data transfer between I/O and memory managed by a DMA controller without continuous CPU involvement.
- **Bus Master:** The device currently authorized to initiate data transfers on the bus.
- **Overflow:** Arithmetic error when a signed result falls outside $[-2^{n-1}, +2^{n-1}-1]$.

## 3. Important Formulas and Numerical Concepts
- **2's Complement Range ($n$-bit):** $-2^{n-1}$ to $+(2^{n-1} - 1)$
- **Overflow Detection:** $V = c_n \oplus c_{n-1}$
- **Full Adder:** $s_i = x_i \oplus y_i \oplus c_i$, $\quad c_{i+1} = x_i y_i + x_i c_i + y_i c_i$
- **CLA Functions:** $G_i = x_i y_i$, $\quad P_i = x_i \oplus y_i$ (or $x_i + y_i$), $\quad c_{i+1} = G_i + P_i c_i$

## 4. Important Diagrams
```text
Daisy Chain:    [CPU] --INTA--> [Dev 1] --> [Dev 2] --> [Dev n]  (Shared INTR back to CPU)
Adder-Sub:      y_i XOR (Add/Sub) --> Full Adder (c_0 = Add/Sub), Overflow V = c_n XOR c_{n-1}
Async Bus:      t0(Addr) -> t1(M-ready=1) -> t2(Data+S-ready=1) -> t3(M-ready=0) -> t4(Addr off) -> t5(S-ready=0)
```

## 5. Comparison Tables
- **Memory-Mapped vs Isolated I/O:** See Section 1.1.
- **Synchronous vs Asynchronous Bus:** See Section 4.2.
- **SM vs 1's Comp vs 2's Comp:** See Section 6.1.

## 6. Important Technical Points
- **Cycle Stealing** interleaves DMA with CPU bus access; **Burst Mode** locks the bus for the whole block.
- In **Distributed Arbitration**, a higher 4-bit ID always wins (`ARB` lines carry logical-OR).
- **PCI** holds the address on `AD` for **1 clock cycle** only, then uses `AD` for burst data.
- Adding two numbers of **opposite signs** can **never** cause overflow.

## 7. Frequently Confused Concepts
- **Polling vs. Vectored Interrupt:** Polling checks every device's `IRQ` bit in software; Vectored Interrupt lets the device send its ISR vector ID directly over the bus.
- **Cycle Stealing vs. Burst Mode:** Cycle stealing takes one bus cycle at a time; Burst mode holds the bus continuously for the entire block.
- **Carry-Out ($c_n$) vs. Overflow ($V$):** In 2's complement, a carry-out $c_n = 1$ is **normal** and discarded—overflow is specifically $V = c_n \oplus c_{n-1}$.

## 8. Important University Examination Questions
- **Short:** Memory-mapped vs Isolated; Interrupt latency; Cycle stealing vs Burst; Sync vs Async bus; PCI `AD` multiplexing; Overflow rule; CLA $G_i, P_i$.
- **Long:** Multiple-device interrupts (Polling, Vectored, Daisy Chain); DMA + Centralized/Distributed Arbitration; Async handshake timing; PCI Read timing; Adder-Subtractor; 4-bit CLA derivation.
- **Numerical:** Distributed arbitration trace; 2's complement + overflow check; 4-bit CLA carry calculation.

## 9. One-Page Rapid Revision
- **I/O Access:** Bus (Addr/Data/Ctrl); Memory-mapped (shared space, `LOAD/STORE`) vs Isolated (`IN/OUT`); Interface = Addr Decoder + Ctrl + Data/Status Regs.
- **Interrupts:** Finish current instr $\to$ push `PC, PS` $\to$ `INTA` $\to$ ISR $\to$ `RETI`. Multiple devices: Polling (slow), Vectored (device sends ID), Priority Nesting (`PS` level), Daisy Chain (closest = highest).
- **DMA:** CPU sets Start Addr, Word Count, Ctrl $\to$ DMA transfers $\to$ interrupts CPU when `Count=0`. Modes: Cycle Stealing / Burst. Arbitration: Centralized (`BR/BG/BBSY`) or Distributed (4-bit ID ORed, highest ID wins).
- **Buses & PCI:** Sync (common clock) vs Async (`Master-ready`/`Slave-ready` handshake). PCI: `CLK`, `FRAME#`, multiplexed `AD`, `C/BE#`, `IRDY#`, `TRDY#`, `DEVSEL#`, `IDSEL#`.
- **Arithmetic:** 2's comp $= \overline{Y}+1$, range $[-2^{n-1}, 2^{n-1}-1]$. Overflow $V = c_n \oplus c_{n-1}$. Adder-Subtractor (`XOR` + `c_0 = Add/Sub`). CLA: $G_i = x_i y_i$, $P_i = x_i \oplus y_i$, $c_{i+1} = G_i + P_i c_i$ (4 gate delays for 4-bit).
