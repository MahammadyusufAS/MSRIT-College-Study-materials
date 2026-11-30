# Unit I: Basics of Data Structures, Pointers, Arrays & Dynamic Memory Allocation

> **Subject:** Data Structures and Applications using C (DSA with C)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Reema Thareja (*Data Structures using C*, 2nd Ed.) & Kernighan & Ritchie (*The C Programming Language*, Ch. 5)  
> **Navigation:** **Unit I (Current)** | [Unit II](https://www.google.com/search?q=./dsa-unit-2.md) | [Unit III](https://www.google.com/search?q=./dsa-unit-3.md) | [Unit IV](https://www.google.com/search?q=./dsa-unit-4.md) | [Unit V](https://www.google.com/search?q=./dsa-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Exam Focus |
| :--- | :--- | :--- |
| **1. Pointers & Arrays** | Pointer basics, Pointer arithmetic, Array–Pointer equivalence, Arrays of Pointers, Pointers to Functions/Arrays | Tracing `*(a + i)`, `p++`, and memory addresses |
| **2. Dynamic Memory Allocation** | Heap vs. Stack, `malloc()`, `calloc()`, `free()`, `realloc()` | Writing leak-free C code; `malloc` vs. `calloc` comparison |
| **3. Intro to Data Structures** | Definition, ADT, Classification (Primitive/Non-Primitive, Linear/Non-Linear), Core Operations | Classification tree & Big-O complexity basics |

---

## 1. Pointers and Arrays in C (K&R Ch. 5)

### 1.1 Pointer Fundamentals
A **pointer** is a variable that stores the **memory address** of another variable rather than a direct value.
- **`&` (Address-of Operator):** Returns the memory address of a variable.
- **`*` (Dereference / Indirection Operator):** Accesses the value stored at the address held by a pointer.

```text
  Variable x (at address 0x1004)          Pointer p (at address 0x2000)
  +--------+                              +----------+
  |   42   |  <-------------------------- |  0x1004  |   int *p = &x;
  +--------+                              +----------+   *p == 42
```

### 1.2 Pointer Arithmetic & Array Equivalence
In C, an **array name** decays into a **constant pointer to its first element** (`arr == &arr[0]`).
- **Scaled Pointer Arithmetic:** Adding `1` to pointer `p` advances it by **`sizeof(*p)` bytes** (e.g., `+4` bytes for `int *`, `+8` bytes for `double *`), **not** 1 byte.
- **Equivalence Rule:** For any array `a` and index `i`:
  `a[i]` $\equiv$ `*(a + i)` $\equiv$ `*(p + i)` $\equiv$ `p[i]` (where `p = a`).
- **Key Difference:** A pointer variable `p` can be reassigned (`p++`), whereas an array name `a` is a **non-modifiable lvalue** (`a++` is a compile-time error).

#### Pointer to an Array vs. Array of Pointers
- **Array of Pointers:** `int *arr[5];` — an array containing 5 `int *` pointers (commonly used for jagged 2D arrays or strings like `char *names[]`).
- **Pointer to an Array:** `int (*ptr)[5];` — a single pointer pointing to an entire array of 5 integers (used when passing 2D arrays to functions).

```c
#include <stdio.h>

void printArray(int *p, int n) {
    for (int i = 0; i < n; i++) {
        printf("%d ", *(p + i));   // Equivalent to p[i]
    }
    printf("\n");
}

int main(void) {
    int a[4] = {10, 20, 30, 40};
    int *ptr = a;                  // ptr points to a[0]
    printf("a[2] = %d, *(ptr+2) = %d\n", a[2], *(ptr + 2));
    printArray(a, 4);              // Passes base address (&a[0]) in O(1)
    return 0;
}
```
**Expected Output:**
```text
a[2] = 30, *(ptr+2) = 30
10 20 30 40
```

---

## 2. Dynamic Memory Allocation (`<stdlib.h>`)

Static arrays (`int a[100];`) are allocated on the **Stack** with a fixed size known at compile time—leading to wasted memory if too large, or overflow if too small. **Dynamic Memory Allocation (DMA)** allocates exact memory at **runtime** from the **Heap** and lets the program resize or release it manually.

```text
  +---------------------------+  High Address
  |   Stack (local vars, fn)  |  Grows Downward  (Auto-managed)
  |             v             |
  |        (Free Space)       |
  |             ^             |
  |   Heap  (malloc/calloc)   |  Grows Upward    (Manual free())
  +---------------------------+
  |   Static / Global Data    |
  |   Program Code (Text)     |  Low Address
  +---------------------------+
```

### 2.1 `malloc()` — Allocate a Single Block
- **Prototype:** `void *malloc(size_t size);`
- **Behavior:** Allocates a single contiguous block of `size` bytes on the heap and returns a `void *` pointer to the first byte (or `NULL` if allocation fails).
- **Initial Contents:** **Uninitialized (garbage values)**.

### 2.2 `calloc()` — Allocate Multiple Blocks (Zero-Initialized)
- **Prototype:** `void *calloc(size_t num, size_t size);`
- **Behavior:** Allocates contiguous memory for an array of `num` elements, each of `size` bytes (total `num * size` bytes).
- **Initial Contents:** **Initialized to all zeros (`0`)**.

### 2.3 `free()` — Release Allocated Memory
- **Prototype:** `void free(void *ptr);`
- **Behavior:** Returns the heap block pointed to by `ptr` back to the OS.
- **Best Practice:** Always set **`ptr = NULL;`** immediately after `free(ptr);` to prevent a **Dangling Pointer** (a pointer still pointing to freed memory). Forgetting `free()` causes a **Memory Leak**.

### 2.4 `realloc()` — Alter the Size of an Allocated Block
- **Prototype:** `void *realloc(void *ptr, size_t new_size);`
- **Behavior:** Resizes an existing heap block (expanding or shrinking) while **preserving existing data** up to `min(old_size, new_size)`. If the block cannot expand in place, `realloc()` allocates a new block, copies data, and frees the old block automatically.
- **Safety Rule:** Assign the return value to a **temporary pointer** first (`int *tmp = realloc(p, ...);`) so you don't lose the original pointer `p` if `realloc()` returns `NULL`.

### Comparison: `malloc()` vs. `calloc()` vs. `realloc()`

| Function | Arguments | Initialization | Primary Use Case |
| :--- | :--- | :--- | :--- |
| **`malloc(size)`** | 1 (total bytes) | **Garbage** (uninitialized) | Fast allocation when immediately overwriting data |
| **`calloc(n, size)`** | 2 (count, element size) | **Zero (`0`)** | Arrays/structs needing clean zero defaults |
| **`realloc(ptr, new_size)`** | 2 (existing ptr, new bytes) | Old data preserved; new bytes garbage | Growing/shrinking dynamic arrays |

### Complete C Example: `malloc`, `calloc`, `realloc` & `free`

```c
#include <stdio.h>
#include <stdlib.h>

int main(void) {
    int n = 3;
    int *arr = (int *)calloc(n, sizeof(int));   // Allocates 3 ints initialized to 0
    if (arr == NULL) return 1;

    for (int i = 0; i < n; i++) arr[i] = (i + 1) * 10;

    // Resize from 3 ints to 5 ints safely
    int *tmp = (int *)realloc(arr, 5 * sizeof(int));
    if (tmp == NULL) {
        free(arr);
        return 1;
    }
    arr = tmp;
    arr[3] = 40;
    arr[4] = 50;

    for (int i = 0; i < 5; i++) printf("%d ", arr[i]);
    printf("\n");

    free(arr);      // Release heap memory
    arr = NULL;     // Prevent dangling pointer
    return 0;
}
```
**Expected Output:** `10 20 30 40 50`

---

## 3. Introduction to Data Structures

### 3.1 Definition & Abstract Data Type (ADT)
- **Data Structure:** A systematic way of organizing, storing, and managing data in memory so that operations (search, insert, delete, update) can be performed efficiently.
- **Abstract Data Type (ADT):** A mathematical model defining **what** operations are supported on data without specifying **how** they are implemented in memory (e.g., a *Stack ADT* defines `push`/`pop`/`peek`, which can be implemented using either an Array or a Linked List).

### 3.2 Classification of Data Structures

```mermaid
flowchart TD
    DS["Data Structures"] --> PR["Primitive<br/>(int, float, char, pointer)"]
    DS --> NP["Non-Primitive"]
    NP --> LIN["Linear<br/>(Sequential Order)"]
    NP --> NLIN["Non-Linear<br/>(Hierarchical / Network)"]
    LIN --> ARR["Arrays (Static)"]
    LIN --> LL["Linked Lists (Dynamic)"]
    LIN --> STK["Stacks (LIFO)"]
    LIN --> QUE["Queues (FIFO)"]
    NLIN --> TR["Trees (Hierarchical)"]
    NLIN --> GR["Graphs (Network)"]
```

- **Static vs. Dynamic:** Static structures (fixed arrays) have fixed memory size at compile time; Dynamic structures (linked lists, trees) grow/shrink at runtime via DMA.

### 3.3 Core Operations on Data Structures
1. **Traversing:** Visiting every element exactly once (e.g., printing all nodes).
2. **Searching:** Finding the location of an element matching a given key.
3. **Inserting:** Adding a new element to the structure.
4. **Deleting:** Removing an existing element from the structure.
5. **Sorting:** Arranging elements in a logical order (ascending/descending).
6. **Merging:** Combining two sorted structures into a single sorted structure.

---

## 4. Common Mistakes & University Examination Questions

### Common Mistakes
1. Forgetting to multiply by `sizeof(type)` in `malloc(n * sizeof(int))`.
2. Using `ptr = realloc(ptr, ...)` directly—causes a memory leak if `realloc` fails and returns `NULL`.
3. Accessing memory after `free(ptr)` (**dangling pointer**) or calling `free()` twice (**double free**).

### Examination Questions
- **Short (2–4 Marks):** Explain pointer arithmetic with an example; Differentiate `malloc()` and `calloc()`; Define memory leak and dangling pointer; Define ADT; Differentiate Linear vs. Non-Linear data structures.
- **Long (6–10 Marks):** Explain the relationship between pointers and 1D/2D arrays in C with code; Explain all four DMA functions (`malloc`, `calloc`, `realloc`, `free`) with syntax, memory diagrams, and a complete C program; Classify data structures and explain all six fundamental operations.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Pointers & Arrays:** `a[i] == *(a + i)`; pointer arithmetic scales by `sizeof(*p)`; array name is a constant pointer (`a++` invalid).
- **DMA (`<stdlib.h>`):** Allocates on **Heap** at runtime: `malloc(bytes)` (1 block, garbage), `calloc(n, size)` ($n$ blocks, zeroed), `realloc(ptr, new_bytes)` (resizes preserving old data), `free(ptr)` (releases memory; set `ptr = NULL`).
- **Data Structures:** Primitive (`int, char, float, pointer`) vs. Non-Primitive (Linear: Array, Linked List, Stack, Queue; Non-Linear: Tree, Graph). Operations: Traverse, Search, Insert, Delete, Sort, Merge.

## 2. Important Definitions
- **Pointer:** Variable storing the memory address of another variable.
- **Memory Leak:** Dynamically allocated heap memory that is no longer referenced and was never freed.
- **Dangling Pointer:** Pointer referencing a memory location that has already been freed.
- **ADT:** Logical specification of data and operations independent of implementation.

## 3. Important Syntax & Formulas
- `p + k` $\implies$ `address(p) + k * sizeof(*p)`
- `int *p = (int *)malloc(n * sizeof(int));`
- `int *p = (int *)calloc(n, sizeof(int));`
- `int *tmp = (int *)realloc(p, m * sizeof(int));`
- `free(p); p = NULL;`

## 4. Important Diagrams
```text
Memory Layout:  [Code] -> [Global/Static] -> [Heap (malloc/calloc) ^] ... [v Stack (local vars)]
```

## 5. Comparison Tables
- **`malloc` vs. `calloc`:** `malloc(size)` takes 1 arg & leaves garbage; `calloc(n, size)` takes 2 args & zero-initializes.
- **Linear vs. Non-Linear:** Linear = elements arranged sequentially (1-to-1); Non-Linear = hierarchical/networked (1-to-many / many-to-many).

## 6. Important Technical Points
- Always check `if (ptr == NULL)` after `malloc`/`calloc`/`realloc`.
- `free(NULL)` is guaranteed safe (no-op) in C.
- `sizeof(arr)` returns total array bytes, while `sizeof(ptr)` returns pointer size (4 or 8 bytes).

## 7. Frequently Confused Concepts
- **`int *a[5]` vs. `int (*a)[5]`:** `int *a[5]` is an **array of 5 pointers**; `int (*a)[5]` is a **single pointer to an array of 5 ints**.
- **Stack vs. Heap:** Stack is fast, fixed-scope, auto-freed; Heap is larger, flexible-lifetime, manually freed.

## 8. Important University Examination Questions
- **Short:** Pointer scaling; `malloc` vs `calloc`; Memory leak vs Dangling pointer; ADT; Linear vs Non-Linear.
- **Long:** Pointers & arrays; Complete DMA program (`malloc/calloc/realloc/free`); Classification & operations of Data Structures.

## 9. One-Page Rapid Revision
- **Pointers:** `&` addr, `*` value; `a[i] == *(a+i)`; `p+1` adds `sizeof(*p)`.
- **DMA (`<stdlib.h>`):** `malloc(sz)` (garbage) | `calloc(n, sz)` (zeroed) | `realloc(p, new_sz)` (use `tmp`!) | `free(p); p = NULL;`.
- **DS Classification:** Primitive vs. Non-Primitive $\to$ Linear (Array, LL, Stack, Queue) & Non-Linear (Tree, Graph).
- **6 Operations:** Traverse, Search, Insert, Delete, Sort, Merge.
