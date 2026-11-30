# Unit V: Multi-Way Search Trees (B-Trees, B+ Trees) & Hashing

> **Subject:** Data Structures and Applications using C (DSA with C)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Reema Thareja (*Data Structures using C*, 2nd Ed.)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./dsa-unit-1.md) | [Unit II](https://www.google.com/search?q=./dsa-unit-2.md) | [Unit III](https://www.google.com/search?q=./dsa-unit-3.md) | [Unit IV](https://www.google.com/search?q=./dsa-unit-4.md) | **Unit V (Current)**

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Problem-Solving & Trace Focus |
| :--- | :--- | :--- |
| **1. B-Trees** | Multi-way Search Trees, B-Tree of order $m$: Search, Insert, Delete, Applications | Step-by-step insertion (node splitting) & deletion (borrow/merge) |
| **2. B+ Trees** | B+ Tree Structure (internal routing vs. linked leaves), Search, Insert, Delete | B-Tree vs. B+ Tree comparison; leaf copy-up rule |
| **3. Hashing & Collisions** | Hash Tables, Hash Functions (Division, Multiplication, Mid-Square, Folding), Collisions | Computing hash indices & Load Factor ($\alpha$) |
| **4. Collision Resolution** | Separate Chaining, Open Addressing (Linear Probing, Quadratic Probing, Double Hashing) | Tracing key insertions across all 3 probing methods |

---

## 1. Multi-Way Search Trees & B-Trees

### 1.1 Why Multi-Way Search Trees Exist
Binary trees (AVL/BST) work well in RAM, but when indexing gigabytes of data on **disk**, each node access is a slow disk I/O. An **$m$-way search tree** packs up to $m - 1$ sorted keys and $m$ child pointers into a **single disk block/page**, slashing tree height from $\log_2 N$ to $\log_m N$ (e.g., 10 million keys fit in a B-Tree of height 3–4!).

### 1.2 B-Tree of Order $m$ — Properties
1. Every node has **at most $m$ children** and **at most $m - 1$ keys**.
2. Every internal node (except root) has **at least $\lceil m/2 \rceil$ children** and **at least $\lceil m/2 \rceil - 1$ keys**.
3. The **root** has at least **2 children** (unless it is a leaf) and at least **1 key**.
4. A non-leaf node with $k$ keys has exactly **$k + 1$ children**.
5. **All leaf nodes appear at the exact same level** (perfectly height-balanced!).

### 1.3 B-Tree Operations ($O(\log_m n)$ Disk Accesses)
1. **Searching:** Starting at the root, scan/binary-search the node's sorted keys. If found, return; otherwise follow the child pointer between the two keys bracketing the target.
2. **Insertion (Always at a Leaf — Bottom-Up Growth):**
   - Locate the target leaf and insert the key in sorted order.
   - If the leaf overflows ($m$ keys), **split** it into two halves and **promote (push up) the median key** to the parent. Repeat splits upward if the parent overflows (splitting the root increases tree height by 1).
   - **Example (Order $m = 3$, max 2 keys/node):** Insert `10, 20, 30`:
     - Insert `10, 20` $\to$ `[10 | 20]`.
     - Insert `30` $\to$ `[10 | 20 | 30]` (overflow!) $\to$ promote median `20`:
       ```text
               [ 20 ]
              /      \
          [ 10 ]    [ 30 ]
       ```
3. **Deletion:**
   - **From Leaf:** Remove key. If node underflows ($< \lceil m/2 \rceil - 1$ keys), first try **Borrowing (Redistribution)** from an adjacent sibling with extra keys (rotating through the parent separator); if no sibling can spare a key, **Merge** the node, parent separator, and sibling into one node (propagating upward if parent underflows).
   - **From Internal Node:** Replace the key with its **inorder predecessor** (max in left subtree) or **inorder successor** (min in right subtree), then delete that key from the leaf.
4. **Applications:** Relational database indexes (MySQL, PostgreSQL, Oracle) and modern file systems (NTFS, ext4, HFS+, Btrfs).

---

## 2. B+ Trees

A **B+ Tree** is an optimized variant of the B-Tree designed for **both point lookups and fast sequential range queries**:
- **Internal Nodes (Index Set):** Store **keys and child pointers ONLY** (no data records $\implies$ higher branching factor, shorter tree!).
- **Leaf Nodes (Sequence Set):** Store **all keys + actual data pointers**, and are linked together as a **sequential linked list** for instant range scans (`WHERE id BETWEEN 100 AND 500`).

```text
  Internal (Routing only):             [ 20 ]
                                      /      \
  Leaves (Linked List):   [ 10 | 15 ] ---> [ 20 | 25 | 30 ] ---> NULL
```

### B+ Tree Operations
- **Search:** Always descends all the way to a **leaf node** (uniform search path length).
- **Insertion:** Insert in leaf. If leaf overflows, split leaf and **COPY UP** the first key of the right leaf to the parent (so the key remains in the leaf!). If an *internal* node overflows, split and **PUSH UP** the median key (just like a B-Tree).
- **Deletion:** Always delete from the **leaf**; borrow or merge siblings if underflow occurs, updating routing keys in internal nodes if needed.

### Comparison: B-Tree vs. B+ Tree

| Feature | B-Tree | B+ Tree |
| :--- | :--- | :--- |
| **Data Pointers Stored In** | Both internal and leaf nodes | **Leaf nodes only** |
| **Key Duplication** | No key appears twice | Routing keys are **copied** in internal nodes |
| **Leaf Linking** | Leaves are NOT linked | Leaves form a **linked list** |
| **Range Queries** | Slow (requires in-order traversal) | **Very Fast** (scan leaf linked list) |
| **Branching Factor** | Lower (data pointers take space) | **Higher** (internal nodes hold keys only) |

---

## 3. Hashing and Collision Resolution

### 3.1 Hash Tables & Hash Functions
A **Hash Table** maps a key $k$ directly to an array index (**bucket**) using a **Hash Function $h(k)$**, achieving **$O(1)$ average-case** Search, Insert, and Delete.
- **Load Factor ($\alpha$):** $\alpha = \frac{n}{m}$ (number of stored keys $n$ divided by table size $m$).

#### Four Common Hash Functions
1. **Division Method:** $h(k) = k \bmod m$. *(Choose $m$ as a **prime number** not close to a power of 2 to distribute keys uniformly.)*
2. **Multiplication Method:** $h(k) = \lfloor m \cdot ((k \cdot A) \bmod 1) \rfloor$, where $0 < A < 1$ (Knuth suggests $A \approx 0.6180339$).
3. **Mid-Square Method:** Square the key ($k^2$) and extract the **middle $r$ digits/bits** as the index (e.g., $k = 123 \implies k^2 = 15129 \implies$ middle digits `51`).
4. **Folding Method:** Partition key into equal-sized parts and sum them (ignoring carry): **Shift Folding** adds parts directly; **Boundary Folding** reverses alternate parts before adding.

### 3.2 Collisions & Collision Resolution Techniques
A **Collision** occurs when two distinct keys hash to the **same slot**: $h(k_1) = h(k_2)$ for $k_1 \ne k_2$.

#### 1. Separate Chaining (Open Hashing)
Each table slot points to a **linked list** of all keys hashing to that slot.
- *Pros:* Simple deletion, never fills up ($\alpha$ can exceed 1), no clustering.
- *Cons:* Extra pointer memory, poor cache locality. Average search: $O(1 + \alpha)$.

#### 2. Open Addressing (Closed Hashing — All Keys Stored Inside the Table, $\alpha \le 1$)
When slot $h(k)$ is occupied, probe a sequence of slots $h(k, i)$ for $i = 0, 1, 2, \dots, m - 1$:

| Technique | Probing Formula $h(k, i)$ | Clustering Problem |
| :--- | :--- | :--- |
| **Linear Probing** | $(h'(k) + i) \bmod m$ | **Primary Clustering** (long contiguous runs of occupied slots grow fast) |
| **Quadratic Probing** | $(h'(k) + c_1 i + c_2 i^2) \bmod m$ | Eliminates primary clustering; causes **Secondary Clustering** |
| **Double Hashing** | $(h_1(k) + i \cdot h_2(k)) \bmod m$ | **Eliminates both** (best open-addressing distribution; $h_2(k) \ne 0$ and coprime to $m$) |

---

#### Solved Problem: Probing Comparison

**Problem 1:** Insert keys **`72, 27, 36, 24, 63, 81`** into a hash table of size **$m = 10$** using $h_1(k) = k \bmod 10$ with **Linear Probing**.

*Solution:*
- `72 % 10 = 2` $\to$ Slot **`2`**
- `27 % 10 = 7` $\to$ Slot **`7`**
- `36 % 10 = 6` $\to$ Slot **`6`**
- `24 % 10 = 4` $\to$ Slot **`4`**
- `63 % 10 = 3` $\to$ Slot **`3`**
- `81 % 10 = 1` $\to$ Slot **`1`**
- Now insert **`102`** (`102 % 10 = 2`): Slot `2` occupied $\to$ `3` occupied $\to$ `4` occupied $\to$ placed at Slot **`5`**! *(Classic Primary Clustering across slots 1–7.)*

---

## 4. University Examination Questions

- **Short (2–4 Marks):** State B-Tree properties of order $m$; Differentiate B-Tree and B+ Tree; Define Load Factor and Collision; Explain Primary vs. Secondary Clustering; Why should $m$ be prime in Division hashing?
- **Long (6–10 Marks):** Construct a B-Tree of order 3 (or 5) for a given key sequence and demonstrate deletion; Explain B+ Tree insertion and range search; Explain the four Hash Functions and compare Separate Chaining, Linear Probing, Quadratic Probing, and Double Hashing with a worked numerical.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **B-Tree (Order $m$):** Balanced multi-way disk tree; keys/node $\in [\lceil m/2 \rceil - 1, m - 1]$; all leaves at **same level**. Insert splits leaf & **pushes median up**; Delete **borrows** or **merges**.
- **B+ Tree:** Internal nodes store **routing keys only**; **all data pointers in linked leaves** (fast range queries). Leaf split **copies** key up; internal split **pushes** key up.
- **Hashing:** $O(1)$ average lookup via $h(k)$. Functions: **Division** ($k \bmod m$), **Multiplication**, **Mid-Square**, **Folding**. Collisions resolved via **Separate Chaining** (linked lists) or **Open Addressing** (**Linear**, **Quadratic**, **Double Hashing**).

## 2. Important Definitions
- **B-Tree:** Self-balancing $m$-way search tree keeping all leaves at uniform depth to minimize disk I/O.
- **B+ Tree:** B-Tree variant storing all records in linked leaves and routing keys only in internal nodes.
- **Collision:** Two distinct keys mapping to the same hash table index.
- **Primary Clustering:** Growth of long contiguous occupied blocks in Linear Probing.

## 3. Important Formulas
- **B-Tree Min Keys (non-root):** $\lceil m/2 \rceil - 1$ | **Max Keys:** $m - 1$
- **Load Factor:** $\alpha = \frac{n}{m}$
- **Probing:** Linear $(h+i)\bmod m$; Quadratic $(h+c_1 i + c_2 i^2)\bmod m$; Double $(h_1 + i \cdot h_2)\bmod m$.

## 4. Important Diagrams
```text
Separate Chaining:  Slot[2] -> [72] -> [102] -> NULL
Open Addressing:    Slot[2]=72, Slot[3]=63, Slot[4]=24, Slot[5]=102 (probed linearly)
```

## 5. Comparison Tables
- **B-Tree vs. B+ Tree:** See Section 2.
- **Linear vs. Quadratic vs. Double Hashing:** See Section 3.2.

## 6. Important Technical Points
- In Open Addressing, **deletion** cannot just empty a slot (it would break probe chains)—mark deleted slots with a **`DELETED` tombstone**.
- In **Double Hashing**, $h_2(k)$ must **never evaluate to `0`** (commonly $h_2(k) = R - (k \bmod R)$ where $R < m$ is prime).

## 7. Frequently Confused Concepts
- **B-Tree Split vs. B+ Tree Leaf Split:** B-Tree **moves (pushes)** the median key up; B+ Tree leaf split **copies** the separator key up while keeping it in the leaf.
- **Open Hashing vs. Closed Hashing:** Open Hashing = **Separate Chaining** (stores outside table); Closed Hashing = **Open Addressing** (stores inside table).

## 8. Important University Examination Questions
- **Short:** B-Tree order-$m$ bounds; B vs B+ Tree; Load factor; Primary vs Secondary clustering.
- **Long:** B-Tree & B+ Tree construction/deletion; Hash functions & all 4 collision-resolution techniques with numericals.

## 9. One-Page Rapid Revision
- **B-Tree (order $m$):** Keys $\in [\lceil m/2 \rceil-1, m-1]$; same-level leaves; Insert = split & **push** median; Delete = borrow/merge.
- **B+ Tree:** Internal = routing keys only; Leaves = linked list of all data; Leaf split = **copy** up; ideal for **range queries**.
- **Hash Functions:** Division ($k \bmod m$, prime $m$), Multiplication, Mid-Square, Folding.
- **Collisions:** *Chaining* (lists, $\alpha$ unlimited) | *Linear* ($+i$, primary cluster) | *Quadratic* ($+i^2$, secondary cluster) | *Double Hashing* ($+i\cdot h_2$, best).
