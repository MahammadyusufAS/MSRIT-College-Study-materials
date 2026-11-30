# Unit II: Digital Transmission (Line Coding), Error Detection (CRC) & Multiple Access

> **Subject:** Computer Networks
>
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)
>
> **Navigation:** [Unit I](https://www.google.com/search?q=./unit-1.md) | **Unit II (Current)** | [Unit III](https://www.google.com/search?q=./unit-3.md) | [Unit IV](https://www.google.com/search?q=./unit-4.md) | [Unit V](https://www.google.com/search?q=./unit-5.md)

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Problem-Solving Focus | 
| ----- | ----- | ----- | 
| **1. Digital Transmission** | Digital-to-Digital Conversion, Line Coding, Unipolar (NRZ), Polar (NRZ-L, NRZ-I, RZ, Manchester, Differential Manchester), Bipolar (AMI, Pseudoternary) | Drawing voltage waveforms for bitstreams; calculating Signal Rate ($S$) and Minimum Bandwidth ($B_{\min}$) | 
| **2. Error Detection & Correction** | Cyclic Codes, Cyclic Redundancy Check (CRC), Polynomial Representation & Properties | Binary Modulo-2 (XOR) division (encoder & syndrome check); Polynomial division; Generator validity checks | 
| **3. Multiple Access — Random** | CSMA (1-persistent, non-persistent, $p$-persistent), CSMA/CD, CSMA/CA | Minimum frame size & propagation delay numericals ($T_{fr} \ge 2 \times T_p$) | 
| **4. Multiple Access — Controlled** | Reservation, Polling (Select & Poll), Token Passing | Channel efficiency, overhead, and protocol comparison | 

## 1. Digital-to-Digital Conversion: Line Coding

### 1.1 Introduction & Core Concepts

Computer data is stored internally as binary **bits** (`0`s and `1`s). To transmit these bits across a physical medium (copper wire or optical fiber), they must be converted into **digital signals** (discrete voltage or light pulses). This conversion is called **Digital-to-Digital Conversion**, and the specific technique used is **Line Coding**.

```
  Digital Data (Bits)         +--------------+         Digital Signal (Voltages)
  1  0  1  1  0  0  1   --->  | Line Encoder |  --->   +V  0  +V  +V  0  0  +V
                              +--------------+

```

#### Key Terminology

1. **Data Element vs. Signal Element:**

   * **Data Element:** The smallest entity that can represent a piece of information—a **bit** (`0` or `1`). Data elements are *what we need to send*.

   * **Signal Element:** The shortest unit (in time) of a digital signal. Signal elements are *what we actually send*.

   * **Ratio** $r$**:** The number of data elements carried by each signal element:
     

     $$
     r = \frac{\text{Number of Data Elements}}{\text{Number of Signal Elements}}
     $$

     
     *(Examples: If 1 bit is carried by 1 signal element,* $r = 1$*. If 1 bit is split into 2 signal halves like in Manchester coding,* $r = \frac{1}{2} = 0.5$*.)*

2. **Data Rate (**$N$**) vs. Signal Rate (**$S$**):**

   * **Data Rate (**$N$**):** Number of **data elements (bits)** sent per second, measured in **bits per second (bps)** (also called *bit rate*).

   * **Signal Rate (**$S$**):** Number of **signal elements** sent per second, measured in **baud** (also called *pulse rate* or *modulation rate*).

   * **Formula Relating** $S$ **and** $N$**:**
     

     $$
     S = c \times N \times \frac{1}{r} \quad \text{(baud)}
     $$

     
     Where $c$ is the **case factor** ($0 \le c \le 1$, typically $c = \frac{1}{2}$ for average-case random data and $c = 1$ for worst-case).

3. **Minimum Bandwidth (**$B_{\min}$**):**

   * Although a digital signal theoretically has infinite bandwidth, most of its energy is concentrated in a finite band. The minimum required bandwidth is proportional to the average signal rate:
     

     $$
     B_{\min} = c \times N \times \frac{1}{r} \quad \text{(Hz)}
     $$

   * Conversely, given a channel bandwidth $B$, the maximum data rate is:
     

     $$
     N_{\max} = \frac{1}{c} \times B \times r \quad \text{(bps)}
     $$

#### Desirable Properties of a Good Line Coding Scheme

| Property / Problem | What It Means | Why It Matters | 
| ----- | ----- | ----- | 
| **No DC Component** | Average voltage over time is $0\text{ V}$ (no constant low-frequency/zero-frequency component). | Transformers and AC-coupled lines block DC (0 Hz) frequencies; a DC component causes signal distortion. | 
| **No Baseline Wandering** | Receiver maintains a steady running average of the signal power as a reference threshold. | Long strings of identical bits (`0000...` or `1111...`) shift the average voltage, causing the receiver to misread bits. | 
| **Self-Synchronization** | Signal contains frequent voltage transitions within the bit stream. | Keeps the receiver's clock synchronized with the sender's clock without needing a separate clock wire. | 
| **Built-in Error Detection** | Certain illegal signal patterns can be flagged immediately at the physical layer. | Helps detect single-bit errors early before higher-layer CRC checks. | 
| **Noise Immunity** | Resistance to external interference and attenuation. | Lower bit error rate (BER) over noisy channels. | 

### 1.2 Classification of Line Coding Schemes

```
flowchart TD
    LC["Line Coding Schemes"] --> UNI["Unipolar<br/>(NRZ)"]
    LC --> POL["Polar"]
    LC --> BIP["Bipolar"]
    POL --> NRZL["NRZ-L"]
    POL --> NRZI["NRZ-I"]
    POL --> RZ["RZ"]
    POL --> BPH["Biphase"]
    BPH --> MAN["Manchester"]
    BPH --> DMAN["Differential Manchester"]
    BIP --> AMI["AMI"]
    BIP --> PT["Pseudoternary"]

```

### 1.3 Unipolar Scheme

Uses only **one polarity** (one non-zero voltage level, e.g., $+V$) on one side of the time axis, while the other binary value sits at $0\text{ V}$.

#### Unipolar NRZ (Non-Return-to-Zero)

* **Rule:**

  * `1` $\rightarrow$ Positive voltage ($+V$) for the entire bit duration.

  * `0` $\rightarrow$ Zero voltage ($0\text{ V}$) for the entire bit duration.

* **Waveform for `1 0 1 1 0 0 1 0`:**

```
Bit Stream:   1     0     1     1     0     0     1     0
            +---+       +-----------+           +---+
+V          |   |       |           |           |   |
 0V  -------+   +-------+           +-----------+   +-------+
            |   |   |   |   |   |   |   |   |   |   |   |   |

```

* **Characteristics:**

  * $r = 1$, average signal rate $S_{\text{avg}} = \frac{N}{2}$ baud.

  * **Major Drawbacks:** Severe **DC component**, **baseline wandering**, and **no self-synchronization** during long runs of `0`s or `1`s. Also consumes roughly twice the normalized power of Polar NRZ for the same noise immunity.

  * **Use:** Obsolete for modern long-distance links; used only in very short internal digital circuits.

### 1.4 Polar Schemes

Uses **two voltage levels**—both **positive (**$+V$**)** and **negative (**$-V$**)**—on either side of the time axis, significantly reducing the DC component compared to unipolar.

#### A. Polar NRZ-L (Non-Return-to-Zero-Level)

* **Rule:** The **voltage level** directly determines the bit value.

  * `0` $\rightarrow$ $+V$ (or $-V$ depending on convention; standard Forouzan convention: `0` = $+V$, `1` = $-V$).

  * `1` $\rightarrow$ $-V$.

* **Waveform for `0 1 0 0 1 1 1 0`:**

```
Bit Stream:   0     1     0     0     1     1     1     0
            +---+       +-----------+                 +---+
+V          |   |       |           |                 |   |
 0V  - - - -|- -|- - - -|- - - - - -|- - - - - - - - -|- -|- - -
            |   |   +---+           +-----------------+   |
-V          |   +---+                                     +

```

* **Characteristics:** $r = 1$, $S_{\text{avg}} = \frac{N}{2}$. Suffers from **baseline wandering** and **loss of synchronization** during long runs of `0`s or `1`s.

#### B. Polar NRZ-I (Non-Return-to-Zero-Invert)

* **Rule:** A **transition (inversion)** of the voltage level at the start of the bit determines the bit value.

  * `1` $\rightarrow$ **Invert** (change voltage level at the beginning of the bit).

  * `0` $\rightarrow$ **No inversion** (keep the same voltage level as the previous bit).

* **Waveform for `0 1 0 0 1 1 1 0` (assuming initial level** $= +V$**):**

```
Bit Stream:   0     1     0     0     1     1     1     0
            +---+                   +-----+     +---------+
+V          |   |                   |     |     |         |
 0V  - - - -|- -|- - - - - - - - - -|- - -|- - -|- - - - -|- - -
            |   +-------------------+     +-----+         |
-V          |                                             |
            (no inv)(inv)(no)(no)   (inv) (inv) (inv)   (no inv)

```

* **Characteristics:** Better synchronization than NRZ-L when `1`s are frequent, and **immune to polarity reversal** (swapping wires doesn't corrupt data because only *changes* matter). Still loses synchronization on long strings of `0`s.

#### C. Polar RZ (Return-to-Zero)

* **Rule:** Uses **three voltage levels** ($+V$, $0$, $-V$). Every bit has a transition **in the middle of the bit interval** back to $0\text{ V}$.

  * `1` $\rightarrow$ $+V$ for the first half, transitions to $0\text{ V}$ for the second half.

  * `0` $\rightarrow$ $-V$ for the first half, transitions to $0\text{ V}$ for the second half.

* **Waveform for `0 1 0 0 1`:**

```
Bit Stream:     0        1        0        0        1
                     +---+                       +---+
+V                   |   |                       |   |
 0V  --------   +----+   +---+   +----+   +----+   +----+
            |   |            |   |    |   |
-V          +---+            +---+    +---+

```

* **Characteristics:**

  * **Advantage:** Guaranteed **self-synchronization** (a transition occurs in every single bit) and **no DC component**.

  * **Disadvantage:** Requires **2 signal changes per bit** ($r = \frac{1}{2}$), which **doubles the required bandwidth** ($S_{\text{avg}} = N$) and needs 3 voltage levels, increasing receiver complexity.

#### D. Polar Biphase: Manchester & Differential Manchester

Biphase schemes combine the synchronization benefit of RZ with only **two voltage levels** ($+V$ and $-V$), placing a guaranteed transition in the **middle of every bit period** purely for clock synchronization.

##### 1. Manchester Encoding (Used in IEEE 802.3 / Classic 10-Mbps Ethernet)

* **Rule (IEEE 802.3 / Forouzan Convention):**

  * `0` $\rightarrow$ **High-to-Low** transition ($+V \to -V$) in the middle of the bit.

  * `1` $\rightarrow$ **Low-to-High** transition ($-V \to +V$) in the middle of the bit.

* **Waveform for `0 1 0 0 1 1`:**

```
Bit Stream:     0        1        0        0        1        1
            +---+        +---+   +---+        +---+    +---+
+V          |   |        |   |   |   |        |   |    |   |
 0V  - - - -|- -|- - - - |- -|- -|- -|- - - - |- -|- - |- -|- -
            |   +----+   +   |   |   +----+   |   +----+   +
-V          |        +---+   +---+        +---+

```

##### 2. Differential Manchester Encoding (Used in IEEE 802.5 Token Ring)

* **Rule:** Combines mid-bit clock transition with differential encoding at the **start** of the bit:

  * Always a **transition in the middle** of every bit (for synchronization).

  * `0` $\rightarrow$ **Transition at the beginning** of the bit interval.

  * `1` $\rightarrow$ **No transition at the beginning** of the bit interval.

* **Waveform for `0 1 0 0 1 1` (assuming previous level** $= +V$**):**

```
Bit Stream:     0        1        0        0        1        1
                     +---+   +---+        +---+    +---+
+V                   |   |   |   |        |   |    |   |
 0V  - - - - - - - - |- -|- -|- -|- - - - |- -|- - |- -|- - - -
            +---+    |   +---+   |   +---+    +----+   +----+
-V          |   +----+           +---+
           (inv)   (no)     (inv)   (inv)     (no)     (no)

```

* **Characteristics of Both Biphase Schemes:**

  * **Self-synchronizing:** Guaranteed mid-bit transition every bit.

  * **No DC component & no baseline wandering:** Equal time at $+V$ and $-V$ in every bit.

  * **Limitation:** Minimum bandwidth is **double** that of NRZ ($r = \frac{1}{2}$, so $S = N$ baud, $B_{\min} = N\text{ Hz}$).

### 1.5 Bipolar Schemes (Multilevel Binary)

Uses **three voltage levels** ($+V$, $0$, $-V$), where one binary state stays at $0\text{ V}$ and the other **alternates polarity** between $+V$ and $-V$.

#### A. Bipolar AMI (Alternate Mark Inversion)

* **Rule:**

  * `0` $\rightarrow$ Neutral **zero voltage** ($0\text{ V}$).

  * `1` $\rightarrow$ Alternating $+V$ **and** $-V$ pulses for successive `1`s.

* **Waveform for `0 1 0 0 1 0`:**

```
Bit Stream:   0     1     0     0     1     0
                  +---+
+V                |   |
 0V  -------------+   +-----------+   +-------
                                  |   |
-V                                +---+

```

* **Characteristics:**

  * **Zero DC component** (positive and negative `1` pulses cancel out).

  * **Built-in error detection:** Two consecutive `+V` or `-V` pulses indicate a transmission error (**bipolar violation**).

  * **Limitation:** Loses synchronization during long strings of `0`s (solved in T1/E1 telecom lines using scrambling like B8ZS/HDB3).

#### B. Pseudoternary

* **Rule:** Exact inverse of AMI:

  * `1` $\rightarrow$ Neutral **zero voltage** ($0\text{ V}$).

  * `0` $\rightarrow$ Alternating $+V$ **and** $-V$ pulses for successive `0`s.

* **Waveform for `0 1 0 0 1 0`:**

```
Bit Stream:   0     1     0     0     1     0
            +---+               +---+
+V          |   |               |   |
 0V  -------+   +-----+   +-----+   +-----+   +
                      |   |               |   |
-V                    +---+               +---+

```

### 1.6 Comparison of All Line Coding Schemes

| Scheme | Voltage Levels | $r$ (Bits/Signal) | Avg. Signal Rate ($S_{\text{avg}}$) | Min. Bandwidth ($B_{\min}$) | DC Component? | Self-Synchronizing? | 
| ----- | ----- | ----- | ----- | ----- | ----- | ----- | 
| **Unipolar NRZ** | $2$ ($+V, 0$) | $1$ | $N/2$ | $N/2$ | **Yes** (High) | No | 
| **Polar NRZ-L** | $2$ ($+V, -V$) | $1$ | $N/2$ | $N/2$ | Yes (on runs) | No | 
| **Polar NRZ-I** | $2$ ($+V, -V$) | $1$ | $N/2$ | $N/2$ | Yes (on runs) | Partial (only on `1`s) | 
| **Polar RZ** | $3$ ($+V, 0, -V$) | $1/2$ | $N$ | $N$ | **No** | **Yes** | 
| **Manchester** | $2$ ($+V, -V$) | $1/2$ | $N$ | $N$ | **No** | **Yes** | 
| **Diff. Manchester** | $2$ ($+V, -V$) | $1/2$ | $N$ | $N$ | **No** | **Yes** | 
| **Bipolar AMI** | $3$ ($+V, 0, -V$) | $1$ | $N/2$ | $N/2$ | **No** | Partial (only on `1`s) | 
| **Pseudoternary** | $3$ ($+V, 0, -V$) | $1$ | $N/2$ | $N/2$ | **No** | Partial (only on `0`s) | 

### 1.7 Solved Problems: Line Coding

**Problem 1 (Signal Rate & Bandwidth Calculation):**

A signal carries data in which **one data element is encoded as one signal element** ($r = 1$). If the bit rate is $100\text{ kbps}$, calculate the **average signal rate** ($c = \frac{1}{2}$) and the **minimum bandwidth**.

*Solution:*

* Given: $N = 100{,}000\text{ bps}$, $r = 1$, $c = 0.5$.

* Signal rate:
  

  $$
  S = c \times N \times \frac{1}{r} = 0.5 \times 100{,}000 \times \frac{1}{1} = 50{,}000\text{ baud} = 50\text{ kbaud}
  $$

* Minimum bandwidth:
  

  $$
  B_{\min} = S_{\text{avg}} = 50\text{ kHz}
  $$

**Problem 2 (Manchester vs. NRZ-L Bandwidth):**

We need to transmit data at $10\text{ Mbps}$ using (a) Polar NRZ-L and (b) Manchester encoding. Find the average signal rate and minimum bandwidth required for each.

*Solution:*

* **(a) Polar NRZ-L:** $r = 1$, $c = 0.5$
  

  $$
  S = 0.5 \times 10\text{ Mbps} \times \frac{1}{1} = 5\text{ Mbaud} \implies B_{\min} = 5\text{ MHz}
  $$

* **(b) Manchester:** $r = \frac{1}{2}$ (2 signal elements per bit), $c = 1$ (every bit has a transition, so worst/average coincide at $S = N$; using Forouzan's $c=0.5$ with $r=0.5$ gives $S = 0.5 \times 10\text{M} \times 2 = 10\text{ Mbaud}$)
  

  $$
  S = 0.5 \times 10\text{ Mbps} \times \frac{1}{0.5} = 10\text{ Mbaud} \implies B_{\min} = 10\text{ MHz}
  $$

* *Takeaway:* Manchester requires **twice** the minimum bandwidth of NRZ-L for the same bit rate.

## 2. Error Detection & Correction: Cyclic Codes (CRC) & Polynomials

### 2.1 Introduction

Transmission impairments (noise, attenuation, interference) can flip bits during transit:

* **Single-Bit Error:** Only 1 bit of a given data unit is changed (`0` $\to$ `1` or `1` $\to$ `0`).

* **Burst Error:** Two or more bits in the data unit have changed (measured from the first corrupted bit to the last corrupted bit). Burst errors are far more common in serial communications because impulse noise lasts longer than a single bit duration.

**Cyclic Redundancy Check (CRC)** is a powerful **error-detecting** cyclic code widely used in LANs (Ethernet, Wi-Fi) and WANs (HDLC, PPP). In a cyclic code, if a codeword is cyclically shifted (rotated), the result is another valid codeword.

### 2.2 CRC Working Mechanism

Let:

* $k$ = number of bits in the original **Dataword**

* $n$ = number of bits in the transmitted **Codeword** ($n > k$)

* $r = n - k$ = number of redundant **CRC check bits** appended

* **Divisor (Generator)** = a predetermined $(r + 1)$-bit binary pattern agreed upon by both sender and receiver.

```
flowchart LR
    D["Dataword<br/>(k bits)"] -->|"Append r zeros"| A["Augmented Data<br/>(k + r bits)"]
    A -->|"Modulo-2 Divide by Divisor (r+1 bits)"| R["Remainder = CRC<br/>(r bits)"]
    D --> C["Codeword = Dataword + CRC<br/>(n = k + r bits)"]
    R --> C
    C -->|"Unreliable Channel"| RX["Received Frame<br/>(n bits)"]
    RX -->|"Modulo-2 Divide by Same Divisor"| SYN{"Syndrome = 0?"}
    SYN -->|"Yes (00...0)"| ACC["Accept Dataword"]
    SYN -->|"No (Non-zero)"| REJ["Discard / Request Retransmission"]

```

#### Step-by-Step Algorithm

**At the Sender (Encoder):**

1. Append $r$ zero bits (`0`) to the right of the $k$-bit dataword (where $r = \text{length of divisor} - 1$).

2. Divide the resulting $(k + r)$-bit string by the $(r + 1)$-bit **divisor** using **Modulo-2 binary division** (subtraction is **XOR**, with no borrows or carries).

3. The $r$-bit **remainder** obtained is the **CRC**.

4. Replace the $r$ appended zeros with the $r$-bit CRC to form the $n$-bit **codeword**, and transmit it.

**At the Receiver (Decoder / Checker):**

1. Divide the received $n$-bit frame by the **same** $(r + 1)$-bit divisor using Modulo-2 division.

2. The resulting $r$-bit remainder is called the **Syndrome**:

   * If **Syndrome** $= 0$ (all zeros): Assume **no error** occurred; accept the first $k$ bits as the dataword.

   * If **Syndrome** $\ne 0$: An **error** is detected; **discard** the frame.

> **Modulo-2 Arithmetic Rule:**
>
> Both addition and subtraction are bitwise **XOR** ($\oplus$):
>
> $0 \oplus 0 = 0$, $1 \oplus 1 = 0$, $0 \oplus 1 = 1$, $1 \oplus 0 = 1$.

### 2.3 Polynomial Representation of Cyclic Codes

Any binary pattern can be represented as a polynomial with dummy variable $x$ and coefficients of $0$ or $1$. The power of each term shows the bit position (from right, starting at $x^0$).

**Example:** Binary `101101` ($6$ bits)

$$
1\cdot x^5 + 0\cdot x^4 + 1\cdot x^3 + 1\cdot x^2 + 0\cdot x^1 + 1\cdot x^0 = x^5 + x^3 + x^2 + 1
$$

#### Key Polynomial Operations

* **Appending** $r$ **zeros** to dataword $D(x)$ corresponds to multiplying by $x^r$: $x^r D(x)$.

* **Generator Polynomial** $G(x)$**:** A polynomial of degree $r$ (corresponding to an $(r+1)$-bit divisor).

* **Codeword Polynomial** $C(x)$**:**
  

  $$
  C(x) = x^r D(x) + R(x)
  $$

  
  Where $R(x) = \text{Remainder of } \frac{x^r D(x)}{G(x)}$ in Modulo-2 arithmetic.
  Because addition and subtraction are identical in Modulo-2, $C(x)$ is **exactly divisible** by $G(x)$.

#### Error-Detection Capabilities of $G(x)$

Let $E(x)$ be the error polynomial (where a $1$ in $E(x)$ marks a flipped bit). The received frame is $C(x) + E(x)$. An error goes **undetected** only if $G(x)$ divides $E(x)$ cleanly. Therefore, choosing $G(x)$ properly guarantees detection of specific error patterns:

| Error Type | Condition on Generator Polynomial $G(x)$ | 
| ----- | ----- | 
| **All Single-Bit Errors** ($E(x) = x^i$) | $G(x)$ has **at least two terms**, and the coefficient of $x^0$ is $1$ (i.e., $G(x)$ is not divisible by $x$). | 
| **All Double-Bit Errors** ($E(x) = x^i + x^j = x^i(x^{j-i}+1)$) | $G(x)$ does **not divide** $x^t + 1$ for any $t$ up to the maximum frame length. | 
| **All Odd Number of Errors** | $G(x)$ contains $(x + 1)$ **as a factor** (equivalently, $G(x)$ has an **even number of `1`s**). | 
| **All Burst Errors of Length** $\le r$ | Automatically detected by **any** $G(x)$ of degree $r$ (with $x^0$ and $x^r$ terms present). | 
| **Burst Error of Length** $r + 1$ | Detected with probability $1 - \left(\frac{1}{2}\right)^{r-1}$. | 
| **Burst Error of Length** $> r + 1$ | Detected with probability $1 - \left(\frac{1}{2}\right)^{r}$. | 

> **Standard Real-World CRC Polynomials:**
>
> * **CRC-12:** $x^{12} + x^{11} + x^3 + x^2 + x + 1$
>
> * **CRC-16:** $x^{16} + x^{15} + x^2 + 1$
>
> * **CRC-32 (IEEE 802.3 Ethernet):** $x^{32} + x^{26} + x^{23} + x^{22} + x^{16} + x^{12} + x^{11} + x^{10} + x^8 + x^7 + x^5 + x^4 + x^2 + x + 1$

### 2.4 Solved Problems: CRC (Binary & Polynomial Methods)

**Problem 3 (CRC Binary Division — Encoder & Decoder):**

Given the dataword `10110011` and divisor `1101` (4 bits, so $r = 3$), find the CRC and the transmitted codeword. Also verify what happens at the receiver if no error occurs.

*Solution:*

* **Step 1: Augment the dataword** by appending $r = 3$ zeros: `10110011000`.

* **Step 2: Perform Modulo-2 (XOR) division** of `10110011000` by `1101`:

```
                1 1 1 0 1 1 0 1   <-- Quotient (discarded)
             +-----------------
    1 1 0 1  | 1 0 1 1 0 0 1 1 0 0 0
               1 1 0 1
               -------
                 1 1 0 0
                 1 1 0 1
                 -------
                   0 0 1 0 1
                       0 0 0 0    (skip leading 0s, bring down bits)
                     ---------
                       1 0 1 1
                       1 1 0 1
                       -------
                         1 1 0 0
                         1 1 0 1
                         -------
                           0 0 1 0 0
                           ...

```

Let's trace every bit-step cleanly:

1. `1011` $\oplus$ `1101` = `0110` $\to$ drop leading `0`, bring down `0` $\to$ `1100`

2. `1100` $\oplus$ `1101` = `0001` $\to$ drop leading `000`, bring down `0, 1, 1` $\to$ `1011`

3. `1011` $\oplus$ `1101` = `0110` $\to$ drop leading `0`, bring down `0` $\to$ `1100`

4. `1100` $\oplus$ `1101` = `0001` $\to$ drop leading `000`, bring down `0, 0` $\to$ `100` (only 3 bits left, cannot divide by 4-bit `1101`).

* **Remainder (CRC):** `100` ($3$ bits).

* **Transmitted Codeword:** `10110011` + `100` = **`10110011100`**.

* **Step 3: Receiver Verification (No Error):**

  Divide `10110011100` by `1101`:

  * `1011` $\oplus$ `1101` = `0110` $\to$ `1100`

  * `1100` $\oplus$ `1101` = `0001` $\to$ `1011`

  * `1011` $\oplus$ `1101` = `0110` $\to$ `1101`

  * `1101` $\oplus$ `1101` = `0000` $\to$ remaining `00` $\to$ **Syndrome = `000`**.

  * Since Syndrome $= 0$, **no error** is detected and `10110011` is accepted.

**Problem 4 (CRC Using Polynomial Method):**

A bit stream `10011101` is transmitted using the standard CRC method with generator polynomial $G(x) = x^3 + 1$. Show the actual bit string transmitted. Suppose the third bit from the left is inverted during transmission. Show that this error is detected at the receiver.

*Solution:*

* **Dataword:** `10011101` ($k = 8$ bits) $\implies D(x) = x^7 + x^4 + x^3 + x^2 + 1$.

* **Generator:** $G(x) = x^3 + 1 \implies$ `1001` ($r = 3$).

* **Multiply by** $x^3$**:** $x^3 D(x) = x^{10} + x^7 + x^6 + x^5 + x^3 \implies$ `10011101000`.

* **Divide `10011101000` by `1001`:**

  1. `1001` $\oplus$ `1001` = `0000` $\to$ bring down `1101`

  2. `1101` $\oplus$ `1001` = `0100` $\to$ bring down `0` $\to$ `1000`

  3. `1000` $\oplus$ `1001` = `0001` $\to$ bring down `00` $\to$ `100` (3 bits left).

* **CRC Remainder:** `100` ($R(x) = x^2$).

* **Transmitted Bit String:** **`10011101100`**.

* **Error Simulation (3rd bit from left inverted):**

  Received string = `10` **`1`** `11101100`.
  Divide `10111101100` by `1001`:

  1. `1011` $\oplus$ `1001` = `0010` $\to$ bring down `11` $\to$ `1011`

  2. `1011` $\oplus$ `1001` = `0010` $\to$ bring down `01` $\to$ `1001`

  3. `1001` $\oplus$ `1001` = `0000` $\to$ bring down `100` $\to$ **Syndrome = `100` (**$\ne 0$**)**.

  * Since Syndrome $\ne 0$, the receiver **detects the error** and discards the frame.

> **Common Mistake Alert:** When bringing down bits in Modulo-2 division, **never** use ordinary decimal subtraction with borrows! `1000 - 1001` in Modulo-2 XOR is `0001`, NOT `-1`. Also, the final remainder must always be padded with leading zeros if needed to have **exact length** $r = \text{degree of } G(x)$.

## 3. Multiple Access Protocols

When multiple nodes share a **broadcast (multipoint) link**, simultaneous transmissions collide and corrupt data. **Multiple Access Protocols** (in the MAC sublayer of the Data Link Layer) coordinate who gets to transmit and when.

```
flowchart TD
    MA["Multiple Access Protocols"] --> RA["Random Access<br/>(Contention-Based)"]
    MA --> CA["Controlled Access<br/>(Deterministic)"]
    RA --> CSMA["CSMA<br/>(1-p, non-p, p-p)"]
    RA --> CSMACD["CSMA/CD<br/>(Wired Ethernet)"]
    RA --> CSMACA["CSMA/CA<br/>(Wireless 802.11)"]
    CA --> RES["Reservation"]
    CA --> POLL["Polling<br/>(Select / Poll)"]
    CA --> TOK["Token Passing<br/>(Token Ring)"]

```

### 3.1 Random Access Protocols

In **Random Access (Contention)** methods, no station is superior to another, and no station controls the others. Any station can transmit whenever it has data, following a procedure to check the medium and recover from collisions.

#### A. CSMA (Carrier Sense Multiple Access)

**Core Principle:** *"Listen before talk."* A station senses the medium (checks for a carrier signal) before transmitting to reduce the chance of collision.

*Why collisions still happen in CSMA:* **Propagation delay**. Station A senses the channel idle and starts transmitting. Before A's signal reaches Station B, B also senses the channel idle and transmits—resulting in a collision.

**Three Persistence Methods (What a station does if the channel is busy or idle):**

1. **1-Persistent CSMA:**

   * If the channel is **idle**, transmit immediately (with probability $1$).

   * If the channel is **busy**, keep sensing continuously until it becomes idle, then transmit immediately.

   * *Pros/Cons:* Highest chance of collision if two or more stations are waiting for the channel to become free.

2. **Non-Persistent CSMA:**

   * If the channel is **idle**, transmit immediately.

   * If the channel is **busy**, do **not** sense continuously; wait a **random amount of time** and then sense again.

   * *Pros/Cons:* Reduces collision probability significantly, but lowers channel utilization (channel may sit idle while stations wait).

3. $p$**-Persistent CSMA (used in slotted channels):**

   * If the channel is **idle**, transmit with **probability** $p$, or defer to the next time slot with **probability** $q = 1 - p$.

   * If the next slot is also idle, repeat with probability $p$ and $1 - p$. If busy, wait a random backoff time.

   * *Pros/Cons:* Balances collision reduction and channel efficiency.

| Persistence Method | When Channel is Busy | When Channel Becomes Idle | Collision Risk | Delay / Efficiency | 
| ----- | ----- | ----- | ----- | ----- | 
| **1-Persistent** | Sense continuously | Transmit immediately ($p=1$) | High | Low delay at light load | 
| **Non-Persistent** | Wait random time, then re-sense | Transmit immediately | Low | Higher delay at light load | 
| $p$**-Persistent** | Wait until idle (or random backoff) | Transmit with prob. $p$, defer with $1-p$ | Moderate (tunable) | Balanced | 

#### B. CSMA/CD (CSMA with Collision Detection)

**Core Principle:** *"Listen while talking."* Used in classic wired **IEEE 802.3 Ethernet**. Standard CSMA wastes the entire frame duration if a collision happens. **CSMA/CD** monitors the medium *during* transmission; if a collision is detected (voltage/energy spike), the station **aborts immediately**, sends a short **jamming signal** (so all stations notice the collision), and waits a random backoff time before retrying.

```
flowchart TD
    S["Start: Frame Ready<br/>(K = 0 attempts)"] --> CS{"Sense Channel"}
    CS -->|"Busy"| CS
    CS -->|"Idle"| TX["Transmit & Monitor<br/>for Collision"]
    TX --> COL{"Collision<br/>Detected?"}
    COL -->|"No (Done)"| OK["Transmission Successful"]
    COL -->|"Yes"| JAM["Send Jamming Signal<br/>(48 bits) & Increment K"]
    JAM --> KMAX{"K > K_max<br/>(15)?"}
    KMAX -->|"Yes"| ABORT["Abort Transmission"]
    KMAX -->|"No"| BO["Binary Exponential Backoff:<br/>Pick R in [0, 2^K - 1]<br/>Wait R * Slot Time"]
    BO --> CS

```

##### Critical Condition: Minimum Frame Size

For a sender to **reliably detect a collision** before finishing transmission, the frame transmission time ($T_{fr}$) must be at least **twice the maximum propagation delay** ($2 \times T_p$):

$$
T_{fr} \ge 2 \times T_p
$$

* *Why* $2 \times T_p$*?* In the worst case, Station A sends a bit at $t = 0$. Just before that bit reaches the farthest Station B at $t = T_p - \epsilon$, B starts transmitting, causing a collision. The corrupted collision signal takes another $T_p$ to travel back to A, arriving at $t \approx 2T_p$. If A already finished sending its frame before $2T_p$, it will wrongly assume the transmission succeeded!

$$
\text{Minimum Frame Size (bits)} = \text{Bandwidth (bps)} \times (2 \times T_p)
$$

*(In classic 10 Mbps Ethernet,* $2T_p \approx 51.2\text{ }\mu\text{s}$*, giving a minimum frame size of* $10\text{ Mbps} \times 51.2\text{ }\mu\text{s} = 512\text{ bits} = 64\text{ bytes}$*.)*

##### Binary Exponential Backoff (BEB)

After $K$ consecutive collisions ($K \le 15$):

* The station picks a random integer $R$ from $\{0, 1, 2, \dots, 2^m - 1\}$, where $m = \min(K, 10)$.

* It waits $T_B = R \times \text{Slot Time}$ (where Slot Time $= 2T_p = 51.2\text{ }\mu\text{s}$ in 10 Mbps Ethernet).

#### C. CSMA/CA (CSMA with Collision Avoidance)

**Core Principle:** Used in **Wireless LANs (IEEE 802.11 / Wi-Fi)**. Collision *detection* does not work reliably on wireless channels because:

1. A wireless radio's own transmitted signal is orders of magnitude stronger than any incoming collision signal (**cannot listen while talking**).

2. **Hidden Terminal Problem:** Station A and Station C are both in range of Access Point B, but out of range of each other. A cannot hear C transmitting, causing collisions at B.

CSMA/CA avoids collisions using **three strategies**:

1. **Interframe Space (IFS):** Even when the channel senses idle, a station waits for a fixed period called **DIFS (Distributed IFS)** before transmitting (high-priority control frames like ACKs wait a shorter **SIFS — Short IFS**).

2. **Contention Window (Random Backoff):** After DIFS, the station waits a random number of time slots (counting down only while the channel remains idle) before transmitting.

3. **RTS / CTS & Acknowledgments (Virtual Carrier Sensing):**

   * Sender sends a short **RTS (Request to Send)** containing the duration of the upcoming transmission.

   * Receiver replies with **CTS (Clear to Send)**, which tells **all neighboring nodes** (including hidden terminals) to set their **NAV (Network Allocation Vector)** timer and stay silent.

   * Sender transmits the **Data** frame; receiver sends an **ACK** after SIFS.

```
  Sender (A)                 AP / Receiver (B)           Hidden Node (C)
      |                              |                          |
      |--- Wait DIFS + Backoff       |                          |
      |---------- RTS -------------->|                          |
      |                              |---------- CTS ---------->| (C sets NAV timer
      |<--------- CTS ---------------|                          |  and stays silent)
      |                              |                          |
      |====== Data Frame ===========>|                          |
      |                              |                          |
      |<--------- ACK (after SIFS) --|                          |

```

#### Comparison: CSMA/CD vs. CSMA/CA

| Feature | CSMA/CD | CSMA/CA | 
| ----- | ----- | ----- | 
| **Primary Medium** | Wired LANs (IEEE 802.3 Ethernet) | Wireless LANs (IEEE 802.11 Wi-Fi) | 
| **Collision Handling** | **Detects** collisions during transmission and aborts | **Avoids** collisions beforehand (cannot detect while transmitting) | 
| **Key Mechanisms** | Carrier sense, Jamming signal, Binary Exponential Backoff | DIFS/SIFS, Contention Window, RTS/CTS, NAV, ACK | 
| **Hidden Terminal Issue** | Does not occur on a shared wire | Solved using **RTS/CTS + NAV** | 
| **Minimum Frame Size** | Strict constraint ($T_{fr} \ge 2T_p$) | No $2T_p$ collision-detection constraint | 

### 3.2 Controlled Access Protocols

In **Controlled Access**, stations consult one another to find which station has the right to send. A station cannot send unless it has been **authorized** by other stations—eliminating collisions completely.

#### A. Reservation

* Time is divided into intervals. In each interval, a **reservation frame** precedes the data frames.

* If there are $N$ stations in the network, there are exactly $N$ **reservation minislots** in the reservation frame (one minislot per station).

* A station that has a frame to send makes a reservation by placing a `1` in its own minislot.

* After all $N$ minislots are checked, only the stations that made reservations transmit their data frames in order.

* *Advantage:* Collision-free; ideal for heavy, predictable traffic. *Limitation:* Overhead of reservation minislots at light load.

```
  |<- Reservation Frame ->|<- Reserved Data Frames -------->|
  +---+---+---+---+---+---+----------------+----------------+
  | 1 | 0 | 1 | 0 | 0 | 1 |  Station 1     |  Station 3     | ...
  +---+---+---+---+---+---+----------------+----------------+
   S1  S2  S3  S4  S5  S6

```

#### B. Polling

* Operates on topologies with one **Primary (Controller)** station and multiple **Secondary** stations. All data exchanges must go through the primary station.

* **Two Control Functions:**

  1. **Select:** Used when the **primary** has data to send to a secondary. The primary sends a `SEL` frame asking if the secondary is ready; once the secondary replies `ACK`, the primary sends data.

  2. **Poll:** Used when the **primary** asks each secondary (round-robin) if it has data to send. If a secondary has nothing to send, it replies `NAK`; if it has data, it sends the data frame and the primary replies `ACK`.

* *Advantage:* Simple, collision-free, supports priority scheduling. *Limitation:* **Polling overhead** (many `NAK`s when traffic is light) and **single point of failure** (if primary fails, the network stops).

#### C. Token Passing

* Stations are organized in a **logical ring** (physically can be a ring, star, or bus—e.g., IEEE 802.5 Token Ring). Each station knows its predecessor and successor.

* A special small frame called a **Token** circulates continuously around the logical ring.

* **Rule:** Only the station currently holding the **free token** has the right to transmit data.

  * If a station has **no data**, it immediately passes the token to its successor.

  * If a station **has data**, it captures the token (or converts it to a data frame), sends its data up to a **Token Holding Time (THT)** limit, and releases the token back onto the ring when done.

* *Advantage:* Deterministic access (bounded maximum wait time), high efficiency under heavy load, zero collisions. *Limitation:* Token maintenance overhead (lost token regeneration, duplicate token removal).

#### Comparison: Controlled Access Protocols

| Feature | Reservation | Polling | Token Passing | 
| ----- | ----- | ----- | ----- | 
| **Control Architecture** | Distributed (minislots) | Centralized (Primary–Secondary) | Distributed (Logical Ring) | 
| **Collision Possible?** | No | No | No | 
| **Single Point of Failure** | No | **Yes** (Primary controller) | Token loss (recoverable via monitor) | 
| **Light-Load Latency** | Wait for reservation frame | Wait for poll cycle | Wait for token circulation | 

### 3.3 Solved Problems: Multiple Access

**Problem 5 (CSMA/CD Minimum Frame Size):**

A CSMA/CD network operates at $100\text{ Mbps}$ over a cable of length $2\text{ km}$ with a signal propagation speed of $2 \times 10^8\text{ m/s}$. Calculate the minimum frame size required for reliable collision detection.

*Solution:*

* **Step 1 — Calculate one-way propagation delay (**$T_p$**):**
  

  $$
  T_p = \frac{\text{Distance}}{\text{Speed}} = \frac{2000\text{ m}}{2 \times 10^8\text{ m/s}} = 10^{-5}\text{ s} = 10\text{ }\mu\text{s}
  $$

* **Step 2 — Minimum transmission time (**$T_{fr}$**):**
  

  $$
  T_{fr} = 2 \times T_p = 2 \times 10\text{ }\mu\text{s} = 20\text{ }\mu\text{s}
  $$

* **Step 3 — Minimum frame size:**
  

  $$
  \text{Min Frame Size} = \text{Bandwidth} \times T_{fr} = (100 \times 10^6\text{ bps}) \times (20 \times 10^{-6}\text{ s}) = 2000\text{ bits} = 250\text{ bytes}
  $$

**Problem 6 (CSMA/CD Maximum Cable Length):**

A $10\text{ Mbps}$ CSMA/CD network uses a minimum frame size of $512\text{ bits}$. If the signal speed is $2 \times 10^8\text{ m/s}$, what is the maximum allowed cable length between two nodes?

*Solution:*

* Transmission time of minimum frame:
  

  $$
  T_{fr} = \frac{512\text{ bits}}{10 \times 10^6\text{ bps}} = 51.2\text{ }\mu\text{s}
  $$

* Since $T_{fr} = 2 T_p$:
  

  $$
  T_p = \frac{51.2\text{ }\mu\text{s}}{2} = 25.6\text{ }\mu\text{s}
  $$

* Maximum cable length:
  

  $$
  \text{Distance} = \text{Speed} \times T_p = (2 \times 10^8\text{ m/s}) \times (25.6 \times 10^{-6}\text{ s}) = 5120\text{ m} = 5.12\text{ km}
  $$

### 3.4 Practice Problems (with Answers)

1. **Q1:** Draw/list the voltage levels for the bit stream `10110` under **Unipolar NRZ**, **Polar NRZ-L**, **Bipolar AMI**, and **Manchester**.

   * **Answer:**

     * *Unipolar NRZ:* `+V, 0, +V, +V, 0`

     * *Polar NRZ-L (0=+V, 1=-V):* `-V, +V, -V, -V, +V`

     * *Bipolar AMI:* `+V, 0, -V, +V, 0`

     * *Manchester (0=+V→-V, 1=-V→+V):* `(-V,+V), (+V,-V), (-V,+V), (-V,+V), (+V,-V)`

2. **Q2:** Find the CRC codeword for dataword `1101011011` using divisor `10011` ($x^4 + x + 1$).

   * **Answer:** Remainder = `1110`; Codeword = `11010110111110`.

3. **Q3:** A CSMA/CD network has a bandwidth of $1\text{ Gbps}$ and a maximum one-way propagation delay of $1.5\text{ }\mu\text{s}$. What is the minimum frame size in bytes?

   * **Answer:** $10^9 \times (2 \times 1.5 \times 10^{-6}) = 3000\text{ bits} = 375\text{ bytes}$.

## 4. Common Misconceptions

1. **"Baud rate and Bit rate are always equal."**

   *Correction:* Bit rate ($N$) equals baud rate ($S$) **only when** $r = 1$ (1 bit per signal element). In Manchester coding ($r = 0.5$), the baud rate is **twice** the bit rate ($S = 2N$ worst-case, $N$ average).

2. **"CRC can correct errors automatically."**

   *Correction:* Standard CRC is strictly an **error-detection** mechanism; when the syndrome is non-zero, the receiver simply discards the frame and relies on upper/link protocols (like ARQ) for retransmission.

3. **"CSMA/CA is just CSMA/CD for wireless."**

   *Correction:* Wireless radios cannot detect collisions while transmitting and suffer from hidden terminals. CSMA/CA uses **DIFS/SIFS, random backoff, RTS/CTS, NAV, and ACKs** to *prevent* collisions rather than detect them.

## 5. University Examination Questions

### Short-Answer Questions (2–4 Marks)

1. Distinguish between data element and signal element; bit rate and baud rate.

2. What is baseline wandering and DC component in line coding?

3. State the encoding rules for Manchester and Differential Manchester schemes.

4. Why does Bipolar AMI have built-in error detection?

5. Represent the binary divisor `101101` as a polynomial and state its degree.

6. What is a syndrome in CRC? What does a zero syndrome mean?

7. Differentiate between 1-persistent, non-persistent, and $p$-persistent CSMA.

8. Explain the hidden terminal problem in wireless networks.

9. Compare Select and Poll functions in Polling.

### Long-Answer Questions (6–10 Marks)

1. Classify line coding schemes and explain Unipolar NRZ, Polar (NRZ-L, NRZ-I, RZ, Manchester, Differential Manchester), and Bipolar (AMI, Pseudoternary) with neat waveform diagrams for a given bit sequence.

2. Explain the CRC encoding and decoding process with a neat block diagram. State the conditions on $G(x)$ to detect single-bit, double-bit, odd-numbered, and burst errors.

3. Explain CSMA/CD with a flowchart, including Binary Exponential Backoff and the derivation of the minimum frame size condition ($T_{fr} \ge 2T_p$).

4. Explain CSMA/CA in detail, highlighting DIFS/SIFS, Contention Window, RTS/CTS, and NAV.

5. Describe the three Controlled Access protocols (Reservation, Polling, and Token Passing) with diagrams and compare their advantages and limitations.

### Numerical / Problem-Solving Questions (5–8 Marks)

1. Sketch the line coding waveforms (NRZ-L, NRZ-I, RZ, Manchester, Diff. Manchester, AMI, Pseudoternary) for a given 8-bit sequence.

2. Calculate signal rate ($S$) and minimum bandwidth ($B_{\min}$) for different line coding schemes.

3. Compute the CRC and transmitted codeword for a given dataword and generator polynomial $G(x)$, and verify error detection at the receiver.

4. Calculate minimum frame size or maximum cable length for a CSMA/CD LAN.

# COMPLETE UNIT REVISION

> *Use this section for focused last-minute exam preparation. It covers every syllabus topic in Unit II.*

## 1. Complete Concept Recap

* **Digital-to-Digital Conversion (Line Coding):** Converts binary bits into digital voltage signals. Key metrics: data element vs. signal element ($r$), data rate ($N$, bps) vs. signal rate ($S$, baud), minimum bandwidth ($B_{\min}$). Ideal schemes eliminate DC component and baseline wandering while providing self-synchronization.

  * **Unipolar (NRZ):** `1` = $+V$, `0` = $0\text{ V}$; suffers from DC component and no sync.

  * **Polar:** **NRZ-L** (level determines bit), **NRZ-I** (inversion on `1`), **RZ** (returns to `0` mid-bit; 3 levels, double BW), **Manchester** (mid-bit transition: `0` = High-to-Low, `1` = Low-to-High), **Differential Manchester** (always mid-bit transition; start transition = `0`, no start transition = `1`).

  * **Bipolar:** **AMI** (`0` = $0\text{ V}$, `1` = alternating $\pm V$), **Pseudoternary** (`1` = $0\text{ V}$, `0` = alternating $\pm V$). Zero DC component.

* **Error Detection (CRC & Polynomials):** Sender appends $r$ zeros to $k$-bit dataword, divides by $(r+1)$-bit divisor via Modulo-2 (XOR) division, and replaces the zeros with the $r$-bit CRC remainder. Receiver divides received $n$-bit frame by the same divisor; **Syndrome** $= 0 \implies$ **accept**, **Syndrome** $\ne 0 \implies$ **discard**. Polynomial $G(x)$ of degree $r$ detects all burst errors $\le r$, all single-bit errors (if $x^0$ term exists), and all odd errors (if divisible by $x+1$).

* **Random Access:** **CSMA** (*listen before talk*): 1-persistent, non-persistent, $p$-persistent. **CSMA/CD** (*listen while talking*, wired Ethernet): aborts on collision, sends jam signal, runs Binary Exponential Backoff; requires $T_{fr} \ge 2T_p$. **CSMA/CA** (wireless 802.11): avoids collisions via DIFS/SIFS, Contention Window, RTS/CTS + NAV, and ACK.

* **Controlled Access:** **Reservation** ($N$ minislots precede data), **Polling** (Primary uses `SEL` to send and `POLL` to receive), **Token Passing** (free token circulates around logical ring; only token holder transmits).

## 2. Important Definitions

* **Line Coding:** The process of converting digital data (binary bits) into digital signals.

* **Data Rate (**$N$**):** Number of bits transmitted per second (bps).

* **Signal Rate (**$S$**):** Number of signal elements transmitted per second (baud).

* **Baseline Wandering:** Drift in the receiver's average signal voltage reference caused by long sequences of identical voltage levels.

* **Cyclic Redundancy Check (CRC):** An error-detecting cyclic code that appends a modulo-2 division remainder to a dataword.

* **Syndrome:** The $r$-bit remainder produced at the CRC receiver; a non-zero syndrome indicates an error.

* **CSMA/CD:** Carrier Sense Multiple Access with Collision Detection; a wired MAC protocol that aborts transmission immediately upon detecting a collision.

* **CSMA/CA:** Carrier Sense Multiple Access with Collision Avoidance; a wireless MAC protocol using IFS, backoff, RTS/CTS, and ACKs to prevent collisions.

* **Hidden Terminal Problem:** Wireless scenario where two stations cannot hear each other's transmissions, causing collisions at a mutually reachable receiver/AP.

## 3. Important Formulas and Numerical Concepts

| Formula | Variables & Units | When to Use | 
| ----- | ----- | ----- | 
| $S = c \times N \times \frac{1}{r}$ | $N$ (bps), $r$ (bits/signal), $c$ ($0.5$ avg), $S$ (baud) | Finding signal (baud) rate for any line code. | 
| $B_{\min} = c \times N \times \frac{1}{r}$ | $B_{\min}$ (Hz) | Minimum channel bandwidth for a line code. | 
| $r_{\text{CRC}} = \text{deg}(G(x)) = \text{len}(\text{divisor}) - 1$ | $r_{\text{CRC}}$ (bits) | Number of zeros to append before CRC division. | 
| $T_{fr} \ge 2 \times T_p$ | $T_{fr}$ (frame tx time), $T_p = \frac{\text{Dist}}{\text{Speed}}$ | **CSMA/CD** condition for reliable collision detection. | 
| $L_{\min} = B_{\text{bps}} \times 2 \times T_p$ | $L_{\min}$ (bits), $B_{\text{bps}}$ (bps) | Minimum frame size in CSMA/CD. | 
| $T_B = R \times (2T_p),\; R \in [0, 2^m - 1]$ | $m = \min(K, 10)$, $K$ = collision count | Binary Exponential Backoff wait time. | 

## 4. Important Diagrams

### Diagram 1: Line Coding Summary (`0 1 0 1`)

```
Bits:           0       1       0       1
Unipolar NRZ:  _0V_   +----+  _0V_   +----+
Polar NRZ-L:  +----+  - - -  +----+  - - -
Manchester:   +- -+  - -+-+  +- -+  - -+-+   (0: H->L, 1: L->H)
Bipolar AMI:   _0V_   +----+  _0V_   - - -   (1s alternate +V, -V)

```

### Diagram 2: CRC Encoder & Checker Flow

```
flowchart LR
    D["Dataword (k)"] -->|"Append r 0s & XOR Div by G"| CRC["CRC (r)"]
    D --> CW["Codeword (k+r)"]
    CRC --> CW
    CW -->|"Channel"| RX["XOR Div by G"]
    RX -->|"0 = OK, !=0 = Error"| OUT["Accept / Drop"]

```

## 5. Comparison Tables

### Line Coding Quick Reference

| Scheme | `0` Rule | `1` Rule | $r$ | $B_{\min}$ (avg) | 
| ----- | ----- | ----- | ----- | ----- | 
| **Unipolar NRZ** | $0\text{ V}$ | $+V$ | $1$ | $N/2$ | 
| **Polar NRZ-L** | $+V$ | $-V$ | $1$ | $N/2$ | 
| **Polar NRZ-I** | No inversion | Inversion | $1$ | $N/2$ | 
| **Polar RZ** | $-V \to 0$ | $+V \to 0$ | $1/2$ | $N$ | 
| **Manchester** | $+V \to -V$ | $-V \to +V$ | $1/2$ | $N$ | 
| **Diff. Manchester** | Start inversion + mid | No start inv + mid | $1/2$ | $N$ | 
| **Bipolar AMI** | $0\text{ V}$ | Alternating $\pm V$ | $1$ | $N/2$ | 
| **Pseudoternary** | Alternating $\pm V$ | $0\text{ V}$ | $1$ | $N/2$ | 

### Multiple Access Quick Reference

| Protocol | Category | Collision? | Key Mechanism | 
| ----- | ----- | ----- | ----- | 
| **CSMA** | Random | Yes ($T_p$) | Listen before talk (1-p, non-p, $p$-p) | 
| **CSMA/CD** | Random | Detected | Abort + Jam + Binary Exp. Backoff ($T_{fr} \ge 2T_p$) | 
| **CSMA/CA** | Random | Avoided | DIFS/SIFS + Backoff + RTS/CTS + NAV + ACK | 
| **Reservation** | Controlled | No | $N$ reservation minislots before data | 
| **Polling** | Controlled | No | Primary uses `SEL` (send) & `POLL` (receive) | 
| **Token Passing** | Controlled | No | Circulating token on logical ring | 

## 6. Important Technical Points

* **Manchester** and **Differential Manchester** have **no DC component** and **guaranteed self-synchronization**, at the cost of **double bandwidth** ($B_{\min} = N$).

* In **CRC**, Modulo-2 division uses **XOR** (no carry, no borrow). Append $r = \text{deg}(G(x))$ zeros to the dataword.

* $G(x)$ detects all odd-bit errors if and only if $(x+1)$ is a factor of $G(x)$ (even number of `1`s in divisor).

* In **CSMA/CD**, doubling the data rate requires either **doubling minimum frame size** or **halving maximum cable length**.

* **CSMA/CA** uses **SIFS** (shortest wait) for high-priority `ACK`/`CTS` and **DIFS** for normal data contention.

## 7. Frequently Confused Concepts

* **Bit Rate vs. Baud Rate:** Bit rate is bits/sec ($N$); baud rate is signal elements/sec ($S$). They are equal only when $r = 1$.

* **Manchester vs. Differential Manchester:** Manchester encodes `0`/`1` by the *direction* of the mid-bit transition; Differential Manchester encodes `0`/`1` by the *presence or absence of a transition at the start* of the bit.

* **Bipolar AMI vs. Pseudoternary:** AMI alternates $\pm V$ for `1`s (`0` = $0\text{ V}$); Pseudoternary alternates $\pm V$ for `0`s (`1` = $0\text{ V}$).

* **Select vs. Poll:** `Select` = Primary wants to *send* to Secondary; `Poll` = Primary asks Secondary if it has data to *send* to Primary.

## 8. Important University Examination Questions

* **Short-Answer:** Data vs. signal element; DC component & baseline wandering; Manchester vs. Differential Manchester rules; CRC syndrome; 1-p vs. non-p vs. $p$-p CSMA; Hidden terminal problem; Select vs. Poll.

* **Long-Answer:** All line coding schemes with waveforms; CRC encoding/decoding & polynomial error properties; CSMA/CD flowchart + BEB + $T_{fr} \ge 2T_p$; CSMA/CA with RTS/CTS & NAV; Reservation, Polling, and Token Passing.

* **Numerical:** Sketching waveforms for 8-bit strings; $S$ and $B_{\min}$ calculations; CRC binary/polynomial division; CSMA/CD minimum frame size & max cable length.

## 9. One-Page Rapid Revision

* **Line Coding (**$S = c \cdot N / r$**,** $c=0.5$ **avg):**

  * *Unipolar NRZ:* `1`=$+V$, `0`=$0$ ($r=1$, DC problem).

  * *Polar NRZ-L:* `0`=$+V$, `1`=$-V$ ($r=1$). *NRZ-I:* `1`=invert, `0`=same ($r=1$).

  * *Polar RZ:* `1`=$+V\to0$, `0`=$-V\to0$ ($r=0.5$, 3 levels, sync).

  * *Manchester:* `0`=$+V\to-V$, `1`=$-V\to+V$ ($r=0.5$, sync, no DC).

  * *Diff. Manchester:* mid-bit always; `0`=start invert, `1`=no start invert ($r=0.5$).

  * *Bipolar AMI:* `0`=$0$, `1`=alt $\pm V$ ($r=1$, no DC). *Pseudoternary:* `1`=$0$, `0`=alt $\pm V$.

* **CRC:** Append $r = \text{deg}(G(x))$ zeros $\to$ XOR divide by $G$ $\to$ append $r$-bit remainder. Receiver XOR-divides by $G$: `0` = accept, $\ne 0$ = drop. Detects all bursts $\le r$, single-bit (if $x^0=1$), odd errors (if $(x+1) \mid G(x)$).

* **Random Access:**

  * *CSMA:* 1-p (continuous sense, collide high), non-p (random wait), $p$-p (slotted prob $p$).

  * *CSMA/CD (Wired):* Listen while talk $\to$ Jam + BEB ($R \in [0, 2^{\min(K,10)}-1]$). Rule: $T_{fr} \ge 2T_p \implies L_{\min} = B \cdot 2T_p$.

  * *CSMA/CA (Wi-Fi):* DIFS + random backoff + RTS/CTS (sets NAV for hidden terminals) + SIFS + ACK.

* **Controlled Access:** *Reservation* ($N$ minislots) | *Polling* (Primary `SEL`/`POLL`, SPOF) | *Token Passing* (Logical ring, free token, collision-free).