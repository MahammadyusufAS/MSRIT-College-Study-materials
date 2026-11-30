# Unit III: Network Layer — Logical Addressing & Internet Protocol (IPv4 & IPv6)

> **Subject:** Computer Networks  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./unit-1.md) | [Unit II](https://www.google.com/search?q=./unit-2.md) | **Unit III (Current)** | [Unit IV](https://www.google.com/search?q=./unit-4.md) | [Unit V](https://www.google.com/search?q=./unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Problem-Solving Focus |
| :--- | :--- | :--- |
| **1. Logical Addressing** | IPv4 Addresses, Address Space, Notations, Classful & Classless (CIDR) Addressing, NAT, IPv6 Addresses | Class identification; finding Network/Broadcast/Host range; CIDR block design & VLSM |
| **2. Internet Protocol (IPv4)** | IPv4 Datagram Format, Fragmentation, Checksum, Options | Computing fragment sizes, MF flags, and 8-byte offsets; 1's-complement checksum |
| **3. IPv6 & Transition** | IPv6 Packet Format, Advantages over IPv4, IPv4-to-IPv6 Transition (Dual Stack, Tunneling, Header Translation) | Comparing IPv4 vs IPv6 headers; selecting transition strategies |

---

## 1. Logical Addressing

### 1.1 IPv4 Addresses, Address Space & Notations

An **IPv4 address** is a **32-bit** logical address that uniquely and universally identifies the connection of a host or router to the Internet. (It identifies a *network interface*, not the physical machine itself—if a router connects to three networks, it has three IPv4 addresses.)

- **Address Space:** The total number of addresses available in a protocol. For an $N$-bit address, the address space is $2^N$.
  - For IPv4 ($N = 32$):
    $$\text{Address Space} = 2^{32} = 4{,}294{,}967{,}296 \approx 4.29 \times 10^9 \text{ addresses}$$

#### Three Notations for IPv4 Addresses

1. **Binary Notation:** 32 bits grouped into 4 octets (bytes):
   `01110101 10010101 00011101 00000010`
2. **Dotted-Decimal Notation:** Most common human-readable form; each 8-bit octet is converted to a decimal integer between `0` and `255`, separated by dots:
   `117.149.29.2`
3. **Hexadecimal Notation:** Used in network programming and packet dumps; each 4 bits becomes 1 hex digit (8 hex digits total):
   `0x75951D02`

---

### 1.2 Classful Addressing

In the original IPv4 architecture, the 32-bit address space was partitioned into **five fixed classes** (**A, B, C, D, E**). The class of an address is determined by its **leading bits** (in binary) or its **first octet** (in dotted-decimal).

```text
  Class A: [ 0 |   NetID (7 bits)   |             HostID (24 bits)             ]
  Class B: [ 1 0 |      NetID (14 bits)      |         HostID (16 bits)        ]
  Class C: [ 1 1 0 |          NetID (21 bits)           |    HostID (8 bits)   ]
  Class D: [ 1 1 1 0 |                Multicast Address (28 bits)              ]
  Class E: [ 1 1 1 1 |               Reserved for Future Use (28 bits)         ]
```

| Class | Leading Bits | First Octet Range | Default Mask (CIDR) | Networks | Hosts per Network ($2^h - 2$) | Purpose |
| :---: | :---: | :---: | :--- | :--- | :--- | :--- |
| **A** | `0` | `0 – 127` | `255.0.0.0` (`/8`) | $2^7 = 128$ (126 usable) | $2^{24} - 2 = 16{,}777{,}214$ | Very large organizations |
| **B** | `10` | `128 – 191` | `255.255.0.0` (`/16`) | $2^{14} = 16{,}384$ | $2^{16} - 2 = 65{,}534$ | Mid-sized organizations / universities |
| **C** | `110` | `192 – 223` | `255.255.255.0` (`/24`) | $2^{21} = 2{,}097{,}152$ | $2^{8} - 2 = 254$ | Small businesses / LANs |
| **D** | `1110` | `224 – 239` | Not applicable | — | — | **Multicasting** |
| **E** | `1111` | `240 – 255` | Not applicable | — | — | **Reserved / Experimental** |

> **Why subtract 2 for usable hosts ($2^h - 2$)?**  
> In every subnet/network, two addresses are reserved and cannot be assigned to hosts:
> 1. **All-0s HostID:** The **Network Address** (identifies the network itself).
> 2. **All-1s HostID:** The **Direct Broadcast Address** (reaches all hosts on that network).

#### Special IPv4 Addresses
- `0.0.0.0`: *This host* (used during bootstrapping like DHCP before obtaining an IP).
- `255.255.255.255`: *Limited broadcast address* (all hosts on the local network; routers do not forward it).
- `127.0.0.0/8` (e.g., `127.0.0.1`): *Loopback address* (testing local TCP/IP stack; never leaves the host).
- **Private IPv4 Ranges (RFC 1918 — Non-routable on public Internet):**
  - Class A: `10.0.0.0` – `10.255.255.255` (`10.0.0.0/8`)
  - Class B: `172.16.0.0` – `172.31.255.255` (`172.16.0.0/12`)
  - Class C: `192.168.0.0` – `192.168.255.255` (`192.168.0.0/16`)

#### Drawback of Classful Addressing (Why CIDR replaced it)
Classful addressing caused **massive address depletion**:
- Class A ($16.7$ million hosts) was far too large for almost any organization (wasting millions of IPs).
- Class C ($254$ hosts) was too small for most mid-sized companies.
- Class B ($65{,}534$ hosts) quickly ran out because everyone requested Class B.

---

### 1.3 Classless Addressing (CIDR)

**Classless Inter-Domain Routing (CIDR)** eliminates rigid A/B/C boundaries by allowing variable-length network prefixes.

#### Slash Notation (`a.b.c.d / n`)
- **`n`** (from `0` to `32`) is the **Prefix Length** (number of bits in the **NetID**).
- **`32 - n`** is the **Suffix Length** (number of bits in the **HostID**).

#### Three Rules for a Valid CIDR Block
1. The addresses in a block must be **contiguous**.
2. The total number of addresses in the block must be a **power of 2** ($2^{32 - n}$).
3. The **first address (Network Address)** must be **evenly divisible** by the block size ($2^{32 - n}$), i.e., its rightmost $(32 - n)$ bits must all be `0`.

#### Essential Formulas for Any CIDR Address `IP / n`
1. **Total Addresses in Block:** $N = 2^{32 - n}$
2. **Usable Host Addresses:** $N_{\text{usable}} = 2^{32 - n} - 2$ *(for $n \le 30$)*
3. **First Address (Network ID):** `IP AND Mask` (set last $32 - n$ bits to `0`)
4. **Last Address (Broadcast ID):** `IP OR (~Mask)` (set last $32 - n$ bits to `1`)

---

### 1.4 Solved Problems: Classful & Classless Addressing

**Problem 1 (Classful Identification):**  
Find the class, network address, broadcast address, and usable host range for `192.168.15.77`.

*Solution:*
- First octet = `192` (lies in `192–223`) $\implies$ **Class C** (default mask `/24` or `255.255.255.0`).
- **Network Address:** `192.168.15.0`
- **Broadcast Address:** `192.168.15.255`
- **Usable Host Range:** `192.168.15.1` to `192.168.15.254` ($254$ hosts).

**Problem 2 (CIDR Block Analysis):**  
A host is assigned the address `167.199.170.82/27`. Find: (a) Subnet mask, (b) Number of addresses, (c) First address, (d) Last address, (e) Usable host range.

*Solution:*
- Prefix $n = 27 \implies$ Host bits $= 32 - 27 = 5$.
- **(a) Subnet Mask:** `27` ones followed by `5` zeros:  
  `11111111.11111111.11111111.11100000` = **`255.255.255.224`**
- **(b) Number of Addresses:** $2^5 = 32$ addresses ($30$ usable hosts).
- **(c) First Address (Network ID):**  
  Last octet `82` in binary = `01010010`. Mask last octet `224` = `11100000`.  
  Bitwise AND: `01010010 AND 11100000` = `01000000` = **`64`**.  
  *(Shortcut: Block size $= 256 - 224 = 32$. Multiples of 32 are `0, 32, 64, 96...`. `82` falls in `[64, 95]`.)*  
  First address = **`167.199.170.64`**.
- **(d) Last Address (Broadcast ID):** `64 + 32 - 1 = 95` $\implies$ **`167.199.170.95`**.
- **(e) Usable Host Range:** **`167.199.170.65`** to **`167.199.170.94`**.

**Problem 3 (Subnetting & VLSM — Variable Length Subnet Masking):**  
An organization is granted the block `192.168.10.0/24`. Design subnets for three departments:
- Dept A: **100 hosts**
- Dept B: **50 hosts**
- Dept C: **25 hosts**

*Solution (Always allocate **largest requirement first** to preserve contiguous alignment):*
1. **Dept A (needs 100 hosts):**  
   Smallest $2^h - 2 \ge 100 \implies h = 7$ ($2^7 - 2 = 126$ usable hosts).  
   Prefix $= 32 - 7 = /25$ (block size $128$, mask `255.255.255.128`).  
   - Block: **`192.168.10.0/25`** (Range: `.0` – `.127`; Usable: `.1` – `.126`; Broadcast: `.127`).
2. **Dept B (needs 50 hosts):**  
   Smallest $2^h - 2 \ge 50 \implies h = 6$ ($2^6 - 2 = 62$ usable hosts).  
   Prefix $= 32 - 6 = /26$ (block size $64$, mask `255.255.255.192`).  
   - Next available address is `.128` $\implies$ **`192.168.10.128/26`** (Range: `.128` – `.191`; Usable: `.129` – `.190`; Broadcast: `.191`).
3. **Dept C (needs 25 hosts):**  
   Smallest $2^h - 2 \ge 25 \implies h = 5$ ($2^5 - 2 = 30$ usable hosts).  
   Prefix $= 32 - 5 = /27$ (block size $32$, mask `255.255.255.224`).  
   - Next available address is `.192` $\implies$ **`192.168.10.192/27`** (Range: `.192` – `.223`; Usable: `.193` – `.222`; Broadcast: `.223`).
- *(Remaining unused block: `192.168.10.224/27`.)*

---

### 1.5 Network Address Translation (NAT)

**Why NAT exists:** IPv4's 32-bit address space ran out of public addresses. **NAT** allows an entire organization or home network to use **private IPv4 addresses** internally while sharing **one (or a small pool of) public IPv4 address(es)** on the Internet.

#### Working Mechanism (NAPT / PAT — Port Address Translation)
1. **Outgoing Packet:** A private host (`192.168.1.10`, port `5001`) sends a packet to a web server (`142.250.190.46`, port `80`).
2. **NAT Router Translation:** The NAT router replaces the **Source IP** with its public WAN IP (`203.0.113.5`) and assigns a unique **Source Port** (`61001`), recording the mapping in its **NAT Translation Table**.
3. **Incoming Reply:** When the reply returns to `203.0.113.5:61001`, the NAT router looks up port `61001` in its table and rewrites the destination back to `192.168.1.10:5001`.

```mermaid
flowchart LR
    H1["Host 1<br/>192.168.1.10:5001"] -->|"Src: 192.168.1.10:5001"| NAT["NAT Router<br/>Public IP: 203.0.113.5<br/>Table: 61001 <-> 192.168.1.10:5001"]
    NAT -->|"Src: 203.0.113.5:61001"| SRV["Web Server<br/>142.250.190.46:80"]
```

- **Advantages:** Conserves IPv4 addresses; hides internal topology (basic privacy/security); allows changing ISPs without renumbering internal hosts.
- **Limitations:** Violates end-to-end IP principle; complicates peer-to-peer apps and inbound server hosting (requires port forwarding); breaks protocols that embed IP addresses inside the payload.

---

### 1.6 IPv6 Addresses

To solve IPv4 exhaustion permanently, **IPv6** uses **128-bit** addresses:
$$\text{IPv6 Address Space} = 2^{128} \approx 3.4 \times 10^{38} \text{ addresses}$$

#### Colon-Hexadecimal Notation & Abbreviation Rules
An IPv6 address is written as **8 groups of 4 hexadecimal digits** separated by colons (`:`):
`FDEC:0074:0000:0000:0000:B0FF:0000:FFF0`

Two standard compression rules:
1. **Leading Zero Suppression:** Omit leading zeros within each 16-bit group (`0074` $\to$ `74`, `0000` $\to$ `0`).
   Result: `FDEC:74:0:0:0:B0FF:0:FFF0`
2. **Zero Compression (`::`):** A **single** contiguous sequence of all-zero groups may be replaced by `::` (**used at most once** per address to avoid ambiguity).
   Result: `FDEC:74::B0FF:0:FFF0`

#### IPv6 Address Categories
1. **Unicast:** Identifies a single interface (one-to-one delivery).
2. **Anycast:** Assigned to a group of interfaces (usually on different nodes); a packet sent to an anycast address is delivered to the **nearest** interface (one-to-nearest).
3. **Multicast:** Identifies a group of interfaces; a packet is delivered to **all** interfaces in the group (one-to-many). *(Note: IPv6 has **no broadcast** address—multicast replaces it.)*

---

## 2. Internet Protocol (IPv4 & IPv6)

### 2.1 IPv4 Datagram Format

The Network Layer encapsulates Transport segments inside an **IPv4 Datagram**, which consists of a **Header (20 to 60 bytes)** and a **Payload (Data)**.

```text
 0                   1                   2                   3
 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|Version|  HLEN |  Service Type |          Total Length         |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|         Identification        |Flags|   Fragmentation Offset  |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|  Time to Live |   Protocol    |        Header Checksum        |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                       Source IP Address                       |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                    Destination IP Address                     |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                    Options (0 to 40 bytes)                    |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                             Data                              |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
```

#### Key Header Fields
- **Version (4 bits):** IP version (`4` for IPv4).
- **HLEN / IHL (4 bits):** Header Length in **4-byte (32-bit) words**. Minimum value is `5` ($5 \times 4 = 20\text{ bytes}$); maximum is `15` ($15 \times 4 = 60\text{ bytes}$).
- **Service Type / DSCP + ECN (8 bits):** Specifies QoS/priority handling (Differentiated Services) and Explicit Congestion Notification.
- **Total Length (16 bits):** Total datagram length (header + data) in **bytes** (max $2^{16}-1 = 65{,}535\text{ bytes}$).
- **Identification (16 bits):** Unique ID shared by all fragments belonging to the same original datagram.
- **Flags (3 bits):**
  - Bit 0: Reserved (always `0`).
  - Bit 1 (**DF — Don't Fragment**): `1` = router must not fragment; drop and send ICMP error if packet exceeds MTU.
  - Bit 2 (**MF — More Fragments**): `1` = more fragments follow; `0` = this is the last (or only) fragment.
- **Fragmentation Offset (13 bits):** Position of this fragment's payload relative to the original datagram's payload, measured in **8-byte units**.
- **Time to Live — TTL (8 bits):** Hop-count limit decremented by `1` at each router. When `TTL = 0`, the packet is discarded (prevents routing loops).
- **Protocol (8 bits):** Identifies the upper-layer protocol carrying the payload (e.g., `1` = ICMP, `6` = TCP, `17` = UDP).
- **Header Checksum (16 bits):** Error-detection checksum covering **only the IPv4 header** (recomputed at every router because TTL changes).
- **Source & Destination IP Addresses (32 bits each):** End-to-end logical addresses.

---

### 2.2 IPv4 Fragmentation

Every physical link has a **Maximum Transmission Unit (MTU)**—the largest payload an L2 frame can carry (e.g., Ethernet MTU $= 1500\text{ bytes}$). If an IPv4 datagram is larger than the outgoing link's MTU, the router fragments it into smaller datagrams; **only the final destination host** reassembles them.

#### Rules for Fragmentation
1. Every fragment gets its own **20-byte IP header** (with the same `Identification`).
2. The **data payload** of every fragment except the last **must be a multiple of 8 bytes** (because Fragment Offset counts in 8-byte blocks).
3. $\text{Fragment Offset} = \frac{\text{Starting Byte Index of Payload}}{8}$.

---

#### Solved Problem: IPv4 Fragmentation

**Problem 4 (Fragmentation Calculation):**  
An IPv4 datagram has a total length of **4000 bytes** (including a 20-byte header) and arrives at a router whose outgoing link has an **MTU of 1500 bytes**. Show the fragments created, including Total Length, MF flag, and Fragmentation Offset for each.

*Solution:*
- Original Header $= 20\text{ bytes}$; Original Payload $= 4000 - 20 = 3980\text{ bytes}$ (bytes `0` to `3979`).
- Max payload per fragment $= \text{MTU} - \text{Header} = 1500 - 20 = 1480\text{ bytes}$.
- Check if `1480` is divisible by `8`: $1480 / 8 = 185$ (Exact!).

| Fragment | Payload Bytes | Payload Size | Header | Total Length | MF Flag | Fragment Offset |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| **1** | `0 – 1479` | $1480\text{ B}$ | $20\text{ B}$ | **$1500\text{ B}$** | **`1`** | $0 / 8 =$ **`0`** |
| **2** | `1480 – 2959` | $1480\text{ B}$ | $20\text{ B}$ | **$1500\text{ B}$** | **`1`** | $1480 / 8 =$ **`185`** |
| **3** | `2960 – 3979` | $1020\text{ B}$ | $20\text{ B}$ | **$1040\text{ B}$** | **`0`** | $2960 / 8 =$ **`370`** |

*(Check: $1480 + 1480 + 1020 = 3980\text{ bytes}$.)*

---

### 2.3 IPv4 Header Checksum (1's-Complement Arithmetic)

The IPv4 header checksum protects **only the header** (not the payload, which is checked by TCP/UDP).

#### Sender Steps
1. Set the `Checksum` field to `0x0000`.
2. Divide the header into **16-bit (2-byte) words**.
3. Sum all 16-bit words using **1's-complement addition** (any carry out of the 16th bit is **wrapped around** and added back to the LSB).
4. Take the **1's-complement** (bitwise NOT) of the final sum and place it in the `Checksum` field.

#### Receiver Steps
1. Sum all 16-bit words of the received header (including the received `Checksum` field).
2. Take the 1's-complement of the sum.
3. If the result is **`0x0000`** (meaning the raw sum was `0xFFFF`), **accept**; otherwise **drop** the packet.

---

#### Solved Problem: IPv4 Checksum

**Problem 5 (16-bit Checksum Calculation):**  
Suppose a simplified header has three 16-bit words: `0x4500`, `0x003C`, `0x1C46` (with Checksum initially `0x0000`). Compute the checksum in binary/hex.

*Solution:*
1. Add first two words:
   `0x4500` (`0100 0101 0000 0000`) + `0x003C` (`0000 0000 0011 1100`) = `0x453C` (`0100 0101 0011 1100`)
2. Add third word:
   `0x453C` + `0x1C46` = `0x6182` (`0110 0001 1000 0010`), no carry.
3. Take 1's-complement (flip every bit):
   `0110 0001 1000 0010` $\xrightarrow{\text{NOT}}$ `1001 1110 0111 1101` = **`0x9E7D`**.
4. **Verification at Receiver:**  
   `0x6182 + 0x9E7D = 0xFFFF`. Complement of `0xFFFF` = **`0x0000`** $\implies$ Valid!

---

### 2.4 IPv4 Options

Options (0 to 40 bytes) allow optional control functions for diagnostics, testing, or security:
- **Single-Byte Options:**
  - **No Operation (NOP):** 1-byte filler used to align subsequent options on 32-bit boundaries.
  - **End of Option (EOO):** Marks the end of the option list (padding with zeros follows).
- **Multi-Byte Options:**
  - **Record Route:** Records the IP addresses of routers (up to 9) that handle the datagram.
  - **Strict Source Route:** Sender specifies the *exact* mandatory sequence of routers.
  - **Loose Source Route:** Sender specifies a list of routers that *must* be visited, though others may appear in between.
  - **Timestamp:** Records both the IP address and arrival time at each router.

---

### 2.5 IPv6 Packet Format & Advantages

IPv6 replaces IPv4's variable-length, complex header with a **fixed 40-byte Base Header** followed by optional **Extension Headers** and the Payload.

```text
 0                   1                   2                   3
 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|Version| Traffic Class |              Flow Label               |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|         Payload Length        |  Next Header  |   Hop Limit   |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                                                               |
+                                                               +
|                                                               |
+                   Source IPv6 Address (128 bits)              +
|                                                               |
+                                                               +
|                                                               |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                                                               |
+                                                               +
|                                                               |
+                Destination IPv6 Address (128 bits)            +
|                                                               |
+                                                               +
|                                                               |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
```

#### Key Advantages of IPv6 over IPv4

| Feature | IPv4 | IPv6 |
| :--- | :--- | :--- |
| **Address Size** | 32 bits ($\sim 4.29 \times 10^9$) | **128 bits** ($\sim 3.4 \times 10^{38}$) |
| **Header Length** | Variable (20–60 bytes) | **Fixed 40 bytes** (faster router processing) |
| **Header Checksum** | Present (recomputed at every hop) | **Removed** (L2 & L4 already check errors) |
| **Fragmentation** | Performed by routers & sender | **Only by sender** (via Path MTU Discovery) |
| **Options** | Inside fixed header (slows routers) | Moved to **Extension Headers** (`Next Header` chain) |
| **Security (IPsec)** | Optional | **Built-in support** (Authentication & Encryption headers) |
| **Configuration** | Manual or DHCP | Supports **Stateless Auto-Configuration (SLAAC)** |

---

### 2.6 Transition from IPv4 to IPv6

Because the entire Internet cannot switch from IPv4 to IPv6 overnight, three transition strategies allow gradual coexistence:

1. **Dual Stack:** Devices run **both IPv4 and IPv6 protocol stacks simultaneously**. When communicating with an IPv4-only host, the dual-stack node uses IPv4; when communicating with an IPv6 host, it uses IPv6 (chosen via DNS A vs. AAAA records).
2. **Tunneling:** When an IPv6 packet must cross an **IPv4-only network**, the border router **encapsulates** the entire IPv6 packet as the payload inside an IPv4 datagram (`Protocol = 41`), sends it across the IPv4 cloud, and the exit router decapsulates it back to IPv6.
3. **Header Translation (e.g., NAT64):** Used when an IPv6-only host must communicate with an IPv4-only host. An intermediate translator converts IPv6 packet headers into IPv4 headers (and vice versa).

```mermaid
flowchart LR
    subgraph DualStack["1. Dual Stack"]
        DS["Host runs BOTH<br/>IPv4 & IPv6 Stacks"]
    end
    subgraph Tunneling["2. Tunneling"]
        V6A["IPv6 Network"] -->|"Encapsulate IPv6 inside IPv4"| V4C["IPv4-Only Cloud"] -->|"Decapsulate"| V6B["IPv6 Network"]
    end
    subgraph Translation["3. Header Translation"]
        H6["IPv6-Only Host"] --> TR["NAT64 Translator"] --> H4["IPv4-Only Host"]
    end
```

---

## 3. Common Misconceptions

1. **"Every router recomputes the IPv4 checksum only if data changes."**  
   *Correction:* Routers decrement **TTL** at every hop, which changes the IPv4 header—so **every router must recompute the IPv4 header checksum** at every hop (one reason IPv6 removed it).
2. **"Fragment Offset is measured in bytes."**  
   *Correction:* Fragment Offset is measured in **8-byte units** (so an offset of `185` means byte `185 * 8 = 1480`).
3. **"Any IPv6 address can have multiple `::` compressions."**  
   *Correction:* `::` can appear **at most once** in an IPv6 address; otherwise the number of zero groups in each place would be ambiguous.

---

## 4. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. Define address space and compute it for IPv4 and IPv6.
2. Why are the first and last addresses of a subnet reserved?
3. State the three rules for a valid CIDR block.
4. Compress the IPv6 address `2001:0DB8:0000:0000:0000:FF00:0042:8329`.
5. Why was the Header Checksum field removed in IPv6?
6. Differentiate between DF and MF flags in the IPv4 header.

### Long-Answer Questions (6–10 Marks)
1. Explain Classful addressing in IPv4 with ranges, masks, and drawbacks that led to Classless (CIDR) addressing.
2. Explain Network Address Translation (NAT / NAPT) with a neat diagram and translation table.
3. Draw and explain every field of the IPv4 datagram header.
4. Draw the IPv6 packet format and discuss six major advantages of IPv6 over IPv4.
5. Explain the three IPv4-to-IPv6 transition strategies (Dual Stack, Tunneling, Header Translation) with diagrams.

### Numerical Questions (5–8 Marks)
1. Given an IPv4 CIDR address (e.g., `192.168.45.78/26`), find the subnet mask, network address, broadcast address, and number of usable hosts.
2. Design a VLSM subnetting plan for a given CIDR block and department host requirements.
3. Perform IPv4 fragmentation for a datagram crossing links with smaller MTUs (computing Total Length, MF, and Offset).
4. Compute and verify the 16-bit 1's-complement IPv4 header checksum.

---

# COMPLETE UNIT REVISION

> *Use this section for focused last-minute exam preparation. It covers every syllabus topic in Unit III.*

## 1. Complete Concept Recap

- **Logical Addressing:** IPv4 uses 32-bit addresses ($2^{32}$ space) written in binary, dotted-decimal, or hex. **Classful** splits into A (`0–127`, `/8`), B (`128–191`, `/16`), C (`192–223`, `/24`), D (Multicast `224–239`), E (Reserved `240–255`); wastes addresses. **Classless (CIDR)** uses `IP/n` with contiguous blocks of size $2^{32-n}$ divisible by block size. **NAT** maps internal RFC 1918 private IPs (`10/8`, `172.16/12`, `192.168/16`) to public IPs using port translation. **IPv6** uses 128-bit colon-hex addresses (`::` once) with Unicast, Anycast, and Multicast (no broadcast).
- **IPv4 Datagram:** 20–60 byte header (`HLEN` in 4-byte words). Supports **Fragmentation** (router splits if $>$ MTU; payload multiple of 8 bytes; `Offset = byte_index / 8`; `MF = 1` except last; destination reassembles), **1's-complement Header Checksum** (header-only, updated per hop as TTL decrements), and **Options** (NOP, EOO, Record Route, Source Route, Timestamp).
- **IPv6 & Transition:** Fixed 40-byte header, no checksum, sender-only fragmentation, Extension Headers via `Next Header`, built-in IPsec. Transition via **Dual Stack** (run both), **Tunneling** (IPv6 inside IPv4), and **Header Translation** (NAT64).

## 2. Important Definitions

- **CIDR (Classless Inter-Domain Routing):** Addressing scheme using variable-length prefixes (`/n`) instead of fixed A/B/C classes.
- **NAT (Network Address Translation):** Mechanism translating private internal IP addresses/ports to a public IP address at a boundary router.
- **MTU (Maximum Transmission Unit):** Maximum payload size an L2 frame can carry over a physical link.
- **Anycast Address:** IPv6 address assigned to multiple interfaces where a packet is delivered to the nearest one.

## 3. Important Formulas and Numerical Concepts

| Formula | Meaning |
| :--- | :--- |
| $\text{Block Size} = 2^{32 - n}$ | Total addresses in a `/n` CIDR block (`Usable` $= 2^{32-n} - 2$). |
| $\text{First Address} = \text{IP} \land \text{Mask}$ | Network ID (last $32 - n$ bits set to `0`). |
| $\text{Last Address} = \text{IP} \lor (\neg \text{Mask})$ | Broadcast ID (last $32 - n$ bits set to `1`). |
| $\text{HLEN Bytes} = \text{HLEN} \times 4$ | IPv4 header length (min `5` = 20 B, max `15` = 60 B). |
| $\text{Fragment Offset} = \frac{\text{Starting Payload Byte}}{8}$ | Measured in **8-byte** units; non-last payloads must be multiples of 8. |
| $\text{Checksum} = \neg \left(\sum_{1\text{'s comp}} \text{16-bit header words}\right)$ | Receiver sum + checksum must equal `0xFFFF` (complement `0x0000`). |

## 4. Important Diagrams

### IPv4 Fragmentation & Offset Concept
```text
Original (3980 B payload) --[MTU 1500]--> Frag 1: 1480 B (MF=1, Off=0)
                                      --> Frag 2: 1480 B (MF=1, Off=185)
                                      --> Frag 3: 1020 B (MF=0, Off=370)
```

## 5. Comparison Tables

| Metric | IPv4 | IPv6 |
| :--- | :--- | :--- |
| **Address Length** | 32 bits (dotted-decimal) | 128 bits (colon-hex) |
| **Header** | Variable 20–60 bytes | Fixed 40 bytes |
| **Checksum** | Yes (header only) | No |
| **Fragmentation** | Sender + Routers | Sender only |
| **Broadcast** | Yes | No (uses Multicast) |

## 6. Important Technical Points

- Private IPv4 blocks: `10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`.
- In VLSM, **always allocate the largest subnet first**.
- `TTL` prevents infinite routing loops; `Protocol` field (`6`=TCP, `17`=UDP, `1`=ICMP) demultiplexes at the destination.
- Reassembly of IPv4 fragments happens **only at the final destination host**, never at intermediate routers.

## 7. Frequently Confused Concepts

- **Network Address vs. Broadcast Address:** All-0s HostID = Network ID; All-1s HostID = Broadcast ID. Neither can be assigned to a host.
- **Total Length vs. HLEN:** Total Length is in **bytes** (header + data); HLEN is in **4-byte words** (header only).
- **Dual Stack vs. Tunneling:** Dual Stack runs both IPv4 & IPv6 on the same host/router; Tunneling wraps an IPv6 packet inside an IPv4 packet to cross an IPv4-only network.

## 8. Important University Examination Questions

- **Short-Answer:** Address space; 3 CIDR rules; IPv6 compression; DF vs. MF; Why IPv6 removed checksum.
- **Long-Answer:** Classful vs. Classless; NAT; IPv4 header; IPv6 header & advantages; IPv4-to-IPv6 transition.
- **Numerical:** CIDR block analysis; VLSM design; IPv4 fragmentation; 1's-complement checksum.

## 9. One-Page Rapid Revision

- **Classful:** A(`0–127`, `/8`), B(`128–191`, `/16`), C(`192–223`, `/24`), D(Multicast `224–239`), E(Reserved `240–255`).
- **CIDR `/n`:** Size $= 2^{32-n}$, Usable $= 2^{32-n}-2$. VLSM = **largest subnet first**.
- **NAT:** Private $\leftrightarrow$ Public IP + Port table (`10/8`, `172.16/12`, `192.168/16`).
- **IPv4 Header (20–60 B):** `HLEN` ($\times 4$ B), `Total Length` (B), `ID/Flags(DF,MF)/Offset` ($\times 8$ B), `TTL`, `Protocol`, `Checksum` (1's comp, header-only).
- **IPv6 (40 B fixed):** 128-bit (`::` once), Unicast/Anycast/Multicast, `Next Header` chains extensions, no checksum, sender-only fragmentation, built-in IPsec.
- **Transition:** *Dual Stack* (both stacks), *Tunneling* (IPv6 in IPv4, `Proto=41`), *Header Translation* (NAT64).
