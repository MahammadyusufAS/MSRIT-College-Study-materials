# Unit V: Transport Layer, Congestion Control & Application Layer Protocols

> **Subject:** Computer Networks  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./unit-1.md) | [Unit II](https://www.google.com/search?q=./unit-2.md) | [Unit III](https://www.google.com/search?q=./unit-3.md) | [Unit IV](https://www.google.com/search?q=./unit-4.md) | **Unit V (Current)**

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Key Mechanisms & Diagrams |
| :--- | :--- | :--- |
| **1. Transport Layer** | Process-to-Process Delivery, UDP, TCP | Port/Socket addressing; 8-B UDP vs 20-B TCP header; 3-Way Handshake |
| **2. Congestion Control** | Data Traffic Congestion, Congestion Control, Congestion Control in TCP | Throughput vs Load; Open-loop vs Closed-loop; Slow Start, AIMD, Fast Retransmit/Recovery |
| **3. Application Layer** | DNS (Namespace, Distribution, Resolution), TELNET, Email Architecture, FTP, SNMP (Basic Overview) | Recursive vs Iterative DNS; NVT; SMTP/POP3/IMAP; FTP Dual Connections (20/21); SNMP Manager/Agent/MIB |

---

## 1. Transport Layer

### 1.1 Process-to-Process Delivery

While the Network Layer delivers packets **host-to-host**, multiple applications run simultaneously on a single host. The **Transport Layer** provides **process-to-process** delivery between specific running programs.

- **Port Numbers (16-bit: `0` – `65,535`):**
  - **Well-Known Ports (`0 – 1023`):** Assigned by IANA to standard server processes (e.g., `20/21` FTP, `22` SSH, `23` TELNET, `25` SMTP, `53` DNS, `80` HTTP, `443` HTTPS).
  - **Registered Ports (`1024 – 49,151`):** Assigned to vendor/application protocols (e.g., `3306` MySQL).
  - **Dynamic / Ephemeral Ports (`49,152 – 65,535`):** Temporary client-side ports assigned dynamically by the OS.
- **Socket Address:** The combination of `(IP Address, Port Number)` uniquely identifying a communication endpoint.
- **Multiplexing & Demultiplexing:** At the sender, multiple app sockets are **multiplexed** into transport segments; at the receiver, the transport layer reads the **Destination Port** to **demultiplex** data to the exact target process.

---

### 1.2 User Datagram Protocol (UDP)

**UDP** is a **connectionless, unreliable, lightweight** transport protocol with minimal overhead. It adds only port addressing and an optional checksum over IP.

```text
 0                   1                   2                   3
 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|          Source Port          |       Destination Port        |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|         Total Length          |           Checksum            |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                             Data                              |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
```

- **Fixed 8-Byte Header:**
  1. **Source Port (16 bits):** Port of sending process (`0` if no reply needed).
  2. **Destination Port (16 bits):** Port of receiving process.
  3. **Total Length (16 bits):** Header (8 B) + Data length in bytes (min `8`, max `65,535`).
  4. **Checksum (16 bits):** Covers a **12-byte Pseudo-Header** (Src IP, Dst IP, Protocol=17, UDP Length) + UDP Header + Data. *(Optional in IPv4, **mandatory** in IPv6.)*
- **Why use UDP?** Zero connection-setup delay, no retransmission stalls, tiny 8-byte header, supports **broadcast/multicast**. Ideal for **DNS, DHCP, SNMP, VoIP, and live streaming**.

---

### 1.3 Transmission Control Protocol (TCP)

**TCP** is a **connection-oriented, reliable, full-duplex, byte-stream** transport protocol. It guarantees in-order, error-free delivery with **flow control** (preventing receiver overflow) and **congestion control** (preventing network overload).

```text
 0                   1                   2                   3
 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|          Source Port          |       Destination Port        |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                        Sequence Number                        |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                    Acknowledgment Number                      |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
| HLEN  | Res.  |U|A|P|R|S|F|   |          Window Size          |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|           Checksum            |        Urgent Pointer         |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                    Options (0 to 40 bytes)                    |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
```

#### Key TCP Header Fields
- **Sequence Number (32 bits):** Byte number of the **first byte** of data in this segment (initial `ISN` is chosen randomly during handshake).
- **Acknowledgment Number (32 bits):** **Next byte expected** by the receiver (cumulative ACK).
- **HLEN (4 bits):** Header length in 4-byte words (`5` = 20 B min, `15` = 60 B max).
- **6 Control Flags:** `URG` (Urgent), `ACK` (Ack valid), `PSH` (Push to app immediately), `RST` (Reset connection), `SYN` (Synchronize sequence numbers), `FIN` (Finish/close connection).
- **Window Size (16 bits):** Receiver's advertised buffer space (**rwnd**) in bytes for **Flow Control**.
- **Checksum (16 bits):** **Mandatory**; covers Pseudo-Header + TCP Header + Data.

#### TCP Connection Management: 3-Way Handshake & Termination

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    Note over C,S: Connection Establishment (3-Way Handshake)
    C->>S: SYN (seq = x)
    S-->>C: SYN + ACK (seq = y, ack = x + 1)
    C->>S: ACK (seq = x + 1, ack = y + 1)
    Note over C,S: Full-Duplex Data Transfer
    C->>S: FIN (seq = u)
    S-->>C: ACK (ack = u + 1)
    S-->>C: FIN (seq = v)
    C->>S: ACK (ack = v + 1)
```

#### Comparison: UDP vs. TCP

| Feature | UDP | TCP |
| :--- | :--- | :--- |
| **Connection** | Connectionless | Connection-oriented (3-Way Handshake) |
| **Reliability** | Unreliable (best-effort) | Reliable (ACKs, timers, retransmission) |
| **Ordering** | No ordering guaranteed | Strict byte-stream ordering |
| **Header Size** | **8 bytes** (fixed) | **20–60 bytes** |
| **Flow & Congestion Control** | None | **Yes** (Sliding Window + AIMD) |
| **Use Cases** | DNS, DHCP, SNMP, VoIP, Gaming | HTTP/HTTPS, FTP, SMTP, TELNET/SSH |

---

## 2. Congestion Control

### 2.1 Data Traffic Congestion

**Congestion** occurs when the load on a network (number of packets sent) exceeds the network's capacity to handle them, causing router buffers to overflow, **packet drops**, **sharp queuing delay spikes**, and **throughput collapse**.

```text
  Throughput ^       /---- Ideal
             |      /  /-- Uncontrolled (Congestion Collapse!)
             |     /  / \
             |    /  /   \_____
             +---------------------> Offered Load
```

- **Open-Loop Congestion Control (Prevention):** Policies applied *before* congestion happens (Retransmission policy, Window policy, Acknowledgment policy, Discarding policy, Admission policy).
- **Closed-Loop Congestion Control (Removal):** Mechanisms that detect and alleviate congestion *after* it occurs (Backpressure, Choke packets, Implicit signaling via packet loss/timeout, Explicit Congestion Notification / ECN).

---

### 2.2 Congestion Control in TCP

TCP adjusts its sending rate using a **Congestion Window (`cwnd`)** alongside the receiver's advertised window (`rwnd`):
$$\text{Effective Window} = \min(\text{cwnd}, \text{rwnd})$$

TCP uses a **Slow-Start Threshold (`ssthresh`)** and **three phases**:

1. **Slow Start (Exponential Growth):**
   - Begins with `cwnd = 1 MSS` (Maximum Segment Size).
   - Every received ACK **increases `cwnd` by `1 MSS`**, which **doubles `cwnd` every RTT** (`1, 2, 4, 8, 16...`).
   - Continues until `cwnd >= ssthresh` (or a loss occurs).
2. **Congestion Avoidance (Additive Increase):**
   - Once `cwnd >= ssthresh`, growth slows to **linear**: `cwnd` increases by **`1 MSS` per RTT** (`Additive Increase`).
3. **Congestion Detection (Multiplicative Decrease):**
   - **Severe Loss (Retransmission Timeout — RTO):** Sets `ssthresh = cwnd / 2`, resets **`cwnd = 1 MSS`**, and restarts **Slow Start**.
   - **Mild Loss (3 Duplicate ACKs — Fast Retransmit & Fast Recovery):** Retransmits missing segment immediately without waiting for timeout; sets `ssthresh = cwnd / 2` and **`cwnd = ssthresh`** (TCP Reno), continuing in **Congestion Avoidance** (skips Slow Start).

```mermaid
flowchart LR
    SS["Slow Start<br/>cwnd doubles / RTT<br/>(Exponential)"] -->|"cwnd >= ssthresh"| CA["Congestion Avoidance<br/>cwnd += 1 MSS / RTT<br/>(Linear - AI)"]
    CA -->|"Timeout (RTO)"| TO["ssthresh = cwnd / 2<br/>cwnd = 1 MSS"] --> SS
    CA -->|"3 Duplicate ACKs"| FR["Fast Retransmit & Recovery<br/>ssthresh = cwnd / 2<br/>cwnd = ssthresh"] --> CA
```

---

#### Solved Problem: TCP Congestion Window Trace

**Problem 1 (TCP Reno `cwnd` Evolution):**  
A TCP connection starts with `cwnd = 1 MSS` and `ssthresh = 8 MSS`. Trace `cwnd` for RTT 1 to RTT 8 if a **Timeout** occurs after RTT 5, and **3 Duplicate ACKs** occur after RTT 8 (assume floor division if odd).

*Solution:*
- **RTT 1:** `1 MSS` (Slow Start)
- **RTT 2:** `2 MSS`
- **RTT 3:** `4 MSS`
- **RTT 4:** `8 MSS` (Reaches `ssthresh = 8` $\to$ switches to **Congestion Avoidance**)
- **RTT 5:** `9 MSS` (Linear `+1`) $\to$ **Timeout occurs!**
  - New `ssthresh = 9 / 2 = 4 MSS`, **`cwnd = 1 MSS`** (Slow Start).
- **RTT 6:** `2 MSS`
- **RTT 7:** `4 MSS` (Reaches `ssthresh = 4` $\to$ Congestion Avoidance)
- **RTT 8:** `5 MSS` $\to$ **3 Duplicate ACKs occur!**
  - New `ssthresh = 5 / 2 = 2 MSS`, **`cwnd = 2 MSS`** (Fast Recovery $\to$ Congestion Avoidance).

---

## 3. Application Layer

### 3.1 Domain Name System (DNS)

**Purpose:** Translates human-readable domain names (e.g., `www.msrit.edu`) into machine-routable **IP addresses** (e.g., `14.139.x.x`). Uses **UDP Port 53** for queries (and TCP Port 53 for zone transfers / large responses).

#### Namespace & Domain Name Space
- **Flat Namespace:** Single unstructured list (unscalable).
- **Hierarchical Namespace:** Inverted tree structure of up to 128 levels, starting at the **Root (`.`)**:
  - **Top-Level Domains (TLDs):** Generic (`.com`, `.org`, `.edu`, `.gov`) and Country-Code (`.in`, `.uk`, `.us`).
  - **FQDN (Fully Qualified Domain Name):** Complete path from host to root ending with a dot (e.g., `mail.cs.msrit.edu.`).

#### Distribution of Name Space & DNS in the Internet
No single server holds the entire Internet's DNS database. The tree is divided into **Zones**, each managed by an **Authoritative Name Server** (Primary stores the master file; Secondary mirrors it for redundancy).
- **Internet DNS Domains:** **Generic Domains** (`.com`, `.edu`), **Country Domains** (`.in`), and **Inverse Domain** (`in-addr.arpa` for IP-to-name reverse lookup).

#### DNS Resolution: Recursive vs. Iterative

1. **Recursive Resolution:** The client asks its **Local DNS Resolver**, which takes full responsibility for contacting Root, TLD, and Authoritative servers and returning the final IP to the client.
2. **Iterative Resolution:** When the Local Resolver queries the Root Server, the Root Server does **not** fetch the answer itself; it returns a **referral** to the TLD Server, which refers to the Authoritative Server, until the IP is found (and **cached** with a TTL).

```mermaid
sequenceDiagram
    participant C as Client
    participant L as Local Resolver
    participant R as Root Server (.)
    participant T as TLD Server (.edu)
    participant A as Auth Server (msrit.edu)
    C->>L: Recursive Query: www.msrit.edu?
    L->>R: Iterative Query
    R-->>L: Referral to .edu TLD
    L->>T: Iterative Query
    T-->>L: Referral to msrit.edu Auth
    L->>A: Iterative Query
    A-->>L: IP Address
    L-->>C: Final IP Address (Cached)
```

---

### 3.2 Remote Logging — TELNET

**TELNET (TErminaL NETwork)** (TCP **Port 23**) enables a user on a local client to log into a remote server and execute commands as if physically connected.

- **Problem Solved:** Different operating systems use different character encodings and keyboard control sequences (e.g., Windows `CR+LF` vs. Unix `LF`).
- **NVT (Network Virtual Terminal):** TELNET defines a universal intermediate character set (**NVT**). The client translates local keystrokes into NVT format; the remote server translates NVT into its native OS format.
- **Security Limitation:** TELNET transmits **everything (including passwords) in plaintext**. In modern networks, it is replaced by **SSH (Secure Shell, Port 22)** which encrypts all traffic.

---

### 3.3 Electronic Mail Architecture

Email uses a **store-and-forward** architecture built on three core components:
1. **User Agent (UA):** Email client (e.g., Thunderbird, Outlook, Gmail web UI) used to compose, read, and reply to messages.
2. **Mail Transfer Agent (MTA):** Uses **SMTP (Simple Mail Transfer Protocol, TCP Port 25)** to **push** messages from sender's UA $\to$ sender's mail server $\to$ receiver's mail server.
3. **Message Access Agent (MAA):** Used by the receiver's UA to **pull** messages from their mail server:
   - **POP3 (Post Office Protocol v3, Port 110):** Downloads emails to local device and typically deletes them from the server (simple, single-device).
   - **IMAP (Internet Message Access Protocol, Port 143):** Keeps emails on the server, supports folders, partial downloads, and multi-device synchronization.

```text
  [Sender UA] --SMTP(25)--> [Sender Mail Server] --SMTP(25)--> [Receiver Mail Server] --POP3/IMAP--> [Receiver UA]
```

> **Additional Knowledge — MIME (Multipurpose Internet Mail Extensions):** SMTP originally supported only 7-bit ASCII text. **MIME** encodes non-ASCII attachments (images, PDFs, audio, UTF-8 text) into ASCII-safe format for SMTP transport.

---

### 3.4 File Transfer Protocol (FTP)

**FTP** transfers files reliably between client and server using **two separate TCP connections** simultaneously (**out-of-band control**):
1. **Control Connection (TCP Port 21):** Remains open for the entire session; carries commands (`USER`, `PASS`, `GET`, `PUT`) and status codes.
2. **Data Connection (TCP Port 20):** Opened only when transferring a file or directory listing, then closed immediately after.
- **Modes:** **Active Mode** (server initiates data connection from Port 20 to client) vs. **Passive Mode (`PASV`)** (client initiates data connection to a server-specified port—firewall/NAT friendly).

---

### 3.5 Network Management: SNMP (Basic Overview)

**SNMP (Simple Network Management Protocol)** (UDP **Ports 161/162**) monitors and manages network devices (routers, switches, servers, printers).

- **Three Core Components:**
  1. **SNMP Manager (NMS):** Central monitoring workstation that queries devices and receives alerts.
  2. **SNMP Agent:** Software running on each managed device that collects local metrics (CPU, interface errors, traffic counters).
  3. **MIB (Management Information Base):** Hierarchical database of managed objects/variables on the agent, defined using **SMI (Structure of Management Information)** rules.
- **Core Operations:** `GetRequest` (read metric), `SetRequest` (modify config), `GetResponse` (agent reply), and **`Trap`** (unsolicited alert sent by agent to manager on Port 162 when a link fails or threshold trips).

---

## 4. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. Distinguish between Well-known, Registered, and Ephemeral ports.
2. Why does UDP include a pseudo-header in its checksum?
3. State the difference between `cwnd` and `rwnd` in TCP.
4. What is the difference between Slow Start and Congestion Avoidance?
5. Distinguish between Recursive and Iterative DNS resolution.
6. What is the role of NVT in TELNET?
7. Compare POP3 and IMAP.
8. Why does FTP use two separate TCP connections?
9. List the three main components of SNMP.

### Long-Answer Questions (6–10 Marks)
1. Draw and explain the TCP segment header, 3-Way Handshake, and 4-Way Connection Termination.
2. Compare TCP and UDP headers, services, and applications.
3. Explain TCP Congestion Control (Slow Start, Congestion Avoidance, Fast Retransmit, Fast Recovery) with a neat diagram.
4. Explain DNS architecture (Namespace, Zones, Authoritative/TLD/Root servers) and trace Recursive vs. Iterative resolution.
5. Explain Electronic Mail architecture showing UA, MTA (SMTP), and MAA (POP3/IMAP).
6. Explain FTP's dual-connection architecture and give a basic overview of SNMP.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Transport Layer:** Provides process-to-process delivery via 16-bit ports (`0–1023` well-known, `1024–49151` registered, `49152–65535` ephemeral). **UDP** (8-B header, connectionless, unreliable, fast). **TCP** (20–60 B header, connection-oriented via 3-way handshake `SYN / SYN-ACK / ACK`, reliable byte stream, flow control via `rwnd`, congestion control via `cwnd`).
- **Congestion Control:** Occurs when load exceeds capacity (throughput collapses). Open-loop (prevention) vs Closed-loop (removal). **TCP Congestion Control** uses `cwnd` & `ssthresh`: **Slow Start** (exponential, doubles/RTT), **Congestion Avoidance** (linear `+1 MSS`/RTT), **Timeout** (`ssthresh = cwnd/2, cwnd = 1`), **3 Dup ACKs** (Fast Retransmit/Recovery: `ssthresh = cwnd/2, cwnd = ssthresh`).
- **Application Layer:** **DNS** (UDP/TCP 53, hierarchical namespace, zones, Recursive vs Iterative resolution). **TELNET** (TCP 23, NVT intermediate format, plaintext). **Email** (UA, MTA via **SMTP** Port 25 push, MAA via **POP3** 110 / **IMAP** 143 pull). **FTP** (Control Port 21 + Data Port 20). **SNMP** (UDP 161/162: Manager, Agent, MIB, SMI, `Get`/`Set`/`Trap`).

## 2. Important Definitions
- **Socket Address:** Combination of IP address and Port number identifying an application endpoint.
- **Congestion Window (`cwnd`):** Sender-side limit controlling how much unacknowledged data TCP can inject into the network.
- **NVT (Network Virtual Terminal):** Standard virtual character interface used by TELNET to bridge heterogeneous OS terminals.
- **MIB (Management Information Base):** Structured collection of manageable objects/counters maintained by an SNMP agent.

## 3. Important Formulas and Numerical Concepts
- **Effective TCP Window:** $\text{Window} = \min(\text{cwnd}, \text{rwnd})$
- **Slow Start:** $\text{cwnd}_{k+1} = 2 \times \text{cwnd}_k$ (per RTT, while $\text{cwnd} < \text{ssthresh}$)
- **Congestion Avoidance:** $\text{cwnd}_{k+1} = \text{cwnd}_k + 1\text{ MSS}$ (per RTT)
- **Timeout:** $\text{ssthresh} = \lfloor \text{cwnd}/2 \rfloor$, $\text{cwnd} = 1\text{ MSS}$
- **3 Dup ACKs (Reno):** $\text{ssthresh} = \lfloor \text{cwnd}/2 \rfloor$, $\text{cwnd} = \text{ssthresh}$

## 4. Important Diagrams
```text
TCP 3-Way Handshake:  Client --[SYN]--> Server --[SYN+ACK]--> Client --[ACK]--> Server
FTP Dual Connections: Client <==[Control: Port 21 (Persistent)]==> Server
                      Client <==[Data:    Port 20 (Per File)]====> Server
```

## 5. Comparison Tables
- **TCP vs. UDP:** See Section 1.3 table.
- **SMTP vs. POP3 vs. IMAP:** SMTP (Port 25, Push MTA-to-MTA); POP3 (Port 110, Pull & delete/local); IMAP (Port 143, Pull & sync folders on server).

## 6. Important Technical Points
- **UDP** header is **8 bytes**; **TCP** minimum header is **20 bytes**.
- **DNS** uses **UDP 53** for standard queries and **TCP 53** for zone transfers.
- **FTP** keeps Port 21 open for the whole session and opens/closes Port 20 per file transfer.
- **SNMP Trap** is an asynchronous alert sent by the **Agent $\to$ Manager** on UDP Port 162.

## 7. Frequently Confused Concepts
- **Flow Control vs. Congestion Control:** Flow control (`rwnd`) protects the **receiver** from overflowing; congestion control (`cwnd`) protects the **network** (routers) from overloading.
- **Recursive vs. Iterative DNS:** In Recursive, the queried server fetches the final answer; in Iterative, the queried server returns the next referral.
- **SMTP vs. POP3/IMAP:** SMTP *pushes* mail to servers; POP3/IMAP *pull* mail from the receiver's server to the user's client.

## 8. Important University Examination Questions
- **Short:** Port ranges; UDP pseudo-header; `cwnd` vs `rwnd`; Slow Start vs Congestion Avoidance; Recursive vs Iterative DNS; NVT; POP3 vs IMAP; FTP 20/21; SNMP components.
- **Long:** TCP header & 3-way handshake; TCP vs UDP; TCP Congestion Control phases; DNS resolution; Email architecture; FTP & SNMP.
- **Numerical:** Tracing TCP `cwnd` & `ssthresh` across RTTs with Timeout and 3 Duplicate ACKs.

## 9. One-Page Rapid Revision
- **Ports:** FTP `20/21`, TELNET `23`, SMTP `25`, DNS `53`, HTTP `80`, POP3 `110`, IMAP `143`, SNMP `161/162`, HTTPS `443`.
- **UDP (8 B):** Src/Dst Port, Length, Checksum. Connectionless, fast, multicast-ready.
- **TCP (20–60 B):** Seq, Ack, Flags (`SYN,ACK,FIN,RST,PSH,URG`), `rwnd`. 3-Way Handshake (`SYN`, `SYN+ACK`, `ACK`).
- **TCP Congestion:** $\min(\text{cwnd}, \text{rwnd})$. Slow Start ($\times 2$/RTT) $\to$ Congestion Avoidance ($+1$/RTT) $\to$ Timeout (`cwnd=1`, `ssthresh=cwnd/2`) / 3 Dup ACKs (`cwnd=ssthresh=cwnd/2`).
- **DNS:** Hierarchical zones (Root $\to$ TLD $\to$ Auth); Recursive (client$\leftrightarrow$local) + Iterative (local$\leftrightarrow$servers).
- **App Protocols:** *TELNET* (NVT, plaintext) | *Email* (UA + SMTP push + POP3/IMAP pull) | *FTP* (21 Control + 20 Data) | *SNMP* (Manager, Agent, MIB, `Get/Set/Trap`).
