# Unit I: Data Communication Fundamentals, Network Models & Digital Transmission Fundamentals

> **Subject:** Computer Networks  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Knowledge Hub Navigation:** Unit I (Current) | [Unit II](https://www.google.com/search?q=./unit-2.md) | [Unit III](https://www.google.com/search?q=./unit-3.md) | [Unit IV](https://www.google.com/search?q=./unit-4.md) | [Unit V](https://www.google.com/search?q=./unit-5.md)

---

## 1. Data Communication Fundamentals

### 1.1 Introduction

Data communication is the exchange of data between two or more devices via some form of transmission medium (such as twisted-pair copper wire, optical fiber, or radio waves). For communication to occur, the communicating devices must be part of a communication system made up of a combination of **hardware** (physical equipment) and **software** (programs).

The effectiveness of a data communications system depends on **four fundamental characteristics**:

1. **Delivery:** The system must deliver data to the intended destination. Data must be received by the target device or user and only by that device or user.
2. **Accuracy:** The system must deliver data accurately. Data altered in transmission and left uncorrected is unusable.
3. **Timeliness:** The system must deliver data in a timely manner. Data delivered late is useless—especially for real-time audio and video, where data must be delivered as it is produced without significant delay (**real-time transmission**).
4. **Jitter:** Jitter refers to the **variation in packet arrival time**. Uneven delay in the delivery of audio or video packets causes choppy playback (for example, if video packets are sent every 30 ms, but some arrive with a 30 ms delay and others with a 40 ms delay, display quality degrades).

### 1.2 Components of a Data Communication System

A data communications system consists of **five essential components**:

1. **Message:** The information (data) to be communicated. Popular forms include text, numbers, pictures, audio, and video.
2. **Sender:** The device that creates and sends the data message (e.g., computer, workstation, smartphone, video camera).
3. **Receiver:** The device that receives the message (e.g., computer, server, television, printer).
4. **Transmission Medium:** The physical path by which a message travels from sender to receiver (e.g., twisted-pair wire, coaxial cable, fiber-optic cable, radio waves).
5. **Protocol:** A formal set of rules that governs data communications. It represents an agreement between the communicating devices. Without a protocol, two devices may be physically connected but cannot communicate meaningfully.

A protocol defines three key elements:
- **Syntax:** The structure or format of the data (the order in which bits/fields are presented).
- **Semantics:** The meaning of each section of bits (how a particular pattern is interpreted and what action is taken).
- **Timing:** When data should be sent and how fast it can be sent.

```mermaid
flowchart LR
    S["Sender<br/>(Protocol Rules)"] -- "Message via Transmission Medium" --> R["Receiver<br/>(Protocol Rules)"]
    P["Protocol<br/>(Syntax · Semantics · Timing)"] -.-> S
    P -.-> R
```

### 1.3 Data Flow (Transmission Modes)

Communication between two devices can operate in one of three modes depending on the direction of signal flow:

1. **Simplex:** Communication is **unidirectional** (like a one-way street). Only one of the two devices on a link can transmit; the other can only receive. The entire capacity of the channel is dedicated to sending data in one direction.
   - *Examples:* Keyboard to CPU, CPU to traditional monitor, FM radio/TV broadcast.
2. **Half-Duplex:** Each station can both transmit and receive, **but not at the same time**. When one device is sending, the other can only receive, and vice versa. The entire capacity of the channel is taken over by whichever device is transmitting at that moment.
   - *Examples:* Walkie-talkies, Citizen's Band (CB) radios, traditional shared-medium Ethernet hubs.
3. **Full-Duplex (Duplex):** Both stations can transmit and receive **simultaneously**. Signals going in one direction share the capacity of the link with signals going in the other direction—either by having two physically separate transmission paths (one for sending, one for receiving) or by dividing channel capacity between signals traveling in opposite directions.
   - *Examples:* Modern telephone networks, switched full-duplex Gigabit Ethernet.

```mermaid
flowchart LR
    subgraph Simplex
        A1["Device A (Sender)"] --> B1["Device B (Receiver)"]
    end
    subgraph Half-Duplex
        A2["Device A"] -- "Direction 1 (at t₁)" --> B2["Device B"]
        B2 -- "Direction 2 (at t₂)" --> A2
    end
    subgraph Full-Duplex
        A3["Device A"] <-->|"Simultaneous Both Ways"| B3["Device B"]
    end
```

| Feature | Simplex | Half-Duplex | Full-Duplex |
| :--- | :--- | :--- | :--- |
| **Direction of Flow** | Unidirectional | Bidirectional (one at a time) | Bidirectional (simultaneous) |
| **Channel Capacity Usage** | 100% in one direction | 100% in active direction | Split or dual-path for both directions |
| **Performance** | Lowest interactivity | Moderate (turnaround delay) | Highest throughput & interactivity |
| **Real-World Example** | Keyboard, TV broadcast | Walkie-talkie | Telephone call, switched Ethernet |

---

## 2. Networks

### 2.1 Definition

A **network** is the interconnection of a set of devices (often called **nodes**) capable of communication. A node can be a **host** (end system such as a desktop, laptop, server, or smartphone) or a **connecting device** (such as a router, switch, or modem) that links hosts and networks together. Most networks use **distributed processing**, in which a task is divided among multiple computers rather than handled by a single large machine.

### 2.2 Network Criteria

A network must satisfy three primary criteria to be effective and efficient:

1. **Performance:** Measured in multiple ways, including **transit time** (time required for a message to travel from one device to another) and **response time** (elapsed time between an inquiry and a response). Performance depends on the number of users, type of transmission medium, capabilities of connected hardware, and efficiency of software. It is commonly evaluated using two networking metrics: **throughput** (we want it high) and **delay** (we want it low).
2. **Reliability:** Measured by the **frequency of failure**, the **time it takes a link to recover** from a failure, and the network's **robustness in a catastrophe** (such as natural disasters or hardware outages).
3. **Security:** Protecting data from unauthorized access, protecting data from damage and alteration, and implementing policies and procedures for recovery from breaches and data losses.

### 2.3 Physical Structures

#### A. Type of Connection

1. **Point-to-Point:** Provides a dedicated link between two devices. The entire capacity of the link is reserved exclusively for transmission between those two devices (e.g., a wired link between two routers, or an infrared remote control and a TV).
2. **Multipoint (Multidrop):** More than two specific devices share a single link. Channel capacity is shared either **spatially** (several devices use the link simultaneously) or **temporally** (timeshared, where users take turns).

#### B. Physical Topology

**Physical topology** refers to the geometric layout of a network—the way devices are physically linked together. There are four basic topologies (Mesh, Star, Bus, Ring) plus Hybrid topologies.

##### 1. Mesh Topology
Every device has a dedicated point-to-point link to every other device.
- For $n$ nodes in a fully connected mesh:
  - Number of physical **duplex links** = $\frac{n(n - 1)}{2}$
  - Number of **I/O ports per device** = $n - 1$
- *Advantages:* Eliminates traffic contention (dedicated links), high fault tolerance (one broken link does not incapacitate the network), high privacy/security, straightforward fault isolation.
- *Limitations:* Massive cabling and I/O port requirements; installation and reconnection are difficult; expensive hardware cost limits use to small backbones (e.g., core telephone regional offices).

##### 2. Star Topology
Each device has a dedicated point-to-point link only to a central controller, usually called a **hub** or **switch**. Devices are not directly linked to one another.
- For $n$ devices: $n$ links, 1 I/O port per end device (and $n$ ports on the central switch/hub).
- *Advantages:* Less expensive than mesh, easy to install and reconfigure, robust against individual link failures (only the affected link goes down), easy fault isolation.
- *Limitations:* **Single point of failure**—if the central hub/switch fails, the entire network fails; requires more cabling than bus or ring.
- *Real-World Application:* Standard for modern Ethernet LANs (using Ethernet switches).

##### 3. Bus Topology
A **multipoint** topology where one long cable acts as a **backbone** linking all devices in the network. Nodes connect to the bus via **drop lines** and **taps**.
- *Advantages:* Ease of installation, uses less cabling than mesh or star.
- *Limitations:* Signal reflection and attenuation limit backbone length and tap count; difficult reconnection and fault isolation; a **break in the bus cable** halts all transmission.

##### 4. Ring Topology
Each device has a dedicated point-to-point connection with only the two devices on either side of it. Signals pass around the ring in one direction from device to device (each node incorporates a **repeater** that regenerates bits).
- *Advantages:* Easy to install and reconfigure, simple fault isolation (an alarm identifies the failing segment).
- *Limitations:* Unidirectional traffic means a break in the ring (or a disabled station) can disable the entire network (mitigated in practice by a **dual ring** or bypass switch).

##### 5. Hybrid Topology
Combines two or more basic topologies (e.g., a central star backbone connecting multiple bus or ring subnetworks).

```mermaid
flowchart TB
    subgraph Star["Star Topology"]
        SW((Switch)) --- S1[Host 1]
        SW --- S2[Host 2]
        SW --- S3[Host 3]
        SW --- S4[Host 4]
    end
    subgraph Ring["Ring Topology"]
        R1[Node 1] --> R2[Node 2]
        R2 --> R3[Node 3]
        R3 --> R4[Node 4]
        R4 --> R1
    end
```

| Topology | Connection Type | Links for $n$ Nodes | Ports per Node | Fault Tolerance | Cabling Cost |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Mesh** | Point-to-Point | $\frac{n(n-1)}{2}$ (duplex) | $n - 1$ | Very High | Very High |
| **Star** | Point-to-Point | $n$ | $1$ (host) | Moderate (central SPOF) | Moderate |
| **Bus** | Multipoint | $1$ backbone + $n$ drops | $1$ | Low (backbone break fails all) | Low |
| **Ring** | Point-to-Point | $n$ | $2$ | Low (unless dual ring) | Low |

### 2.4 Network Models (Architectural Roles)

Before examining layered protocol models (OSI and TCP/IP), networks are also classified by how computational roles are distributed among hosts:

1. **Client-Server Model:** Dedicated **servers** provide resources, services, or data (e.g., web servers, database servers, mail servers), while **clients** initiate requests for those services. Centralized management simplifies security and backups, though the server can become a bottleneck or single point of failure.
2. **Peer-to-Peer (P2P) Model:** Every participating host (**peer**) has equal capabilities and can act simultaneously as both client and server, sharing files or compute directly without a centralized controlling server. P2P scales easily and avoids central bottlenecks, but is harder to secure and manage.

### 2.5 Categories of Networks

Networks are categorized primarily by their **geographical coverage, ownership, and scale**:

1. **Local Area Network (LAN):** Privately owned network connecting hosts in a single office, building, or campus. Typically spans a few meters to a few kilometers, offers high data rates (100 Mbps to 10+ Gbps), low latency, and low error rates. Every host has a unique identifier (MAC address).
2. **Wide Area Network (WAN):** Spans a large geographical area—a city, state, country, or the entire globe. Connects connecting devices (switches, routers, modems) across public or leased communication lines owned by telecom carriers.
   - **Point-to-Point WAN:** Connects two communicating devices through a transmission medium (cable or air).
   - **Switched WAN:** A network with more than two ends, typically forming the backbone of global communications (a combination of several point-to-point WANs connected by switches).
3. **Metropolitan Area Network (MAN):** Spans a town or city (roughly 5–50 km), sitting between LAN and WAN in scale (e.g., city-wide cable TV broadband networks or high-speed municipal fiber rings interconnecting multiple campus LANs).
4. **Internetwork (Internet):** When two or more networks (LANs and WANs) are connected together via **routers** (or gateways), they form an **internetwork** (or an *internet*). The global public system of interconnected networks using the TCP/IP suite is capitalized as the **Internet**.

> **Additional Knowledge:** A **Personal Area Network (PAN)** covers an individual's immediate workspace (typically within 10 meters), such as Bluetooth earbuds, smartwatches, or USB peripherals connected to a smartphone or laptop.

| Category | Geographic Scope | Ownership | Typical Speed | Typical Latency / Error Rate |
| :--- | :--- | :--- | :--- | :--- |
| **LAN** | Room, building, campus (< 2 km) | Private | Very High (100 Mbps – 100 Gbps) | Very Low |
| **MAN** | City / metropolitan area (5–50 km) | Public / Private consortium | High (100 Mbps – 10 Gbps) | Low to Moderate |
| **WAN** | Country, continent, global | Telecom carriers / ISPs | Moderate to High (varies by link) | Higher latency & propagation delay |

---

## 3. Network Models

### 3.1 Layered Tasks

Complex communication tasks are broken down into smaller, well-defined, manageable sub-tasks organized into **layers**.

**Why layering exists (Problem it solves):**
If a single monolithic piece of software handled electrical signaling, framing, routing, reliability, encryption, and application formatting all at once, changing a network card (e.g., from Ethernet to Wi-Fi) would require rewriting every web browser and email client. Layering solves this through:
- **Modularity & Separation of Concerns:** Each layer performs a specific, isolated function.
- **Abstraction:** Layer $N$ uses services provided by Layer $N-1$ without needing to know *how* Layer $N-1$ implements them.
- **Interoperability:** Different vendors can build hardware/software for specific layers as long as they conform to standard layer interfaces and protocols.

**Classic Analogy (Sending a Letter):**
- *Higher Layer:* You write a letter, put it in an envelope, and drop it in a mailbox.
- *Middle Layer:* A local postal carrier picks it up and delivers it to the post office.
- *Lower Layer:* The post office sorts and transports the mailbag across cities to the destination post office.
At the receiver's side, the exact reverse sequence unfolds.

### 3.2 The OSI Model

The **Open Systems Interconnection (OSI)** model was established by the **International Organization for Standardization (ISO)** in the late 1970s/1984 to allow any two different systems to communicate regardless of their underlying architecture. **Crucial distinction:** The OSI model is a **conceptual reference framework**, not an actual protocol implementation.

#### A. Layered Architecture

The OSI model consists of **seven ordered layers**:

1. **Physical** (Layer 1)
2. **Data Link** (Layer 2)
3. **Network** (Layer 3)
4. **Transport** (Layer 4)
5. **Session** (Layer 5)
6. **Presentation** (Layer 6)
7. **Application** (Layer 7)

These seven layers are functionally grouped into three subgroups:
- **Layers 1, 2, 3 (Physical, Data Link, Network):** **Network support layers**—deal with physical aspects of moving data from one device to another (electrical specs, physical connections, physical/logical addressing, routing).
- **Layers 5, 6, 7 (Session, Presentation, Application):** **User support layers**—allow interoperability among unrelated software systems.
- **Layer 4 (Transport):** Links the two subgroups, ensuring that what the lower layers transmit is in a form the upper layers can reliably use.

#### B. Peer-to-Peer Process

Within a single machine, each layer calls upon the services of the layer immediately below it through an **interface**. Between two communicating machines, Layer $N$ on the sender communicates **logically** with Layer $N$ on the receiver using a Layer-$N$ protocol. This logical horizontal communication is called a **peer-to-peer process**.

Physically, however, data does **not** jump horizontally across upper layers; it travels vertically **down** the sender's stack to Layer 1, across the physical medium (potentially through intermediate routers/switches that process up to Layers 1–3), and vertically **up** the receiver's stack.

#### C. Encapsulation and Decapsulation

As data moves **down** the sender's protocol stack:
- Each layer treats the data received from the layer above as an opaque **payload** (SDU — Service Data Unit).
- It attaches its own control information as a **header** (and in the Data Link layer, also a **trailer** for error checking such as FCS/CRC) to form a **Protocol Data Unit (PDU)**.
- This wrapping process is called **encapsulation**.

At the receiver, the reverse process (**decapsulation**) occurs: each layer strips off its corresponding header (and trailer), processes the control instructions, and passes the remaining payload upward to the next layer.

```mermaid
flowchart TB
    subgraph Sender["Sender Host (Encapsulation)"]
        direction TB
        S7["L7 Application — Data"] --> S6["L6 Presentation — H6 + Data"]
        S6 --> S5["L5 Session — H5 + Data"]
        S5 --> S4["L4 Transport — H4 + Data (Segment)"]
        S4 --> S3["L3 Network — H3 + Segment (Packet)"]
        S3 --> S2["L2 Data Link — H2 + Packet + T2 (Frame)"]
        S2 --> S1["L1 Physical — Raw Bits (010110...)"]
    end
    subgraph Receiver["Receiver Host (Decapsulation)"]
        direction TB
        R1["L1 Physical — Raw Bits"] --> R2["L2 Data Link — Strip H2 & T2"]
        R2 --> R3["L3 Network — Strip H3"]
        R3 --> R4["L4 Transport — Strip H4"]
        R4 --> R5["L5 Session — Strip H5"]
        R5 --> R6["L6 Presentation — Strip H6"]
        R6 --> R7["L7 Application — Original Data"]
    end
    S1 ==>|"Physical Transmission Medium"| R1
    S7 -. "Peer-to-Peer Logical Protocol" .- R7
    S4 -. "Peer-to-Peer Logical Protocol" .- R4
```

### 3.3 Layers in the OSI Model

#### Layer 1: Physical Layer
Coordinates the functions required to carry a **bit stream** over a physical medium. It deals with the mechanical and electrical specifications of the interface and transmission medium.
- **PDU:** Bits.
- **Key Responsibilities:**
  - Physical characteristics of interfaces and media.
  - Representation of bits (encoding 0s and 1s into electrical/optical signals).
  - Data rate (transmission rate / bit duration).
  - Synchronization of bits (sender and receiver clocks).
  - Line configuration (point-to-point vs. multipoint), physical topology, and transmission mode (simplex, half-duplex, full-duplex).
- **Devices:** Hubs, repeaters, cables, connectors.

#### Layer 2: Data Link Layer
Transforms the raw transmission facility of the Physical layer into a **reliable node-to-node (hop-to-hop) link**.
- **PDU:** Frame.
- **Key Responsibilities:**
  - **Framing:** Divides the stream of bits from the Network layer into manageable data units called frames.
  - **Physical Addressing:** Adds a header defining the sender's and/or receiver's physical (MAC) address on the local link.
  - **Flow Control:** Prevents a fast transmitter from overwhelming a slow receiver on the same link.
  - **Error Control:** Adds a trailer (e.g., CRC/FCS) to detect and retransmit damaged or lost frames and prevent duplicate frames.
  - **Access Control:** Determines which device has control over a shared multipoint link at any given time (e.g., CSMA/CD, CSMA/CA).
- **Devices:** Bridges, Layer-2 Switches, Network Interface Cards (NICs).

#### Layer 3: Network Layer
Responsible for **source-to-destination (host-to-host) delivery** of a packet, possibly across multiple heterogeneous networks (links).
- **PDU:** Packet (or Datagram).
- **Key Responsibilities:**
  - **Logical Addressing:** Adds logical (IP) addresses of the original source and ultimate destination to distinguish hosts globally across networks.
  - **Routing:** Intermediate devices (routers) determine the best path to forward packets toward their final destination.
- **Devices:** Routers, Layer-3 Switches.

#### Layer 4: Transport Layer
Responsible for **process-to-process delivery** of the entire message (whereas the Network layer only delivers individual packets from host to host without recognizing relationships between them).
- **PDU:** Segment (TCP) or User Datagram (UDP).
- **Key Responsibilities:**
  - **Service-Point (Port) Addressing:** Includes a port address so the packet reaches the exact running process/application on the destination host.
  - **Segmentation and Reassembly:** Divides a message into transmittable segments with sequence numbers, and reassembles them correctly at the destination (identifying and replacing lost packets).
  - **Connection Control:** Can be **connectionless** (each segment treated independently, e.g., UDP) or **connection-oriented** (establishes connection, transfers data, terminates connection, e.g., TCP).
  - **Flow Control:** Performed **end-to-end** (unlike Data Link's single-link flow control).
  - **Error Control:** Performed **process-to-process**, ensuring the entire message arrives without damage, loss, or duplication.

#### Layer 5: Session Layer
Acts as the network **dialog controller**. It establishes, maintains, and synchronizes interaction among communicating systems.
- **PDU:** Data.
- **Key Responsibilities:**
  - **Dialog Control:** Allows two systems to enter into a dialog in either half-duplex or full-duplex mode.
  - **Synchronization:** Inserts **checkpoints (synchronization points)** into a stream of data. For example, if a 2,000-page file transfer crashes at page 523 with checkpoints every 100 pages, only pages 501 onward need retransmission.

#### Layer 6: Presentation Layer
Concerned with the **syntax and semantics** of the information exchanged between two systems.
- **PDU:** Data.
- **Key Responsibilities:**
  - **Translation:** Converts between sender-dependent and receiver-dependent encoding formats (e.g., ASCII, UTF-8, EBCDIC, endianness) via a common transfer format.
  - **Encryption / Decryption:** Transforms original information to ensure privacy/confidentiality over the network and reverses it at the receiver.
  - **Compression:** Reduces the number of bits contained in the information (critical for multimedia such as text, audio, and video).

#### Layer 7: Application Layer
Enables the user (human or software) to access the network by providing user interfaces and support for network services.
- **PDU:** Data / Message.
- **Key Responsibilities:**
  - **Network Virtual Terminal (NVT):** Software version of a physical terminal for remote login (e.g., TELNET, SSH).
  - **File Transfer, Access, and Management (FTAM):** Accessing, retrieving, and managing files on a remote host (e.g., FTP).
  - **Mail Services:** Email forwarding and storage (e.g., SMTP, IMAP, POP3).
  - **Directory Services:** Distributed database access and global object/service lookup (e.g., DNS, LDAP).

### 3.4 TCP/IP Protocol Suite

The **TCP/IP (Transmission Control Protocol / Internet Protocol)** suite was developed prior to the OSI model by DARPA/ARPANET and is the actual protocol architecture powering the modern Internet.

Unlike OSI's 7 layers, TCP/IP was originally defined as **4 layers** (Host-to-Network, Internet, Transport, Application), and in modern academic textbooks (such as Forouzan) is commonly represented as a **5-layer architecture** that splits Host-to-Network into Physical and Data Link:

```mermaid
flowchart LR
    subgraph OSI["OSI Model (7 Layers)"]
        O7[7. Application]
        O6[6. Presentation]
        O5[5. Session]
        O4[4. Transport]
        O3[3. Network]
        O2[2. Data Link]
        O1[1. Physical]
    end
    subgraph TCPIP5["TCP/IP Suite (5-Layer View)"]
        T5[Application<br/>HTTP, SMTP, FTP, DNS, TELNET, SNMP]
        T4[Transport<br/>TCP, UDP, SCTP]
        T3[Network / Internet<br/>IP, ARP, RARP, ICMP, IGMP]
        T2[Data Link<br/>Ethernet, Wi-Fi, PPP]
        T1[Physical<br/>Media & Signaling]
    end
    O7 --- T5
    O6 --- T5
    O5 --- T5
    O4 --- T4
    O3 --- T3
    O2 --- T2
    O1 --- T1
```

**Core Protocols in TCP/IP:**
- **Physical & Data Link Layers:** TCP/IP does not define any specific protocol here; it supports all standard and proprietary link/physical technologies (Ethernet/IEEE 802.3, Wi-Fi/IEEE 802.11, PPP, etc.).
- **Network (Internet) Layer:** Centers on **IP** (Internet Protocol—unreliable, connectionless, best-effort datagram delivery) supported by **ARP** (IP-to-MAC resolution), **RARP** (MAC-to-IP), **ICMP** (error reporting & diagnostics), and **IGMP** (multicast group management).
- **Transport Layer:** Provides process-to-process delivery via:
  - **UDP (User Datagram Protocol):** Connectionless, lightweight, unreliable, minimal overhead.
  - **TCP (Transmission Control Protocol):** Connection-oriented, reliable, byte-stream delivery with flow and congestion control.
  - **SCTP (Stream Control Transmission Protocol):** Combines features of TCP and UDP for message-oriented multimedia/signaling traffic.
- **Application Layer:** Combines the functionality of OSI Layers 5, 6, and 7 (protocols include HTTP/HTTPS, DNS, SMTP, FTP, TELNET, SNMP, DHCP).

#### Comparison: OSI Model vs. TCP/IP Protocol Suite

| Dimension | OSI Model | TCP/IP Protocol Suite |
| :--- | :--- | :--- |
| **Developer** | ISO (International Organization for Standardization) | DARPA / IETF (ARPANET) |
| **Number of Layers** | 7 layers | 4 layers (original) / 5 layers (modern textbook view) |
| **Nature** | Conceptual reference model (developed *before* protocols) | Practical protocol implementation (protocols came *first*) |
| **Session & Presentation** | Separate explicit layers (Layers 5 & 6) | Merged into the Application layer |
| **Network Layer Service** | Supports both connectionless and connection-oriented | Connectionless only (IP) |
| **Transport Layer Service** | Connection-oriented only (in classic OSI spec) | Both connection-oriented (TCP) and connectionless (UDP) |
| **Coupling** | Strictly layered (vertical boundaries enforced) | Loosely layered (protocols can be more flexible) |
| **Real-World Adoption** | Used for teaching, design, and troubleshooting vocabulary | Actual backbone of the global Internet |

### 3.5 Addressing in TCP/IP

Four levels of addresses are employed in an internet using the TCP/IP protocols, each tied to a specific layer:

| Addressing Level | Layer | Format / Size | Scope of Delivery | Changes Across Routers? | Example |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Physical (MAC/Link) Address** | Data Link (L2) | 48-bit (6 bytes) hexadecimal (Ethernet) | Hop-to-hop (within local LAN/link) | **Yes** — changes at every router hop | `07:01:02:01:2C:4B` |
| **Logical (IP) Address** | Network (L3) | 32-bit (IPv4) or 128-bit (IPv6) | Host-to-host (end-to-end across networks) | **No** (remains constant end-to-end, except under NAT) | `192.168.10.5` |
| **Port Address** | Transport (L4) | 16-bit integer (`0` to `65535`) | Process-to-process (specific app on host) | **No** (except under NAPT/PAT) | `80` (HTTP), `443` (HTTPS), `52014` (ephemeral) |
| **Specific Address** | Application (L7) | Human-readable string | User/resource-specific | Mapped to IP/port by lower layers (e.g., via DNS) | `student@msrit.edu`, `https://msrit.edu` |

#### Technical Example: How Addresses Change Across a Multi-Hop Path

Suppose Host **A** (IP: `10.1.1.2`, MAC: `AA:AA`, Port: `49152`) sends an HTTP request to Server **B** (IP: `20.2.2.5`, MAC: `BB:BB`, Port: `80`) through a Router **R** (Interface 1 MAC: `R1:R1`, Interface 2 MAC: `R2:R2`):

1. **Link 1 (Host A $\to$ Router R):**
   - L2 Frame Header: `Src MAC = AA:AA`, `Dst MAC = R1:R1`
   - L3 IP Header: `Src IP = 10.1.1.2`, `Dst IP = 20.2.2.5`
   - L4 TCP Header: `Src Port = 49152`, `Dst Port = 80`
2. **Router R Processing:** Strips the L2 frame, examines `Dst IP = 20.2.2.5`, looks up the outgoing interface, and creates a **new** L2 frame.
3. **Link 2 (Router R $\to$ Server B):**
   - L2 Frame Header: `Src MAC = R2:R2`, `Dst MAC = BB:BB` *(Changed!)*
   - L3 IP Header: `Src IP = 10.1.1.2`, `Dst IP = 20.2.2.5` *(Unchanged!)*
   - L4 TCP Header: `Src Port = 49152`, `Dst Port = 80` *(Unchanged!)*

> **Key Takeaway:** Physical addresses change from hop to hop; logical and port addresses remain constant from source to final destination.

---

## 4. Digital Transmission Fundamentals (with Problems to Solve)

Signals travel through real-world transmission media that are imperfect. Understanding how signals degrade (**impairment**), the absolute theoretical maximum speed of a channel (**data rate limits**), and how to measure real network quality (**performance**) is foundational to physical and link-layer engineering.

### 4.1 Transmission Impairment

Transmission impairment means the signal at the beginning of the medium is **not identical** to the signal at the end of the medium. The three primary causes are **attenuation**, **distortion**, and **noise**.

#### A. Attenuation

**Definition:** Attenuation is the **loss of signal energy** as it travels through a medium to overcome the resistance of the medium. Some electrical energy converts to heat. To compensate for attenuation, **amplifiers** (for analog signals) or **repeaters/regenerators** (for digital signals) are used.

**Decibel (dB):** Engineers measure relative signal power loss or gain using the **decibel**, a logarithmic unit:

$$\text{dB} = 10 \log_{10} \left( \frac{P_2}{P_1} \right)$$

Where:
- $P_1$ = Power of the signal at point 1 (input power, in Watts or mW)
- $P_2$ = Power of the signal at point 2 (output power, in the same units as $P_1$)
- **Negative dB** ($\text{dB} < 0$) indicates **attenuation (loss)** ($P_2 < P_1$).
- **Positive dB** ($\text{dB} > 0$) indicates **amplification (gain)** ($P_2 > P_1$).

**Why decibels are used:** Because decibels are logarithmic, the total gain or loss across multiple cascaded stages (cables + amplifiers) is simply the **algebraic sum** of individual dB values:
$$\text{dB}_{\text{total}} = \text{dB}_1 + \text{dB}_2 + \dots + \text{dB}_k$$

**Absolute Power in dBm:** Sometimes power is measured relative to $1\text{ milliwatt (mW)}$:
$$\text{dBm} = 10 \log_{10} \left( \frac{P_m}{1\text{ mW}} \right)$$

#### B. Distortion

**Definition:** Distortion means the signal **changes its form or shape**. It occurs in a **composite signal** made of different frequency components. Each frequency component travels at its own **propagation speed** through a medium and therefore arrives at the destination with a slightly different delay. As a result, the phase relationships between frequency components at the receiver differ from those at the sender, distorting the composite waveform.

#### C. Noise

**Definition:** Noise is any unwanted energy added to a signal during transmission that corrupts the original data. Four common types of noise are:

1. **Thermal Noise:** Random motion of electrons in a wire creating an extra signal not originally sent by the transmitter (depends on temperature and bandwidth).
2. **Induced Noise:** Comes from external electromagnetic sources such as motors and appliances acting as transmitting antennas while the transmission medium acts as a receiving antenna.
3. **Crosstalk:** The effect of one wire on another—one wire acts as a sending antenna and an adjacent wire acts as a receiving antenna (common in bundled twisted-pair cables).
4. **Impulse Noise:** A sudden, high-energy spike of very short duration (e.g., from power lines, lightning, or switching transients). It is particularly destructive to **digital data** because a brief spike can wipe out an entire burst of bits.

**Signal-to-Noise Ratio (SNR):** Measures the strength of the desired signal relative to the background noise:

$$\text{SNR} = \frac{\text{Average Signal Power}}{\text{Average Noise Power}}$$

Because SNR values span huge ranges, it is frequently expressed in decibels:

$$\text{SNR}_{\text{dB}} = 10 \log_{10}(\text{SNR})$$

To convert back from decibels to linear SNR:

$$\text{SNR} = 10^{\left(\frac{\text{SNR}_{\text{dB}}}{10}\right)}$$

- A **high SNR** means the signal is much stronger than the noise (easier to recover data accurately).
- A **low SNR** means the signal is heavily corrupted by noise.

---

#### Solved Problems: Attenuation & SNR

**Problem 1 (Attenuation Loss):**  
A signal travels through a transmission medium and its power is reduced to one-half of its original power. Calculate the attenuation in decibels.

*Solution:*
- Given: $P_2 = 0.5 P_1$, so $\frac{P_2}{P_1} = 0.5$.
- Formula: $\text{dB} = 10 \log_{10}\left(\frac{P_2}{P_1}\right)$
- Calculation:
  $$\text{dB} = 10 \log_{10}(0.5) = 10 \times (-0.3010) = -3.01\text{ dB} \approx -3\text{ dB}$$
- *Key Engineering Fact:* A **$-3\text{ dB}$ loss always means the power is halved** (and $+3\text{ dB}$ means the power is approximately doubled).

**Problem 2 (Cascaded Stages):**  
A signal passes through a cable with a loss of $-3\text{ dB}$, then through an amplifier with a gain of $+7\text{ dB}$, and finally through another cable with a loss of $-3\text{ dB}$. Find the overall decibel change and the ratio of output power to input power.

*Solution:*
- Overall decibel change:
  $$\text{dB}_{\text{total}} = -3 + 7 + (-3) = +1\text{ dB}$$
- Since $\text{dB}_{\text{total}} = 10 \log_{10}\left(\frac{P_{\text{out}}}{P_{\text{in}}}\right)$:
  $$\frac{P_{\text{out}}}{P_{\text{in}}} = 10^{\frac{1}{10}} = 10^{0.1} \approx 1.259$$
- The output signal has gained power by a factor of $1.259$.

**Problem 3 (SNR & $\text{SNR}_{\text{dB}}$):**  
The power of a signal is $10\text{ mW}$ and the power of the noise is $1\text{ }\mu\text{W}$. Calculate the values of $\text{SNR}$ and $\text{SNR}_{\text{dB}}$.

*Solution:*
- Convert both powers to the same unit (Watts):
  - $P_{\text{signal}} = 10\text{ mW} = 10 \times 10^{-3}\text{ W} = 10^{-2}\text{ W}$
  - $P_{\text{noise}} = 1\text{ }\mu\text{W} = 1 \times 10^{-6}\text{ W}$
- Calculate linear SNR:
  $$\text{SNR} = \frac{10^{-2}}{10^{-6}} = 10^4 = 10{,}000$$
- Calculate $\text{SNR}_{\text{dB}}$:
  $$\text{SNR}_{\text{dB}} = 10 \log_{10}(10{,}000) = 10 \times 4 = 40\text{ dB}$$

> **Common Mistake Alert:** Always convert $P_{\text{signal}}$ and $P_{\text{noise}}$ into the **exact same unit** (e.g., both in Watts or both in mW) before dividing! Dividing $10\text{ mW}$ by $1\text{ }\mu\text{W}$ without unit conversion gives $10$ instead of $10{,}000$.

---

### 4.2 Data Rate Limits

A critical question in data communications is: **How fast can we send data (in bits per second) over a channel?** The maximum data rate depends on three factors:
1. The **bandwidth** available ($B$, in Hz).
2. The **level of signals** we use ($L$).
3. The **quality of the channel** (the level of noise / SNR).

Two fundamental theoretical formulas define the upper bounds on data rate:

#### A. Nyquist Bit Rate (Noiseless Channel)

For an idealized **noiseless channel**, Harry Nyquist proved that the maximum bit rate is:

$$\text{BitRate} = 2 \times B \times \log_2 L$$

Where:
- $\text{BitRate}$ = Maximum theoretical bit rate in **bits per second (bps)**
- $B$ = Bandwidth of the channel in **Hertz (Hz)**
- $L$ = Number of discrete signal levels used to represent data (each signal level encodes $\log_2 L$ bits)

**Important Limitation:** Theoretically, increasing $L$ allows arbitrarily high bit rates for a fixed bandwidth. In practice, increasing $L$ places a heavy burden on the receiver—distinguishing between 2 voltage levels is easy, whereas distinguishing between 1,024 closely spaced voltage levels makes the receiver complex and extremely vulnerable to even tiny amounts of noise, reducing system reliability.

#### B. Shannon Capacity (Noisy Channel)

In reality, no channel is noiseless. In 1944, Claude Shannon established the **theoretical highest data rate** for a **noisy channel** (specifically an Additive White Gaussian Noise channel):

$$C = B \times \log_2(1 + \text{SNR})$$

Where:
- $C$ = Channel capacity (maximum theoretical error-free bit rate) in **bits per second (bps)**
- $B$ = Bandwidth of the channel in **Hertz (Hz)**
- $\text{SNR}$ = **Linear** Signal-to-Noise Ratio (unitless power ratio — **NOT in dB!**)

**Key Insight:** Shannon's formula contains **no variable for $L$ (signal levels)**. No matter how many signal levels or how clever a coding scheme you design, you **cannot** achieve an error-free data rate higher than the Shannon capacity $C$.

#### C. Using Both Limits Together

In practical engineering design:
1. **Shannon capacity** tells you the **upper limit** (maximum achievable bit rate $C$) given the channel's bandwidth and noise.
2. **Nyquist bit rate** tells you **how many signal levels ($L$)** are needed to achieve a chosen target bit rate (typically chosen slightly below $C$ for reliability).

---

#### Solved Problems: Nyquist Bit Rate & Shannon Capacity

**Problem 4 (Nyquist Bit Rate — Finding Bit Rate):**  
A noiseless channel has a bandwidth of $3000\text{ Hz}$ and transmits a signal with four signal levels ($L = 4$). What is the maximum bit rate?

*Solution:*
- Given: $B = 3000\text{ Hz}$, $L = 4$.
- Formula: $\text{BitRate} = 2 \times B \times \log_2 L$
- Calculation:
  $$\text{BitRate} = 2 \times 3000 \times \log_2(4) = 6000 \times 2 = 12{,}000\text{ bps} = 12\text{ kbps}$$

**Problem 5 (Nyquist Bit Rate — Finding Signal Levels):**  
We need to send $265\text{ kbps}$ over a noiseless channel with a bandwidth of $20\text{ kHz}$. How many signal levels do we need?

*Solution:*
- Given: $\text{BitRate} = 265{,}000\text{ bps}$, $B = 20{,}000\text{ Hz}$.
- Rearranging Nyquist's formula:
  $$265{,}000 = 2 \times 20{,}000 \times \log_2 L$$
  $$\log_2 L = \frac{265{,}000}{40{,}000} = 6.625$$
  $$L = 2^{6.625} \approx 98.7$$
- Since the number of signal levels in digital systems is typically a power of 2, we choose **$L = 128$** (which gives $280\text{ kbps}$, exceeding the $265\text{ kbps}$ requirement) or reduce the target rate to $240\text{ kbps}$ using $L = 64$.

**Problem 6 (Shannon Capacity with $\text{SNR}_{\text{dB}}$):**  
A telephone line normally has a bandwidth of $3000\text{ Hz}$ (from $300\text{ Hz}$ to $3300\text{ Hz}$). The signal-to-noise ratio is usually $3162$ (approximately $35\text{ dB}$). Calculate the channel capacity.

*Solution:*
- Given: $B = 3000\text{ Hz}$, $\text{SNR} = 3162$.
- Formula: $C = B \times \log_2(1 + \text{SNR})$
- Calculation:
  $$C = 3000 \times \log_2(1 + 3162) = 3000 \times \log_2(3163)$$
  $$\log_2(3163) = \frac{\log_{10}(3163)}{\log_{10}(2)} \approx \frac{3.5001}{0.30103} \approx 11.627$$
  $$C \approx 3000 \times 11.627 = 34{,}881\text{ bps} \approx 34.88\text{ kbps}$$
- *Real-World Note:* This explains why traditional dial-up modems over standard analog telephone lines topped out around $33.6\text{ kbps}$ (and $56\text{ kbps}$ only when the downstream path bypassed analog-to-digital quantization noise).

**Problem 7 (Converting $\text{SNR}_{\text{dB}}$ Before Applying Shannon):**  
A noisy channel has a bandwidth of $4\text{ kHz}$ and an $\text{SNR}_{\text{dB}}$ of $30\text{ dB}$. Find the maximum theoretical capacity.

*Solution:*
- **Step 1 — Convert $\text{SNR}_{\text{dB}}$ to linear SNR:**
  $$\text{SNR} = 10^{\frac{30}{10}} = 10^3 = 1000$$
- **Step 2 — Apply Shannon Capacity:**
  $$C = 4000 \times \log_2(1 + 1000) = 4000 \times \log_2(1001)$$
  $$\log_2(1001) \approx 9.967$$
  $$C \approx 4000 \times 9.967 = 39{,}868\text{ bps} \approx 39.87\text{ kbps}$$

**Problem 8 (Using Both Shannon & Nyquist Together):**  
We have a channel with a $1\text{ MHz}$ bandwidth. The linear $\text{SNR}$ for this channel is $63$. What is the maximum bit rate, and how many signal levels are required if we choose a practical operating bit rate of $4\text{ Mbps}$?

*Solution:*
- **Step 1 — Maximum Capacity (Shannon):**
  $$C = 10^6 \times \log_2(1 + 63) = 10^6 \times \log_2(64) = 10^6 \times 6 = 6\text{ Mbps}$$
- **Step 2 — Required Signal Levels for $4\text{ Mbps}$ (Nyquist):**
  $$4 \times 10^6 = 2 \times 10^6 \times \log_2 L \implies \log_2 L = 2 \implies L = 2^2 = 4\text{ levels}$$

> **Common Mistake Alert:** The #1 exam mistake on Shannon problems is plugging $\text{SNR}_{\text{dB}}$ directly into $B \log_2(1 + \text{SNR})$. **Always** check whether the problem gives SNR (unitless ratio) or $\text{SNR}_{\text{dB}}$ (in dB), and convert dB using $\text{SNR} = 10^{\text{SNR}_{\text{dB}}/10}$ first!

---

### 4.3 Performance

In networking, measuring how well a link or network performs relies on five core metrics: **Bandwidth**, **Throughput**, **Latency (Delay)**, **Bandwidth-Delay Product**, and **Jitter**.

#### A. Bandwidth (Two Contexts)
1. **Bandwidth in Hertz (Hz):** The range of frequencies contained in a composite signal or the range of frequencies a channel can pass (e.g., a voice telephone line has a bandwidth of $3000\text{ Hz}$).
2. **Bandwidth in Bits per Second (bps):** The maximum number of bits per second that a channel, link, or network can transmit (e.g., a Fast Ethernet link has a bandwidth of $100\text{ Mbps}$).
- *Relationship:* An increase in bandwidth in Hertz allows a proportional increase in bandwidth in bits per second (per Nyquist and Shannon).

#### B. Throughput
**Throughput** is a measure of how fast data can **actually** be sent through a network. Even if a link has a theoretical bandwidth of $B\text{ bps}$, real throughput $T$ is always $T \le B$ due to protocol overhead, congestion, packet loss, and device processing limits.
- *Analogy:* Bandwidth is the number of lanes on a highway (potential capacity); throughput is the actual number of cars passing a tollbooth per minute.

#### C. Latency (Delay)
**Latency** defines how long it takes for an **entire message** to completely arrive at the destination from the time the **first bit** is sent out from the source. Latency has **four components**:

$$\text{Latency} = \text{Propagation Time} + \text{Transmission Time} + \text{Queuing Time} + \text{Processing Delay}$$

1. **Propagation Time:** Time required for a single bit to travel from the source to the destination across the physical medium.
   $$\text{Propagation Time} = \frac{\text{Distance}}{\text{Propagation Speed}}$$
   - *Typical propagation speeds:* Vacuum/air $\approx 3 \times 10^8\text{ m/s}$; copper/optical fiber $\approx 2 \times 10^8\text{ m/s}$ to $2.4 \times 10^8\text{ m/s}$.
2. **Transmission Time:** Time required to push all bits of the message onto the transmission medium (time between sending the first bit and sending the last bit).
   $$\text{Transmission Time} = \frac{\text{Message Size (bits)}}{\text{Bandwidth (bps)}}$$
3. **Queuing Time:** Time needed for each intermediate or end device (like a router) to hold the message in a buffer before it can be processed/forwarded. Queuing time is **variable** and increases sharply with network congestion.
4. **Processing Delay:** Time required by routers/hosts to inspect packet headers, check for bit errors, and determine the output link.

#### D. Bandwidth-Delay Product (BDP)
The **Bandwidth-Delay Product** defines the **number of bits that can fill the link** (bits "in flight" on the wire at any instant):

$$\text{Bandwidth-Delay Product} = \text{Bandwidth (bps)} \times \text{Propagation Delay (s)}$$

- Think of the transmission link as a hollow pipe: **Bandwidth** is the cross-sectional area of the pipe, **Propagation Delay** is the length of the pipe, and **BDP** is the **volume** of the pipe (total bits it can hold simultaneously).
- BDP is critical in Transport Layer protocols (like TCP) to size the sender's window so the link stays fully utilized.

#### E. Jitter
**Jitter** is the variation in latency across packets belonging to the same flow. If packet 1 arrives after $20\text{ ms}$, packet 2 after $25\text{ ms}$, and packet 3 after $40\text{ ms}$, the jitter degrades real-time interactive applications (VoIP, video conferencing, online gaming), even if average latency is acceptable.

---

#### Solved Problems: Performance (Latency & BDP)

*(Note: In computer networking, data-rate prefixes follow SI decimal powers: $1\text{ kbps} = 10^3\text{ bps}$, $1\text{ Mbps} = 10^6\text{ bps}$, $1\text{ kB} = 1000\text{ bytes}$, unless binary prefixes like KiB/MiB are explicitly stated.)*

**Problem 9 (Propagation vs. Transmission Time):**  
Calculate the propagation time and transmission time for a message over a link of length $12{,}000\text{ km}$ with a bandwidth of $1\text{ Mbps}$ and a propagation speed of $2.4 \times 10^8\text{ m/s}$ for:  
(a) A $2.5\text{ kB}$ message  
(b) A $5\text{ MB}$ message

*Solution:*
- **Propagation Time (same for both messages):**
  $$\text{Distance} = 12{,}000\text{ km} = 1.2 \times 10^7\text{ m}$$
  $$\text{Propagation Time} = \frac{1.2 \times 10^7\text{ m}}{2.4 \times 10^8\text{ m/s}} = 0.05\text{ s} = 50\text{ ms}$$

- **(a) For $2.5\text{ kB}$ message:**
  $$\text{Message Size} = 2.5 \times 1000 \times 8 = 20{,}000\text{ bits}$$
  $$\text{Transmission Time} = \frac{20{,}000\text{ bits}}{10^6\text{ bps}} = 0.02\text{ s} = 20\text{ ms}$$
  $$\text{Total Latency (ignoring queuing/processing)} = 50\text{ ms} + 20\text{ ms} = 70\text{ ms}$$
  - *Observation:* For a short message over a long distance, **propagation time dominates**.

- **(b) For $5\text{ MB}$ message:**
  $$\text{Message Size} = 5 \times 10^6 \times 8 = 4 \times 10^7\text{ bits}$$
  $$\text{Transmission Time} = \frac{4 \times 10^7\text{ bits}}{10^6\text{ bps}} = 40\text{ s}$$
  $$\text{Total Latency (ignoring queuing/processing)} = 0.05\text{ s} + 40\text{ s} = 40.05\text{ s}$$
  - *Observation:* For a large message, **transmission time dominates**.

**Problem 10 (Bandwidth-Delay Product):**  
A communication link has a bandwidth of $10\text{ Mbps}$ and a one-way propagation delay of $20\text{ ms}$. How many bits (and bytes) can be in transit on the link at the same time?

*Solution:*
$$\text{BDP} = (10 \times 10^6\text{ bps}) \times (20 \times 10^{-3}\text{ s}) = 200{,}000\text{ bits}$$
$$\text{In Bytes} = \frac{200{,}000}{8} = 25{,}000\text{ bytes} = 25\text{ kB}$$

---

### 4.4 Practice Numerical Questions (with Answers)

1. **Q1:** A signal starts with a power of $20\text{ mW}$ and suffers an attenuation of $-6\text{ dB}$ along a cable. What is the signal power at the receiver?  
   - **Answer:** $\approx 5.02\text{ mW}$ (since $-6\text{ dB} \approx 2 \times (-3\text{ dB})$, power is roughly quartered: $20 \times 10^{-0.6} \approx 5.024\text{ mW}$).
2. **Q2:** A noiseless channel has a bandwidth of $4\text{ kHz}$ and uses $8$ signal levels. What is the maximum bit rate?  
   - **Answer:** $2 \times 4000 \times \log_2(8) = 24{,}000\text{ bps} = 24\text{ kbps}$.
3. **Q3:** A channel has a bandwidth of $5\text{ kHz}$ and $\text{SNR}_{\text{dB}} = 20\text{ dB}$. Find the Shannon capacity.  
   - **Answer:** $\text{SNR} = 10^{20/10} = 100$; $C = 5000 \times \log_2(101) \approx 5000 \times 6.658 = 33.29\text{ kbps}$.
4. **Q4:** A network with a bandwidth of $10\text{ Mbps}$ can pass an average of $12{,}000$ frames per minute, with each frame carrying an average of $10{,}000\text{ bits}$. What is the throughput of this network?  
   - **Answer:** $\text{Throughput} = \frac{12{,}000 \times 10{,}000}{60} = 2{,}000{,}000\text{ bps} = 2\text{ Mbps}$ (only $20\%$ of link bandwidth).
5. **Q5:** What is the propagation time if the distance between two points is $4000\text{ km}$ and the propagation speed in optical fiber is $2 \times 10^8\text{ m/s}$?  
   - **Answer:** $\frac{4 \times 10^6}{2 \times 10^8} = 0.02\text{ s} = 20\text{ ms}$.

---

## 5. Common Misconceptions

1. **"The OSI model is the protocol running on the Internet."**  
   *Correction:* The OSI model is a theoretical reference framework. The Internet runs on the **TCP/IP protocol suite**, though engineers still use OSI layer numbers (e.g., "Layer 2 switch", "Layer 3 router", "Layer 7 firewall") as standard terminology.
2. **"Physical (MAC) addresses stay the same from sender to final receiver."**  
   *Correction:* MAC addresses are only valid on the local link and are **rewritten at every router hop**. Logical (IP) addresses remain unchanged end-to-end (excluding NAT).
3. **"Bandwidth and Throughput are the same thing."**  
   *Correction:* Bandwidth is the maximum *potential* capacity of a link; throughput is the *actual* measured rate of successful data delivery, which is always less than or equal to bandwidth.
4. **"Higher bandwidth reduces propagation delay."**  
   *Correction:* Increasing bandwidth reduces **transmission time** (pushing bits onto the wire faster), **not propagation time**. Propagation time depends strictly on physical distance and signal speed in the medium.
5. **"You can plug $\text{SNR}_{\text{dB}}$ directly into Shannon's formula."**  
   *Correction:* Shannon's formula $C = B \log_2(1 + \text{SNR})$ requires the **linear** power ratio $\text{SNR} = 10^{\text{SNR}_{\text{dB}}/10}$, never the decibel value.

---

## 6. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. Define data communication and list its five components.
2. Differentiate between simplex, half-duplex, and full-duplex transmission modes with examples.
3. Calculate the number of duplex links and I/O ports per device required for a fully connected mesh topology with $n = 6$ nodes.
4. Distinguish between point-to-point and multipoint connections.
5. What is encapsulation and decapsulation in the OSI model? Which layer adds both a header and a trailer?
6. Differentiate between physical, logical, and port addresses.
7. Define attenuation, distortion, and noise.
8. State the difference between bandwidth in Hertz and bandwidth in bits per second.
9. Define jitter and explain why it matters in real-time multimedia.

### Long-Answer Questions (6–10 Marks)
1. Explain the four basic physical network topologies (Mesh, Star, Bus, Ring) with neat diagrams, comparing their cabling requirements, fault tolerance, advantages, and limitations.
2. Describe the 7-layer ISO-OSI reference model with a neat diagram. Explain peer-to-peer processes, encapsulation, and the key responsibilities of each layer.
3. Compare and contrast the OSI reference model and the TCP/IP protocol suite.
4. Explain the four levels of addressing in the TCP/IP protocol suite with a multi-hop network example illustrating how addresses change (or stay fixed) across routers.
5. Discuss the three major types of transmission impairment (attenuation, distortion, and four types of noise) and explain how engineers quantify attenuation and noise using dB and SNR.
6. Explain the four components of network latency and the significance of the Bandwidth-Delay Product.

### Numerical Questions (5–8 Marks)
1. Problems on cascaded attenuation/amplification in decibels and converting dB to power ratios.
2. Computing linear $\text{SNR}$ and $\text{SNR}_{\text{dB}}$ from signal and noise powers in mixed units (mW, $\mu$W, W).
3. Calculating maximum bit rate or required signal levels $L$ using **Nyquist's theorem** for a noiseless channel.
4. Calculating maximum channel capacity using **Shannon's theorem** (especially when $\text{SNR}_{\text{dB}}$ is given).
5. Combined **Shannon + Nyquist** problems: finding channel capacity first, then selecting a practical signal level $L$.
6. Computing **Propagation Time**, **Transmission Time**, total **Latency**, **Throughput**, and **Bandwidth-Delay Product** for small vs. large messages.

---

# COMPLETE UNIT REVISION

> *Use this section for focused last-minute exam preparation. It covers every syllabus topic in Unit I.*

## 1. Complete Concept Recap

- **Data Communication Fundamentals:** Exchange of data between devices over a medium governed by a protocol (syntax, semantics, timing). Effectiveness depends on **delivery, accuracy, timeliness, and jitter**. Five components: **message, sender, receiver, transmission medium, protocol**. Data flow modes: **simplex** (one-way), **half-duplex** (two-way, one at a time), **full-duplex** (two-way simultaneously).
- **Networks:** Interconnected nodes using distributed processing. Criteria: **performance** (transit/response time, throughput, delay), **reliability** (failure frequency, recovery, catastrophe), **security**. Physical structures: **point-to-point** vs. **multipoint** connections; topologies: **Mesh** ($\frac{n(n-1)}{2}$ links), **Star** (central hub/switch), **Bus** (shared backbone), **Ring** (repeater loop), **Hybrid**. Architectural models: **Client-Server** vs. **Peer-to-Peer**. Categories: **LAN** (campus/building), **MAN** (city), **WAN** (point-to-point & switched, global), **Internetwork** (connected via routers).
- **Network Models:** Layering provides modularity, abstraction, and interoperability. **OSI Model** has 7 layers: Physical (bits), Data Link (frames, MAC, hop-to-hop), Network (packets, IP, routing), Transport (segments, ports, process-to-process), Session (dialog & checkpoints), Presentation (translation, encryption, compression), Application (user services). **Peer-to-peer** logical communication happens horizontally; physical data flows vertically via **encapsulation** (adding headers + L2 trailer) and **decapsulation**. **TCP/IP** (4 or 5 layers) merges OSI L5–L7 into Application and powers the Internet. **Addressing:** Physical (MAC, hop-to-hop), Logical (IP, end-to-end), Port (16-bit, process-to-process), Specific (URL/email).
- **Digital Transmission Fundamentals:** **Impairment** = **Attenuation** (energy loss, measured in dB), **Distortion** (shape change in composite signals due to differing frequency velocities), **Noise** (thermal, induced, crosstalk, impulse; measured via SNR & $\text{SNR}_{\text{dB}}$). **Data Rate Limits:** **Nyquist** ($2B\log_2 L$, noiseless) and **Shannon** ($B\log_2(1+\text{SNR})$, noisy). **Performance:** Bandwidth (Hz vs. bps), Throughput (actual rate $\le$ bandwidth), Latency (propagation + transmission + queuing + processing), Bandwidth-Delay Product (bits in flight), Jitter (variation in delay).

## 2. Important Definitions

- **Protocol:** A set of rules (defining syntax, semantics, and timing) that governs data communications between communicating devices.
- **Jitter:** Variation in packet arrival time (uneven delay across packets in a stream).
- **Physical Topology:** The geometric arrangement of links and connecting devices in a network.
- **Encapsulation:** The process of wrapping an upper-layer PDU inside a lower-layer header (and trailer at Layer 2) as data moves down the protocol stack.
- **Peer-to-Peer Process:** Logical horizontal communication between corresponding Layer-$N$ entities on sender and receiver hosts.
- **Attenuation:** Loss of signal energy as it overcomes the resistance of a transmission medium.
- **Distortion:** Alteration of a composite signal's shape caused by different frequency components traveling at different propagation speeds.
- **Signal-to-Noise Ratio (SNR):** Ratio of average signal power to average noise power at a point in the transmission path.
- **Throughput:** The actual rate at which data is successfully delivered across a network.
- **Latency:** Total time elapsed from when the first bit of a message leaves the sender until the last bit arrives at the destination.
- **Bandwidth-Delay Product (BDP):** The product of link bandwidth and propagation delay, representing the maximum number of bits that can simultaneously occupy the link.

## 3. Important Formulas and Numerical Concepts

| Formula | Variables & Units | When to Use / Key Condition |
| :--- | :--- | :--- |
| $\text{Mesh Links} = \frac{n(n-1)}{2}$ | $n$ = number of nodes | Fully connected mesh with **duplex** links (ports/node $= n - 1$). |
| $\text{dB} = 10 \log_{10}\left(\frac{P_2}{P_1}\right)$ | $P_1, P_2$ = input/output power (same units) | Attenuation ($-$ dB) or amplification ($+$ dB); $-3\text{ dB} \implies$ power halved. |
| $\text{dB}_{\text{total}} = \sum \text{dB}_i$ | $\text{dB}_i$ = gain/loss of stage $i$ | Cascaded cables and amplifiers. |
| $\text{SNR} = \frac{P_{\text{signal}}}{P_{\text{noise}}}$ | Powers in **identical units** (W or mW) | Linear signal-to-noise ratio (unitless). |
| $\text{SNR}_{\text{dB}} = 10 \log_{10}(\text{SNR})$ | $\text{SNR} = 10^{\text{SNR}_{\text{dB}}/10}$ | Converting between linear SNR and decibels. |
| $\text{BitRate} = 2 B \log_2 L$ | $B$ (Hz), $L$ (signal levels), BitRate (bps) | **Nyquist:** Ideal **noiseless** channel; or finding $L$ for a target rate. |
| $C = B \log_2(1 + \text{SNR})$ | $B$ (Hz), **linear** $\text{SNR}$, $C$ (bps) | **Shannon:** Real **noisy** channel upper bound. Convert $\text{SNR}_{\text{dB}}$ to linear first! |
| $t_{\text{prop}} = \frac{\text{Distance}}{\text{Speed}}$ | Distance (m), Speed (m/s), $t_{\text{prop}}$ (s) | Time for one bit to traverse the medium. |
| $t_{\text{trans}} = \frac{\text{Message Size}}{\text{Bandwidth}}$ | Size (**bits**), Bandwidth (**bps**), $t_{\text{trans}}$ (s) | Time to push all bits of a message onto the link (multiply bytes by 8!). |
| $\text{Latency} = t_{\text{prop}} + t_{\text{trans}} + t_{\text{queue}} + t_{\text{proc}}$ | All times in seconds (or ms) | End-to-end message delivery delay. |
| $\text{BDP} = B_{\text{bps}} \times t_{\text{prop}}$ | $B_{\text{bps}}$ (bps), $t_{\text{prop}}$ (s), BDP (bits) | Maximum bits simultaneously in flight on a link. |

## 4. Important Diagrams

### Diagram 1: OSI 7-Layer Encapsulation & PDU Flow
*Shows how data is encapsulated with headers (and L2 trailer) moving down the sender stack and decapsulated moving up the receiver stack.*

```mermaid
flowchart LR
    L7["L7-L5<br/>Data"] --> L4["L4 Transport<br/>Segment"]
    L4 --> L3["L3 Network<br/>Packet"]
    L3 --> L2["L2 Data Link<br/>Frame (H2+Pkt+T2)"]
    L2 --> L1["L1 Physical<br/>Bits"]
```

### Diagram 2: Multi-Hop Addressing Behavior
*Illustrates that MAC addresses change at every router hop while IP and Port addresses stay constant end-to-end.*

```mermaid
flowchart LR
    A["Host A<br/>IP: A · MAC: M1"] -->|"MAC: M1 → R1<br/>IP: A → B"| R["Router R<br/>MACs: R1 | R2"]
    R -->|"MAC: R2 → M2<br/>IP: A → B"| B["Host B<br/>IP: B · MAC: M2"]
```

## 5. Comparison Tables

### OSI Layers Summary (Top to Bottom)

| # | Layer | PDU | Core Function | Address Type | Key Device / Protocols |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 7 | Application | Data | User network services | Specific (URL/Email) | HTTP, DNS, SMTP, FTP, TELNET |
| 6 | Presentation | Data | Translation, encryption, compression | — | TLS/SSL, JPEG, ASCII/UTF-8 |
| 5 | Session | Data | Dialog control, synchronization checkpoints | — | NetBIOS, RPC |
| 4 | Transport | Segment / Datagram | Process-to-process delivery, end-to-end flow/error control | Port (16-bit) | TCP, UDP, SCTP |
| 3 | Network | Packet | Host-to-host delivery, routing | Logical (IP) | Router, IP, ARP, ICMP, IGMP |
| 2 | Data Link | Frame | Hop-to-hop delivery, framing, MAC, access control | Physical (MAC) | Switch, Bridge, Ethernet, Wi-Fi |
| 1 | Physical | Bits | Bit transmission over medium | — | Hub, Repeater, Cables |

### Nyquist vs. Shannon

| Criterion | Nyquist Bit Rate | Shannon Capacity |
| :--- | :--- | :--- |
| **Channel Type** | Ideal noiseless channel | Real noisy channel |
| **Formula** | $2 B \log_2 L$ | $B \log_2(1 + \text{SNR})$ |
| **Depends on Signal Levels ($L$)?** | Yes | No |
| **Practical Role** | Determines required $L$ for a chosen data rate | Sets absolute theoretical upper limit on error-free rate |

## 6. Important Technical Points

- Only the **Data Link Layer (Layer 2)** adds both a **header and a trailer** (for error detection like CRC/FCS).
- **Flow control & Error control** exist at both **Data Link** (hop-to-hop) and **Transport** (end-to-end / process-to-process) layers.
- In a **Mesh** topology with $n$ nodes, adding 1 new node requires $n$ new duplex links; in a **Star**, it requires only $1$ link.
- **Impulse noise** is the primary threat to digital data; **thermal noise** sets the unavoidable physical noise floor.
- **$-3\text{ dB}$** = half power; **$-10\text{ dB}$** = $\frac{1}{10}$ power; **$+10\text{ dB}$** = $10\times$ power; **$+20\text{ dB}$** = $100\times$ power.
- For **short messages over long links**, propagation time dominates latency; for **large files**, transmission time dominates.
- In networking numericals, always convert **Bytes $\to$ Bits** ($\times 8$) before dividing by Bandwidth in bps.

## 7. Frequently Confused Concepts

- **OSI vs. TCP/IP:** OSI is a 7-layer theoretical reference model; TCP/IP is the 4/5-layer practical protocol suite powering the Internet (merging OSI L5–L7 into Application).
- **Logical (IP) vs. Physical (MAC) Address:** IP identifies the host end-to-end across networks and stays constant across routers; MAC identifies the interface on a local link and changes at every router hop.
- **Propagation Time vs. Transmission Time:** Propagation time is how fast a bit travels along the wire ($\text{Distance}/\text{Speed}$); transmission time is how long it takes to push the entire message onto the wire ($\text{Size}/\text{Bandwidth}$).
- **Bandwidth vs. Throughput:** Bandwidth is theoretical link capacity; throughput is the actual measured delivery rate ($\le$ bandwidth).
- **Attenuation vs. Distortion:** Attenuation reduces signal *amplitude/energy*; distortion alters signal *shape* because different frequencies travel at different speeds.

## 8. Important University Examination Questions

- **Short-Answer:** 5 components of data communication; 4 network characteristics; Simplex/Half/Full-duplex comparison; Mesh link formula; OSI encapsulation; 4 TCP/IP addressing levels; Attenuation vs. Distortion vs. Noise; Bandwidth vs. Throughput; Jitter.
- **Long-Answer:** Physical topologies (Mesh, Star, Bus, Ring) with diagrams and trade-offs; 7-layer OSI architecture with responsibilities and encapsulation diagram; OSI vs. TCP/IP comparison; Multi-hop addressing walkthrough; Transmission impairments and noise types; Four components of latency and BDP.
- **Numerical:** Cascaded dB gain/loss; SNR & $\text{SNR}_{\text{dB}}$ unit-conversion problems; Nyquist bit rate and finding $L$; Shannon capacity from $\text{SNR}_{\text{dB}}$; Combined Shannon + Nyquist design; Propagation vs. Transmission time and Bandwidth-Delay Product.

## 9. One-Page Rapid Revision

- **Data Comm:** 4 traits = *Delivery, Accuracy, Timeliness, Jitter* | 5 components = *Message, Sender, Receiver, Medium, Protocol (Syntax, Semantics, Timing)* | Modes = *Simplex (1-way), Half-Duplex (turn-taking), Full-Duplex (simultaneous)*.
- **Networks:** Criteria = *Performance, Reliability, Security* | Connections = *Point-to-Point, Multipoint* | Topologies = *Mesh ($\frac{n(n-1)}{2}$ links, $n-1$ ports), Star (central SPOF), Bus (backbone), Ring (repeaters), Hybrid* | Scale = *LAN < MAN < WAN < Internetwork*.
- **OSI (Bottom $\to$ Top Mnemonic — "Please Do Not Throw Sausage Pizza Away"):**
  `1-Physical (Bits)` $\to$ `2-Data Link (Frames, MAC, H+T)` $\to$ `3-Network (Packets, IP, Routing)` $\to$ `4-Transport (Segments, Ports, Process-to-Process)` $\to$ `5-Session (Dialog/Checkpoints)` $\to$ `6-Presentation (Translate/Encrypt/Compress)` $\to$ `7-Application (Services)`.
- **TCP/IP (5-Layer):** Physical, Data Link, Network (IP/ARP/RARP/ICMP/IGMP), Transport (TCP/UDP/SCTP), Application (HTTP/DNS/SMTP/FTP/TELNET/SNMP).
- **Addresses:** MAC (48-bit, hop-to-hop, **changes**), IP (32/128-bit, end-to-end, **fixed**), Port (16-bit, process-to-process, **fixed**), Specific (URL/email).
- **Impairments:** Attenuation ($\text{dB} = 10\log_{10}(P_2/P_1)$, $-3\text{ dB} = \text{half}$), Distortion (phase shift in composite signals), Noise (Thermal, Induced, Crosstalk, Impulse; $\text{SNR}_{\text{dB}} = 10\log_{10}(\text{SNR})$).
- **Data Rate Limits:**
  - **Nyquist (Noiseless):** $\text{BitRate} = 2 B \log_2 L$
  - **Shannon (Noisy):** $C = B \log_2(1 + \text{SNR})$ *(ALWAYS convert $\text{SNR}_{\text{dB}}$ to linear $10^{\text{dB}/10}$ first!)*
- **Performance:** $\text{Latency} = \frac{\text{Dist}}{\text{Speed}} + \frac{\text{Size (bits)}}{\text{BW (bps)}} + t_{\text{queue}} + t_{\text{proc}}$ | $\text{BDP} = B_{\text{bps}} \times t_{\text{prop}}$ (bits in pipe).
