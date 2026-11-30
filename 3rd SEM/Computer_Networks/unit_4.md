# Unit IV: Address Mapping, Error Reporting, Multicasting, Forwarding & Unicast Routing

> **Subject:** Computer Networks  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./unit-1.md) | [Unit II](https://www.google.com/search?q=./unit-2.md) | [Unit III](https://www.google.com/search?q=./unit-3.md) | **Unit IV (Current)** | [Unit V](https://www.google.com/search?q=./unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Problem-Solving Focus |
| :--- | :--- | :--- |
| **1. Address Mapping & Configuration** | Static vs Dynamic Mapping, ARP, RARP, BOOTP, DHCP | Tracing ARP broadcast/unicast across hops; DHCP DORA flow |
| **2. Error Reporting & Multicasting** | ICMP (Error & Query messages), IGMP (Membership, Query/Report/Leave) | Identifying ICMP message types; Ping & Traceroute mechanics |
| **3. Delivery & Forwarding** | Direct vs Indirect Delivery, Forwarding Techniques & Process, Routing Table | Longest-Prefix Matching (Classless routing table lookups) |
| **4. Unicast Routing Protocols** | Optimization, Intra/Inter-Domain Routing, Distance Vector (Bellman-Ford), Link State (Dijkstra) | Step-by-step Distance Vector table updates; Dijkstra's Shortest-Path trace |

---

## 1. Address Mapping, Error Reporting & Multicasting

### 1.1 Address Mapping: ARP, RARP, BOOTP & DHCP

Hosts and routers are identified globally by **Logical (IP) addresses**, but frames on a local physical link (Ethernet/Wi-Fi) can only be delivered using **Physical (MAC) addresses**. Mapping between these two layers is either **Static** (manual table—impractical for large/dynamic networks) or **Dynamic** (protocol-based).

#### A. ARP (Address Resolution Protocol)
**Purpose:** Resolves a known **IPv4 address** into an unknown **MAC address** on the local link.

**Working Mechanism:**
1. Host A wants to send a packet to an IP on its local subnet (or to its default gateway) and checks its **ARP Cache**.
2. If not cached, Host A broadcasts an **ARP Request** (`Dst MAC = FF:FF:FF:FF:FF:FF`) containing its own IP/MAC and the target IP.
3. Every node on the LAN receives the broadcast, but **only the target** recognizes its IP and sends back a **unicast ARP Reply** containing its MAC address.
4. Host A updates its **ARP Cache** (with a TTL timer) and transmits the frame.

```text
  Host A (IP_A, MAC_A)                              Host B (IP_B, MAC_B)
         |                                                   |
         |--- ARP Request (Broadcast: Who has IP_B?) ------->| (All LAN hosts hear)
         |<-- ARP Reply (Unicast: IP_B is at MAC_B) ---------| (Only B replies)
         |                                                   |
```

**Four Cases Using ARP:**
1. Sender is a host sending to another host on the **same network** $\to$ resolves target host's MAC.
2. Sender is a host sending to a host on **another network** $\to$ resolves **default router's** MAC.
3. Sender is a router forwarding to a host on an **attached network** $\to$ resolves target host's MAC.
4. Sender is a router forwarding to **another router** $\to$ resolves next-hop router's MAC.

#### B. RARP (Reverse Address Resolution Protocol)
**Purpose:** Allows a diskless workstation (which knows its burned-in **MAC address** but not its IP) to request its **IPv4 address** from an RARP server.
- **Limitation:** Operates at Layer 2 using broadcast, so **routers do not forward RARP requests**—requiring an RARP server on every single LAN. Obsolete today; replaced by BOOTP and DHCP.

#### C. BOOTP (Bootstrap Protocol)
**Purpose:** Successor to RARP operating over **UDP** (Ports 67/68). Unlike RARP, BOOTP can cross routers using a **Relay Agent** and provides IP address, subnet mask, default gateway, and boot-file info.
- **Limitation:** **Static configuration**—an administrator must manually pre-configure a fixed MAC-to-IP table.

#### D. DHCP (Dynamic Host Configuration Protocol)
**Purpose:** Automates dynamic IP assignment (**plug-and-play**), subnet mask, default gateway, and DNS server addresses using a **lease** model (UDP Ports 67/68).

**The 4-Step DORA Process:**
1. **D — DHCPDISCOVER (Client $\to$ Broadcast):** Client broadcasts a request looking for a DHCP server.
2. **O — DHCPOFFER (Server $\to$ Broadcast/Unicast):** Server(s) respond with an available IP address and lease duration.
3. **R — DHCPREQUEST (Client $\to$ Broadcast):** Client accepts one offer (broadcasting so other servers withdraw theirs).
4. **A — DHCPACK (Server $\to$ Broadcast/Unicast):** Server confirms the lease and sends full configuration parameters.

```mermaid
sequenceDiagram
    participant C as DHCP Client
    participant S as DHCP Server
    C->>S: 1. DHCPDISCOVER (Broadcast)
    S-->>C: 2. DHCPOFFER (IP + Lease Time)
    C->>S: 3. DHCPREQUEST (Accept Offer)
    S-->>C: 4. DHCPACK (Confirm Lease)
```

| Protocol | Maps | Transport | Configuration Type | Crosses Routers? | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **ARP** | IP $\to$ MAC | Layer 2 (no IP) | Dynamic (cached) | No (link-local) | Active (IPv4) |
| **RARP** | MAC $\to$ IP | Layer 2 (no IP) | Static server table | No | Obsolete |
| **BOOTP** | MAC $\to$ IP + config | UDP (67/68) | Static server table | Yes (Relay Agent) | Legacy |
| **DHCP** | Dynamic IP + config | UDP (67/68) | **Dynamic (Lease)** | Yes (Relay Agent) | **Standard** |

---

### 1.2 ICMP (Internet Control Message Protocol)

**Why ICMP exists:** IP is an unreliable, best-effort protocol with no built-in error reporting or diagnostic queries. **ICMP** (encapsulated directly inside IPv4 with `Protocol = 1`) compensates by sending control and error messages back to the **original source IP**.

#### Categories of ICMP Messages

1. **Error-Reporting Messages** *(always sent to the original source; never generated for an ICMP error message itself or for multicast/broadcast packets)*:
   - **Destination Unreachable (Type 3):** Host, network, or port unreachable; or fragmentation needed when `DF = 1`.
   - **Source Quench (Type 4):** *(Deprecated)* Notified sender of congestion.
   - **Time Exceeded (Type 11):** `TTL` reached `0` in transit (routing loop), or fragment reassembly timer expired.
   - **Parameter Problem (Type 12):** Ambiguous or invalid IP header field.
   - **Redirection (Type 5):** Router informs host of a better first-hop router on the same LAN.

2. **Query (Diagnostic) Messages:**
   - **Echo Request (Type 8) & Echo Reply (Type 0):** Used by **`ping`** to test host reachability and Round-Trip Time (RTT).
   - **Timestamp Request (13) & Reply (14):** Measures clock synchronization and one-way/round-trip transit times.

> **Debugging Tools Powered by ICMP:**  
> - **`ping`:** Sends ICMP Echo Request (Type 8) and waits for Echo Reply (Type 0).  
> - **`traceroute` (`tracert`):** Sends probes with `TTL = 1, 2, 3...` and collects ICMP **Time Exceeded (Type 11)** replies from each router along the path until reaching the destination.

---

### 1.3 IGMP (Internet Group Management Protocol)

**Purpose:** While IP multicasting delivers a single packet to multiple receivers (Class D `224.0.0.0`–`239.255.255.255`), a multicast router needs to know **which multicast groups have active members on its attached LAN**. **IGMP** manages group membership between hosts and their **local multicast router** (it is *not* a multicast routing protocol between routers).

#### Three Core IGMP Messages
1. **Query (General & Group-Specific):** Sent periodically by the multicast router (`224.0.0.1` all-hosts) to check if any hosts still belong to multicast groups.
2. **Membership Report:** Sent by a host when joining a group (unsolicited) or in reply to a router's Query (only *one* host per group on the LAN needs to reply—report suppression).
3. **Leave Group (IGMPv2+):** Sent by a host when leaving a group (`224.0.0.2` all-routers); the router then sends a group-specific query to verify no other members remain.

---

## 2. Network Layer: Delivery, Forwarding & Routing

### 2.1 Direct vs. Indirect Delivery

1. **Direct Delivery:** Occurs when the final destination host is on the **same physical network** as the sender (or the last router). The sender extracts the destination MAC via ARP and sends the frame directly.
2. **Indirect Delivery:** Occurs when the destination is on a **different network**. The packet travels hop-by-hop through one or more **routers** until it reaches the router directly attached to the destination network, where the final hop is **direct delivery**.

```mermaid
flowchart LR
    S["Source Host<br/>Net 1"] -->|"Indirect Delivery (via Router)"| R1["Router"]
    R1 -->|"Direct Delivery (Same LAN)"| D["Destination Host<br/>Net 2"]
```

---

### 2.2 Forwarding Techniques & Process

**Forwarding** is the local router action of placing an incoming packet onto the appropriate outgoing interface using its **Routing Table**.

#### Four Forwarding Techniques (Simplifying Routing Tables)
1. **Next-Hop Method:** Table stores only the **next-hop router's IP** rather than the complete path to the destination (saves massive memory).
2. **Network-Specific Method:** Table stores **one entry per destination network** rather than one entry per individual host.
3. **Host-Specific Method:** Stores a full 32-bit host address (`/32`) when a specific host needs special routing or security monitoring.
4. **Default Method (`0.0.0.0/0`):** A catch-all entry used when no specific network matches (sends packets to a default gateway).

#### Classless Forwarding Process: Longest-Prefix Matching (LPM)
In CIDR (classless) networks, a destination IP may match multiple overlapping prefixes in a routing table. The router applies the **Longest-Prefix Match** rule: **choose the matching entry with the largest prefix length (`/n` — most specific mask)**.

---

#### Solved Problem: Longest-Prefix Matching

**Problem 1 (Routing Table Lookup):**  
A router has the following routing table:

| Prefix / Mask | Next Hop | Interface |
| :--- | :--- | :--- |
| `140.24.7.0/24` | `192.168.1.1` | `eth0` |
| `140.24.7.128/25` | `192.168.2.1` | `eth1` |
| `140.24.7.192/26` | `192.168.3.1` | `eth2` |
| `0.0.0.0/0` (Default) | `192.168.4.1` | `eth3` |

Where will the router forward a packet destined for **`140.24.7.200`**?

*Solution:*
1. Check `140.24.7.0/24` (`140.24.7.0` – `.255`): **Matches** (prefix length `24`).
2. Check `140.24.7.128/25` (`140.24.7.128` – `.255`): **Matches** (prefix length `25`).
3. Check `140.24.7.192/26` (`140.24.7.192` – `.255`): **Matches** (prefix length `26`).
4. Check `0.0.0.0/0`: **Matches** (prefix length `0`).
- **Winner:** Longest prefix is **`/26`** $\implies$ Forward to Next Hop **`192.168.3.1`** via **`eth2`**.

---

### 2.3 Routing Table Structure

A typical dynamic routing table contains:
- **Destination Network / Mask** (e.g., `140.24.7.192/26`)
- **Next-Hop IP Address** (or `Direct` if on-link)
- **Outgoing Interface** (`eth0`, `eth1`, etc.)
- **Flags** (`U` = Up, `G` = Gateway/Indirect, `H` = Host-specific, `D` = Dynamic)
- **Metric / Cost** (hop count, bandwidth cost, delay)

- **Static Routing Table:** Manually configured by an admin; does not adapt to link failures.
- **Dynamic Routing Table:** Automatically updated by routing protocols (RIP, OSPF, BGP) when topology changes.

---

## 3. Unicast Routing Protocols (with Problem Solving)

### 3.1 Optimization, Intra-Domain & Inter-Domain Routing

An **Autonomous System (AS)** is a group of networks and routers under a **single administrative authority** (e.g., an ISP or university).
- **Intra-Domain Routing (IGP — Interior Gateway Protocol):** Routing **inside** an AS. Focuses on **optimization** (finding the lowest-cost path using metrics like hop count, delay, or bandwidth). Examples: **Distance Vector (RIP)**, **Link State (OSPF)**.
- **Inter-Domain Routing (EGP — Exterior Gateway Protocol):** Routing **between** different ASes. Focuses on **policy, reachability, and scale** rather than pure shortest-hop cost. Example: **Path Vector (BGP)**.

---

### 3.2 Distance Vector Routing (DVR)

**Underlying Principle:** Each router maintains a 1D vector (table) of the **minimum distance (cost)** to every destination network and periodically shares its **entire distance vector** with its **immediate neighbors only** ("routing by rumor").

#### Bellman-Ford Equation
If router $X$ receives a distance vector from neighbor $Y$, the updated cost from $X$ to destination $Z$ via $Y$ is:
$$D_X(Z) = \min_{Y \in \text{Neighbors}(X)} \left\{ c(X, Y) + D_Y(Z) \right\}$$
Where $c(X, Y)$ is the direct link cost from $X$ to $Y$, and $D_Y(Z)$ is $Y$'s advertised cost to $Z$.

#### Count-to-Infinity Problem & Solutions
If a link breaks, routers can form a **routing loop** where two neighbors keep incrementing each other's advertised hop count toward infinity (e.g., RIP sets `16` = infinity).
- **Solutions:**
  1. **Define Infinity:** Cap max hop count (e.g., `16` in RIP).
  2. **Split Horizon:** Never advertise a route back out the same interface from which it was learned.
  3. **Poison Reverse:** Advertise the route back with cost $= \infty$ so the neighbor knows not to use it.

---

#### Solved Problem: Distance Vector Routing Table Update

**Problem 2 (Bellman-Ford Update):**  
Router **C** has direct neighbors **A** (link cost $2$), **B** (link cost $5$), and **D** (link cost $1$). Router C receives the following distance vectors for destinations `{A, B, C, D, E}`:
- From **A**: `[0, 3, 2, 4, 6]`
- From **B**: `[3, 0, 5, 2, 4]`
- From **D**: `[4, 2, 1, 0, 3]`

Compute Router C's new routing table (Cost and Next Hop).

*Solution (Compute $c(C, Y) + D_Y(Z)$ for each neighbor $Y$ and take the minimum):*
- **To A:** via A $= 2 + 0 =$ **`2`** | via B $= 5 + 3 = 8$ | via D $= 1 + 4 = 5$ $\implies$ **Cost `2`, Next Hop `A`**
- **To B:** via A $= 2 + 3 = 5$ | via B $= 5 + 0 = 5$ | via D $= 1 + 2 =$ **`3`** $\implies$ **Cost `3`, Next Hop `D`**
- **To C:** **`0` (Local)**
- **To D:** via A $= 2 + 4 = 6$ | via B $= 5 + 2 = 7$ | via D $= 1 + 0 =$ **`1`** $\implies$ **Cost `1`, Next Hop `D`**
- **To E:** via A $= 2 + 6 = 8$ | via B $= 5 + 4 = 9$ | via D $= 1 + 3 =$ **`4`** $\implies$ **Cost `4`, Next Hop `D`**

---

### 3.3 Link State Routing (LSR)

**Underlying Principle:** Every router learns the **complete topology map** of the entire AS and independently runs **Dijkstra's Shortest Path First (SPF)** algorithm to build its routing table.

#### Four Steps of Link State Routing
1. **Discover Neighbors:** Send `Hello` packets to learn immediate neighbors and link costs.
2. **Build Link State Packet (LSP):** Each router creates an LSP listing its own ID, its neighbors, and direct link costs.
3. **Reliable Flooding:** Every router floods its LSP to **all** routers in the AS, building an identical **Link State Database (LSDB)**.
4. **Compute Shortest Paths:** Each router runs **Dijkstra's Algorithm** on the LSDB to construct its shortest-path tree.

---

#### Solved Problem: Dijkstra's Algorithm Trace

**Problem 3 (Shortest Path Tree from Node A):**  
Given an undirected weighted graph with edges: `A-B (2)`, `A-C (5)`, `B-C (1)`, `B-D (4)`, `C-D (2)`, `C-E (6)`, `D-E (3)`. Find shortest paths from **A** to all nodes.

*Solution:*

| Step | Visited Set ($N'$) | $D(B), p(B)$ | $D(C), p(C)$ | $D(D), p(D)$ | $D(E), p(E)$ | Pick Next Min |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| **0** | `{A}` | $2, A$ | $5, A$ | $\infty$ | $\infty$ | **B** (cost 2) |
| **1** | `{A, B}` | — | $\min(5, 2+1)=\mathbf{3, B}$ | $2+4=\mathbf{6, B}$ | $\infty$ | **C** (cost 3) |
| **2** | `{A, B, C}` | — | — | $\min(6, 3+2)=\mathbf{5, C}$ | $3+6=\mathbf{9, C}$ | **D** (cost 5) |
| **3** | `{A, B, C, D}` | — | — | — | $\min(9, 5+3)=\mathbf{8, D}$ | **E** (cost 8) |
| **4** | `{A, B, C, D, E}` | Done | — | — | — | — |

**Final Routing Table at A:**
- To **B**: Cost `2`, Next Hop `B` (`A → B`)
- To **C**: Cost `3`, Next Hop `B` (`A → B → C`)
- To **D**: Cost `5`, Next Hop `B` (`A → B → C → D`)
- To **E**: Cost `8`, Next Hop `B` (`A → B → C → D → E`)

---

#### Comparison: Distance Vector vs. Link State Routing

| Feature | Distance Vector (e.g., RIP) | Link State (e.g., OSPF) |
| :--- | :--- | :--- |
| **View of Network** | Only neighbors' tables ("routing by rumor") | **Complete topology map** (LSDB) |
| **What is Shared?** | Entire routing table to **neighbors only** | Small **LSPs flooded to all** routers |
| **Algorithm** | Bellman-Ford | **Dijkstra's SPF** |
| **Convergence Speed** | Slow; prone to **Count-to-Infinity** | **Fast**; loop-free |
| **CPU / Memory Overhead** | Low | Higher (stores full graph + runs SPF) |

---

## 4. University Examination Questions

### Short-Answer Questions (2–4 Marks)
1. Distinguish between ARP and RARP.
2. List the 4 steps of DHCP (DORA).
3. Why is ICMP needed in IPv4? Name two error-reporting and two query messages.
4. Differentiate between Direct and Indirect delivery.
5. What is Longest-Prefix Matching?
6. Distinguish between Intra-domain and Inter-domain routing.
7. What is the Count-to-Infinity problem? How do Split Horizon and Poison Reverse mitigate it?

### Long-Answer Questions (6–10 Marks)
1. Explain ARP in detail with packet exchange and the four operational cases.
2. Explain DHCP's DORA process and compare RARP, BOOTP, and DHCP.
3. Explain ICMP message categories and how `ping` and `traceroute` use ICMP.
4. Describe IGMP and its role in IP multicasting.
5. Explain Distance Vector Routing (Bellman-Ford) vs. Link State Routing (Dijkstra) with a comparison table.

### Numerical / Algorithmic Questions (5–8 Marks)
1. Perform Longest-Prefix Matching on a given classless routing table.
2. Compute updated Distance Vector routing tables using the Bellman-Ford equation.
3. Trace Dijkstra's Shortest Path First algorithm step-by-step on a weighted network graph.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Address Mapping:** **ARP** resolves IP $\to$ MAC (broadcast request, unicast reply). **RARP** (obsolete) resolved MAC $\to$ IP at L2. **BOOTP** added UDP + relay agents (static). **DHCP** adds dynamic IP leasing via **DORA** (Discover, Offer, Request, Ack).
- **Error Reporting & Multicasting:** **ICMP** (`Proto = 1`) reports errors to the source (Dest Unreachable, Time Exceeded, Redirect, Parameter Problem) and supports queries (Echo Request/Reply for `ping`, `TTL` expiry for `traceroute`). **IGMP** manages local LAN multicast group membership (Query, Report, Leave) between hosts and the local multicast router.
- **Delivery & Forwarding:** **Direct** (same subnet) vs **Indirect** (across routers). Forwarding optimizations: Next-hop, Network-specific, Host-specific, Default (`0.0.0.0/0`). Classless forwarding uses **Longest-Prefix Matching** (most specific `/n` wins).
- **Unicast Routing:** Intra-domain (IGP) optimizes within an AS; Inter-domain (EGP) routes between ASes. **DVR** (Bellman-Ford, neighbor sharing, slow convergence, Count-to-Infinity). **LSR** (LSP flooding to all, LSDB, Dijkstra's SPF, fast convergence).

## 2. Important Definitions
- **ARP:** Protocol that dynamically maps a 32-bit IPv4 address to a 48-bit MAC address on a local link.
- **DHCP:** Dynamic Host Configuration Protocol; dynamically leases IP addresses and network parameters via DORA.
- **ICMP:** Network-layer companion protocol providing error reporting and diagnostics for IP.
- **IGMP:** Protocol used by hosts and adjacent multicast routers to manage multicast group memberships.
- **Longest-Prefix Match:** Forwarding rule that selects the matching routing table entry with the longest subnet mask (`/n`).
- **Autonomous System (AS):** A collection of networks and routers under a single administrative control.

## 3. Important Formulas and Numerical Concepts
- **Bellman-Ford:** $D_X(Z) = \min_Y \{ c(X, Y) + D_Y(Z) \}$
- **Dijkstra's Relaxation:** $D(v) = \min(D(v), D(u) + w(u, v))$ for unvisited neighbor $v$ of newly finalized node $u$.
- **LPM Rule:** Match destination IP against all prefixes (`IP AND Mask == Network`); pick **largest `n`**.

## 4. Important Diagrams
```text
DORA (DHCP):  Client --[Discover]--> Server --[Offer]--> Client --[Request]--> Server --[ACK]--> Client
ARP:          Sender --[Broadcast Request: Who has IP?]--> Target --[Unicast Reply: MAC]--> Sender
```

## 5. Comparison Tables
- **ARP vs RARP vs BOOTP vs DHCP:** See Section 1.1 table.
- **DVR vs LSR:** See Section 3.3 table.

## 6. Important Technical Points
- ARP Request is **Broadcast**; ARP Reply is **Unicast**.
- ICMP errors are **never** sent for an ICMP error message, fragmented non-first packets, or broadcast/multicast packets.
- IGMP operates **only** between hosts and their local multicast router (not across the whole Internet).
- Split Horizon + Poison Reverse mitigate 2-node routing loops in DVR, but cannot prevent all 3+ node loops.

## 7. Frequently Confused Concepts
- **ARP vs. DNS:** ARP maps **IP $\to$ MAC** (local LAN); DNS maps **Domain Name $\to$ IP** (global Internet).
- **IGMP vs. Multicast Routing:** IGMP tells the local router *who wants multicast traffic on this LAN*; multicast routing protocols move traffic *between routers*.
- **DVR vs. LSR:** DVR shares *what it knows (distance vectors) with neighbors only*; LSR shares *who its neighbors are (LSPs) with everyone*.

## 8. Important University Examination Questions
- **Short:** ARP vs RARP; DORA; ICMP types; Direct vs Indirect; LPM; Count-to-Infinity.
- **Long:** ARP cases; DHCP DORA; ICMP & `ping`/`traceroute`; IGMP; DVR vs LSR.
- **Numerical:** LPM table lookup; Bellman-Ford table update; Dijkstra's SPF trace.

## 9. One-Page Rapid Revision
- **Mapping:** *ARP* (IP$\to$MAC, Bcast/Ucast) | *RARP* (MAC$\to$IP, L2) | *BOOTP* (Static UDP) | *DHCP* (Dynamic **DORA**: Discover, Offer, Request, Ack).
- **ICMP (`Proto=1`):** Errors (Dest Unreach `3`, Time Exceeded `11`, Redirect `5`, Param `12`) + Queries (`ping` Echo `8/0`, `traceroute` uses `TTL=1,2,3...`).
- **IGMP:** Local multicast group membership (`Query`, `Report`, `Leave`).
- **Forwarding:** Direct (same net) vs Indirect (via router); **Longest-Prefix Match** (largest `/n` wins); Default route = `0.0.0.0/0`.
- **Unicast Routing:**
  - *DVR (RIP):* Bellman-Ford $c(X,Y)+D_Y(Z)$, neighbor-only, Count-to-Infinity (fix: Split Horizon / Poison Reverse).
  - *LSR (OSPF):* LSP flooding $\to$ full LSDB $\to$ Dijkstra's SPF, fast convergence, loop-free.
