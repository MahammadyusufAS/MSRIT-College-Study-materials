# Unit II: Stacks and Queues

> **Subject:** Data Structures and Applications using C (DSA with C)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Reema Thareja (*Data Structures using C*, 2nd Ed.)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./dsa-unit-1.md) | **Unit II (Current)** | [Unit III](https://www.google.com/search?q=./dsa-unit-3.md) | [Unit IV](https://www.google.com/search?q=./dsa-unit-4.md) | [Unit V](https://www.google.com/search?q=./dsa-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Dry-Run Focus |
| :--- | :--- | :--- |
| **1. Stacks** | Stack ADT (LIFO), Array Representation, `push`/`pop`/`peek`, Multiple Stacks | C array stack (`O(1)`); 2 stacks in 1 array |
| **2. Stack Applications** | Infix $\to$ Postfix conversion, Postfix Evaluation, Parenthesis Matching, Recursion | Step-by-step Infix-to-Postfix & Postfix evaluation dry runs |
| **3. Queues** | Queue ADT (FIFO), Array Representation, Linear Queue flaw, Circular Queue | Modulo wrap-around C implementation |
| **4. Deques & Priority Queues** | Input/Output-Restricted Deques, Ascending/Descending Priority Queues, Applications | Operations & comparison table |

---

## 1. Stacks

### 1.1 Introduction & Array Representation
A **Stack** is a linear data structure following the **LIFO (Last-In, First-Out)** principle: all insertions (**`push`**) and deletions (**`pop`**) occur at one end called **`top`**.
- **Empty Condition:** `top == -1`
- **Overflow Condition:** `top == MAX - 1`

```c
#include <stdio.h>
#define MAX 5

typedef struct {
    int data[MAX];
    int top;
} Stack;

void push(Stack *s, int val) {
    if (s->top == MAX - 1) { printf("Stack Overflow\n"); return; }
    s->data[++(s->top)] = val;
}

int pop(Stack *s) {
    if (s->top == -1) { printf("Stack Underflow\n"); return -1; }
    return s->data[(s->top)--];
}

int peek(const Stack *s) {
    return (s->top == -1) ? -1 : s->data[s->top];
}
```
- **Time Complexity:** `push`, `pop`, `peek`, `isEmpty`, `isFull` are all **$O(1)$**. **Space Complexity:** $O(\text{MAX})$.

### 1.2 Multiple Stacks in a Single Array
To maximize memory utilization when two stacks have varying sizes, place **Stack 1** starting at index `0` (growing right: `top1 = -1`) and **Stack 2** starting at index `MAX - 1` (growing left: `top2 = MAX`):

```text
  Index:   0     1     2     3     4     5     6     7
         +----+----+----+----+----+----+----+----+
         | 10 | 20 | -> |    |    | <- | 80 | 90 |
         +----+----+----+----+----+----+----+----+
               ^top1                   ^top2
```
- **Overflow Condition (Both Stacks):** **`top1 + 1 == top2`** (no wasted space until the entire array is full!).

### 1.3 Applications of Stacks
1. **Infix-to-Postfix Conversion:** Eliminates parentheses and precedence ambiguity for compilers.
   - **Precedence:** `^` (highest, right-to-left) $>$ `* / %` (left-to-right) $>$ `+ -` (lowest, left-to-right).
   - **Algorithm:** Operands go directly to output; `(` is pushed; `)` pops until `(`; an operator pops all operators on stack with **higher or equal** precedence (strictly higher for right-associative `^`), then pushes itself.
   - **Dry Run: `A + B * (C - D)`**
     - Read `A` $\to$ Out: `A`
     - Read `+` $\to$ Stack: `+`
     - Read `B` $\to$ Out: `AB`
     - Read `*` $\to$ `*` $>$ `+`, Stack: `+ *`
     - Read `(` $\to$ Stack: `+ * (`
     - Read `C` $\to$ Out: `ABC`
     - Read `-` $\to$ Stack: `+ * ( -`
     - Read `D` $\to$ Out: `ABCD`
     - Read `)` $\to$ Pop until `(` $\to$ Out: `ABCD-`, Stack: `+ *`
     - End $\to$ Pop all $\to$ **Postfix: `ABCD-*+`**
2. **Postfix Expression Evaluation ($O(n)$):**
   - Scan left to right: push numbers; on operator `op`, pop `op2` (first popped = right operand), pop `op1` (left operand), compute `op1 op op2`, and push result.
   - **Dry Run: `5 6 2 + * 12 4 / -`**
     - Push `5, 6, 2` $\to$ `+`: `6+2=8` (Stack: `5, 8`) $\to$ `*`: `5*8=40` (Stack: `40`)
     - Push `12, 4` $\to$ `/`: `12/4=3` (Stack: `40, 3`) $\to$ `-`: `40-3=` **`37`**.
3. **Other Applications:** Balanced parentheses checking, Function Call Stack & Recursion, Undo/Redo editors, Browser back history, Backtracking/DFS.

---

## 2. Queues

### 2.1 Introduction & Linear Array Queue
A **Queue** follows **FIFO (First-In, First-Out)**: insertions (**`enqueue`**) happen at **`rear`** and deletions (**`dequeue`**) happen at **`front`**.
- **Limitation of Simple Linear Queue:** After several `enqueue` and `dequeue` operations, `rear` reaches `MAX - 1` even when slots at indices `0..front-1` are empty (**False Overflow**).

### 2.2 Circular Queue (Solves False Overflow)
Connects the last index back to index `0` using **modulo arithmetic**:
- **Increment:** `rear = (rear + 1) % MAX`, `front = (front + 1) % MAX`.
- **Full Condition:** `(rear + 1) % MAX == front` (using 1 sentinel slot, or tracking `count == MAX`).
- **Empty Condition:** `front == -1`.

```c
#include <stdio.h>
#define MAX 5

typedef struct {
    int data[MAX];
    int front, rear;
} CircularQueue;

void enqueue(CircularQueue *q, int val) {
    if ((q->rear + 1) % MAX == q->front) { printf("Queue Full\n"); return; }
    if (q->front == -1) q->front = 0;
    q->rear = (q->rear + 1) % MAX;
    q->data[q->rear] = val;
}

int dequeue(CircularQueue *q) {
    if (q->front == -1) { printf("Queue Empty\n"); return -1; }
    int val = q->data[q->front];
    if (q->front == q->rear) q->front = q->rear = -1;  // Last element removed
    else q->front = (q->front + 1) % MAX;
    return val;
}
```
- **Time Complexity:** `enqueue` & `dequeue` are **$O(1)$**.

### 2.3 Basics of Deques & Priority Queues
1. **Deque (Double-Ended Queue):** Allows insertion and deletion at **both** `front` and `rear`.
   - **Input-Restricted Deque:** Insertion at one end only; deletion at both ends.
   - **Output-Restricted Deque:** Deletion at one end only; insertion at both ends.
2. **Priority Queue:** Every element carries a **priority**. Highest-priority element is dequeued first (FIFO breaks ties).
   - **Ascending Priority Queue:** Smallest key has highest priority (Min-Priority).
   - **Descending Priority Queue:** Largest key has highest priority (Max-Priority).
   - *Implementations:* Unsorted array ($O(1)$ insert, $O(n)$ delete-max), Sorted array ($O(n)$ insert, $O(1)$ delete), Binary Heap ($O(\log n)$ both).

### 2.4 Applications of Queues
- OS **CPU Round-Robin Scheduling** & **Print Spooling**
- **Breadth-First Search (BFS)** in graphs/trees
- Network packet buffers & keyboard input buffers

---

## 3. University Examination Questions

- **Short (2–4 Marks):** Stack vs. Queue; False overflow in linear queues; Overflow condition for 2 stacks in 1 array; Input- vs. Output-restricted Deque; Priority Queue types.
- **Long (6–10 Marks):** Implement Stack and Circular Queue in C with all operations; Convert an Infix expression to Postfix and evaluate a Postfix expression using a stack (show full trace); Explain Deques and Priority Queues with applications.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Stacks (LIFO):** Array with `top = -1`; `push`/`pop`/`peek` in $O(1)$. **2 Stacks in 1 array:** grow from `0` and `MAX-1`, full when `top1 + 1 == top2`. **Applications:** Infix $\to$ Postfix, Postfix eval, recursion, parenthesis matching.
- **Queues (FIFO):** `enqueue` at `rear`, `dequeue` at `front`. Linear queue suffers **false overflow**. **Circular Queue** wraps using `(idx + 1) % MAX`. **Deque:** insert/delete at both ends (input/output restricted). **Priority Queue:** dequeues by priority.

## 2. Important Definitions
- **Stack:** LIFO linear list accessed only at `top`.
- **Circular Queue:** Queue whose array indices wrap around modulo `MAX` to reuse freed front slots.
- **Deque:** Double-ended queue supporting operations at both ends.
- **Priority Queue:** Queue where each item has a priority governing its removal order.

## 3. Important Formulas & Conditions
- **2 Stacks Full:** `top1 + 1 == top2`
- **Circular Queue Wrap:** `rear = (rear + 1) % MAX` | **Full:** `(rear + 1) % MAX == front` | **Empty:** `front == -1`
- **Operator Precedence:** `^` (R-to-L) $>$ `* / %` (L-to-R) $>$ `+ -` (L-to-R)

## 4. Important Diagrams
```text
Circular Queue:  [0] -> [1] -> [2] -> [3] -> [4] -> wraps back to [0] via (% MAX)
```

## 5. Comparison Tables
| Feature | Stack | Linear Queue | Circular Queue |
| :--- | :--- | :--- | :--- |
| **Order** | LIFO | FIFO | FIFO |
| **Pointers** | `top` | `front`, `rear` | `front`, `rear` (mod `MAX`) |
| **Space Reuse** | Full reuse | False overflow | Full reuse |

## 6. Important Technical Points
- In Postfix evaluation, the **first popped** value is the **right operand (`op2`)**—crucial for `-` and `/`!
- Reset `front = rear = -1` when removing the **last** element from a Circular Queue.

## 7. Frequently Confused Concepts
- **Infix vs. Postfix vs. Prefix:** `A + B` (Infix), `A B +` (Postfix/RPN — no parentheses needed), `+ A B` (Prefix).
- **Queue vs. Deque:** Queue inserts at rear & deletes at front only; Deque allows operations at both ends.

## 8. Important University Examination Questions
- **Short:** LIFO vs FIFO; False overflow; 2-stack overflow; Deque types; Priority queue.
- **Long:** C code for Stack & Circular Queue; Infix-to-Postfix & Postfix evaluation dry runs.

## 9. One-Page Rapid Revision
- **Stack (LIFO, $O(1)$):** `top=-1`; `push(++top)`, `pop(top--)`. 2-stack full: `top1+1==top2`.
- **Infix$\to$Postfix:** Operands out; `^` $>$ `*/%` $>$ `+-`; pop $\ge$ prec. **Postfix Eval:** pop `op2`, pop `op1`, push `op1 op op2`.
- **Circular Queue (FIFO, $O(1)$):** Full `(rear+1)%MAX == front`; Empty `front == -1`; wrap `(idx+1)%MAX`.
- **Deque:** Input-restricted / Output-restricted. **Priority Queue:** Dequeue highest priority first.
