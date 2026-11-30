# Unit III: Linked Lists

> **Subject:** Data Structures and Applications using C (DSA with C)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Reema Thareja (*Data Structures using C*, 2nd Ed.)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./dsa-unit-1.md) | [Unit II](https://www.google.com/search?q=./dsa-unit-2.md) | **Unit III (Current)** | [Unit IV](https://www.google.com/search?q=./dsa-unit-4.md) | [Unit V](https://www.google.com/search?q=./dsa-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Diagram Focus |
| :--- | :--- | :--- |
| **1. Structures & Self-Ref** | Structures & Functions, Self-Referential Structures, Linked List Intro | `struct Node` definition & Array vs. Linked List |
| **2. Singly & Circular LL** | Singly Linked Lists (SLL), Circular Linked Lists (CLL) | Insert/Delete/Traverse in C; `last` pointer trick |
| **3. Doubly & Circular DLL** | Doubly Linked Lists (DLL), Circular Doubly Linked Lists (CDLL) | 4-pointer rewiring diagrams |
| **4. Linked Stack & Queue** | Linked Representation of Stack & Queue | Dynamic `O(1)` Push/Pop and Enqueue/Dequeue in C |

---

## 1. Structures, Functions & Self-Referential Structures

- **Passing Structures to Functions:** Passing by value copies the entire struct (slow for large structs); passing a **pointer** (`struct Student *s`) is $O(1)$ and uses the **arrow operator (`s->roll`)** to access members.
- **Self-Referential Structure:** A structure containing at least one **pointer to its own structure type**, enabling dynamic chaining of nodes:
```c
typedef struct Node {
    int data;
    struct Node *next;   // Pointer to another struct Node
} Node;
```

### Array vs. Linked List

| Feature | Array | Linked List |
| :--- | :--- | :--- |
| **Memory Allocation** | Contiguous (fixed/static) | Non-contiguous (dynamic via `malloc`) |
| **Random Access (`i`-th)** | **$O(1)$** | $O(n)$ (sequential traversal) |
| **Insert / Delete at Front** | $O(n)$ (shifting required) | **$O(1)$** (pointer update only) |
| **Memory Overhead** | None | Extra memory for `next` (and `prev`) pointer(s) |

---

## 2. Singly Linked List (SLL)

Each node holds `data` and a `next` pointer; the last node's `next` is **`NULL`**.

```text
  head --> [ 10 | * ] --> [ 20 | * ] --> [ 30 | NULL ]
```

```c
#include <stdio.h>
#include <stdlib.h>

typedef struct Node {
    int data;
    struct Node *next;
} Node;

Node *insertFront(Node *head, int val) {
    Node *n = (Node *)malloc(sizeof(Node));
    n->data = val;
    n->next = head;
    return n;                      // New head — O(1)
}

Node *deleteFront(Node *head) {
    if (head == NULL) return NULL;
    Node *temp = head;
    head = head->next;
    free(temp);                    // Free removed node — O(1)
    return head;
}

void display(Node *head) {
    for (Node *cur = head; cur != NULL; cur = cur->next)
        printf("%d -> ", cur->data);
    printf("NULL\n");
}
```
- **Complexities (SLL with `head` only):** Insert/Delete Front = **$O(1)$**; Insert/Delete End or Search = **$O(n)$**.

---

## 3. Circular Linked List (CLL)

The last node's `next` points back to **`head`** instead of `NULL`.
```text
  +--------------------------------------+
  v                                      |
  [ 10 | * ] --> [ 20 | * ] --> [ 30 | * ]  <-- last
```
- **Best Practice:** Maintain a pointer to **`last`** (tail). Then `head` is simply `last->next`, giving **$O(1)$ insertion at both front and end**!
- **Traversal:** Use a **`do { ... } while (cur != head);`** loop so you stop after one full circle without an infinite loop.

---

## 4. Doubly Linked List (DLL) & Circular Doubly Linked List (CDLL)

### 4.1 Doubly Linked List (DLL)
Each node has **`prev`**, **`data`**, and **`next`**, enabling **bidirectional traversal** and **$O(1)$ deletion** of a known node `p` without needing a predecessor pointer:

```text
  NULL <-- [ NULL | 10 | * ] <==> [ * | 20 | * ] <==> [ * | 30 | NULL ]
             ^head
```

```c
typedef struct DNode {
    int data;
    struct DNode *prev, *next;
} DNode;

DNode *insertFrontDLL(DNode *head, int val) {
    DNode *n = (DNode *)malloc(sizeof(DNode));
    n->data = val;
    n->prev = NULL;
    n->next = head;
    if (head != NULL) head->prev = n;
    return n;
}
```

### 4.2 Circular Doubly Linked List (CDLL)
Combines DLL and CLL: `head->prev = tail` and `tail->next = head` (no `NULL` pointers anywhere!). Supports **$O(1)$ insertion and deletion at both front and rear** with just a `head` pointer (since `tail = head->prev`).

---

## 5. Linked Representation of Stack & Queue

### 5.1 Linked Stack (`top` = `head` of SLL)
- **`push(val)`:** Insert at front of SLL (**$O(1)$**).
- **`pop()`:** Delete from front of SLL (**$O(1)$**).
- *Advantage over Array Stack:* **No fixed capacity overflow** (limited only by system heap).

### 5.2 Linked Queue (`front` and `rear` pointers)
- **`enqueue(val)`:** Insert new node at `rear->next` and advance `rear` (**$O(1)$**).
- **`dequeue()`:** Remove node at `front` and advance `front`; if `front == NULL`, also set `rear = NULL` (**$O(1)$**).

```c
typedef struct { Node *front, *rear; } LinkedQueue;

void enqueue(LinkedQueue *q, int val) {
    Node *n = (Node *)malloc(sizeof(Node));
    n->data = val; n->next = NULL;
    if (q->rear == NULL) { q->front = q->rear = n; return; }
    q->rear->next = n;
    q->rear = n;
}

int dequeue(LinkedQueue *q) {
    if (q->front == NULL) return -1;
    Node *temp = q->front;
    int val = temp->data;
    q->front = q->front->next;
    if (q->front == NULL) q->rear = NULL;  // Queue became empty!
    free(temp);
    return val;
}
```

---

## 6. University Examination Questions

- **Short (2–4 Marks):** Define self-referential structure; Compare Array vs. Linked List; Why maintain `last` pointer in CLL?; Compare SLL vs. DLL.
- **Long (6–10 Marks):** Write C functions for SLL insertion/deletion at beginning, end, and given position; Implement DLL insertion/deletion with pointer diagrams; Implement Linked Stack and Linked Queue in C.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Self-Referential Struct:** Contains a pointer to its own type (`struct Node *next`).
- **SLL:** One-way `next` links ending in `NULL`. **CLL:** Last node links to `head` (`last` pointer gives $O(1)$ front/rear insert). **DLL:** `prev` + `next` pointers (bidirectional, $O(1)$ delete given node). **CDLL:** `head->prev = tail`, `tail->next = head`.
- **Linked Stack:** `push`/`pop` at `head` ($O(1)$). **Linked Queue:** `enqueue` at `rear`, `dequeue` at `front` ($O(1)$).

## 2. Important Definitions
- **Self-Referential Structure:** A struct containing a pointer member referencing the same struct type.
- **Circular Linked List:** Linked list where the last node points back to the first node.
- **Doubly Linked List:** Linked list where every node stores links to both its predecessor (`prev`) and successor (`next`).

## 3. Important Complexities
| Operation | SLL (`head`) | CLL (`last`) | DLL (`head`) | Linked Stack / Queue |
| :--- | :---: | :---: | :---: | :---: |
| **Insert Front** | $O(1)$ | $O(1)$ | $O(1)$ | Push: $O(1)$ |
| **Insert End** | $O(n)$ | **$O(1)$** | $O(n)$ | Enqueue: **$O(1)$** |
| **Delete Front** | $O(1)$ | $O(1)$ | $O(1)$ | Pop / Dequeue: **$O(1)$** |
| **Search** | $O(n)$ | $O(n)$ | $O(n)$ | $O(n)$ |

## 4. Important Diagrams
```text
SLL:  head -> [d|*] -> [d|NULL]
DLL:  NULL <- [prev|d|next] <=> [prev|d|next] -> NULL
```

## 5. Comparison Tables
- **Array vs. Linked List:** See Section 1.

## 6. Important Technical Points
- Always check `head == NULL` (empty list) and **single-node list** edge cases before dereferencing `->next`.
- In Linked Queue `dequeue()`, always set `rear = NULL` if `front` becomes `NULL`.
- Always `free()` deleted nodes to prevent memory leaks.

## 7. Frequently Confused Concepts
- **Dot (`.`) vs. Arrow (`->`):** Use `.` for a struct variable (`s.data`); use `->` for a struct pointer (`p->data`).
- **Linked Stack vs. Linked Queue:** Stack uses 1 pointer (`top`); Queue uses 2 pointers (`front`, `rear`).

## 8. Important University Examination Questions
- **Short:** Self-referential struct; Array vs. LL; CLL `last` pointer; SLL vs. DLL.
- **Long:** SLL/DLL/CLL C implementations; Linked Stack & Linked Queue in C.

## 9. One-Page Rapid Revision
- **Self-Ref:** `struct Node { int data; struct Node *next; };`
- **SLL:** `O(1)` front, `O(n)` end. **CLL (`last`):** `O(1)` both ends, traverse via `do-while`.
- **DLL:** `prev` + `next` (update 4 links on middle insert). **CDLL:** `head->prev = tail`, `tail->next = head`.
- **Linked Stack:** `top` = `head` ($O(1)$ push/pop). **Linked Queue:** `front` (dequeue), `rear` (enqueue) ($O(1)$).
