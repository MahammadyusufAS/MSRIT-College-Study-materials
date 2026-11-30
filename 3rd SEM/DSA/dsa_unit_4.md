# Unit IV: Trees

> **Subject:** Data Structures and Applications using C (DSA with C)  
> **Course:** B.Tech Computer Science and Engineering (AIML) — M. S. Ramaiah Institute of Technology (MSRIT)  
> **Primary Reference:** Reema Thareja (*Data Structures using C*, 2nd Ed.)  
> **Navigation:** [Unit I](https://www.google.com/search?q=./dsa-unit-1.md) | [Unit II](https://www.google.com/search?q=./dsa-unit-2.md) | [Unit III](https://www.google.com/search?q=./dsa-unit-3.md) | **Unit IV (Current)** | [Unit V](https://www.google.com/search?q=./dsa-unit-5.md)

---

## Syllabus Map & Study Guide

| Module | Syllabus Topics Covered | Coding & Dry-Run Focus |
| :--- | :--- | :--- |
| **1. Tree Basics & Types** | Terminology, General/Binary/Full/Complete/Skewed/Expression Trees | Array (`2i+1, 2i+2`) vs. Linked representation |
| **2. Binary Tree Traversals** | Inorder (LNR), Preorder (NLR), Postorder (LRN), Level-Order | Recursive C traversals & dry runs |
| **3. Binary Search Trees (BST)** | BST Property, Search, Insert, Min/Max, Delete (3 cases) | C code for Insert & 3-case Delete |
| **4. Threaded & AVL Trees** | Single/Double Threaded BT; AVL Balance Factor & LL/RR/LR/RL Rotations; Applications | Rotation diagrams & AVL insertion trace |

---

## 1. Introduction & Types of Trees

A **Tree** is a **non-linear, hierarchical** data structure consisting of **nodes** connected by **edges** (with $N$ nodes and $N - 1$ edges, no cycles).
- **Root:** Topmost node (no parent). **Leaf (External):** Node with 0 children. **Internal Node:** Node with $\ge 1$ child.
- **Depth:** Number of edges from root to node. **Height:** Longest path (edges) from node down to a leaf.

### Types of Binary Trees (At Most 2 Children per Node)
1. **Strict / Full Binary Tree:** Every node has either **0 or 2** children.
2. **Complete Binary Tree:** All levels are completely filled except possibly the last, which is filled **left-to-right** (ideal for array representation: left child $= 2i+1$, right child $= 2i+2$, parent $= \lfloor(i-1)/2\rfloor$).
3. **Perfect Binary Tree:** All internal nodes have 2 children and all leaves are at the same depth ($2^{h+1} - 1$ nodes).
4. **Skewed / Degenerate Tree:** Every node has only 1 child (degrades to a linked list, height $= n - 1$).
5. **Expression Tree:** Leaves hold operands; internal nodes hold operators (Inorder $\to$ Infix, Preorder $\to$ Prefix, Postorder $\to$ Postfix).

---

## 2. Traversing a Binary Tree

Consider this Binary Tree:
```text
          A
        /   \
       B     C
      / \     \
     D   E     F
```

| Traversal | Order Rule | Result on Tree Above | Primary Use |
| :--- | :--- | :--- | :--- |
| **Inorder** | **Left $\to$ Root $\to$ Right** (LNR) | `D B E A C F` | Produces **sorted order** on a BST |
| **Preorder** | **Root $\to$ Left $\to$ Right** (NLR) | `A B D E C F` | Copying/serializing a tree, Prefix expr |
| **Postorder** | **Left $\to$ Right $\to$ Root** (LRN) | `D E B F C A` | Deleting/freeing a tree, Postfix expr |
| **Level-Order** | Level by level (Queue / BFS) | `A B C D E F` | Shortest path / breadth exploration |

```c
typedef struct TNode {
    int data;
    struct TNode *left, *right;
} TNode;

void inorder(TNode *r)   { if (!r) return; inorder(r->left); printf("%d ", r->data); inorder(r->right); }
void preorder(TNode *r)  { if (!r) return; printf("%d ", r->data); preorder(r->left); preorder(r->right); }
void postorder(TNode *r) { if (!r) return; postorder(r->left); postorder(r->right); printf("%d ", r->data); }
```
- **Complexity:** Time **$O(n)$**, Space **$O(h)$** recursion stack ($O(\log n)$ balanced, $O(n)$ skewed).

---

## 3. Binary Search Trees (BST) & Operations

**BST Property:** For every node `x`, all keys in `x->left` are **strictly less** than `x->data`, and all keys in `x->right` are **strictly greater** than `x->data`.

### Operations on BST (Time: $O(h)$ — $O(\log n)$ average, $O(n)$ worst-case skewed)
1. **Search / Insert:** Compare key with root; descend left if smaller, right if larger.
2. **Deletion (Three Cases):**
   - **Case 1 (Leaf — 0 children):** Simply `free()` the node and return `NULL`.
   - **Case 2 (1 child):** Bypass the node by returning its single non-NULL child and `free()` the node.
   - **Case 3 (2 children):** Find the **Inorder Successor** (minimum node in right subtree, leftmost of `root->right`), copy its key into `root`, and recursively delete the successor from `root->right`.

```c
TNode *insertBST(TNode *root, int key) {
    if (!root) {
        TNode *n = (TNode *)malloc(sizeof(TNode));
        n->data = key; n->left = n->right = NULL;
        return n;
    }
    if (key < root->data)      root->left  = insertBST(root->left, key);
    else if (key > root->data) root->right = insertBST(root->right, key);
    return root;
}

TNode *findMin(TNode *root) {
    while (root && root->left) root = root->left;
    return root;
}

TNode *deleteBST(TNode *root, int key) {
    if (!root) return NULL;
    if (key < root->data)      root->left  = deleteBST(root->left, key);
    else if (key > root->data) root->right = deleteBST(root->right, key);
    else {
        if (!root->left)  { TNode *t = root->right; free(root); return t; } // Case 1 & 2
        if (!root->right) { TNode *t = root->left;  free(root); return t; } // Case 2
        TNode *succ = findMin(root->right);                                 // Case 3
        root->data = succ->data;
        root->right = deleteBST(root->right, succ->data);
    }
    return root;
}
```

---

## 4. Basics of Threaded Binary Trees & AVL Trees

### 4.1 Threaded Binary Trees
In any $n$-node binary tree, **$n + 1$ out of $2n$ child pointers are `NULL`** (wasted space). A **Threaded Binary Tree** replaces `NULL` pointers with **threads** pointing to the node's **inorder predecessor** (left thread) and/or **inorder successor** (right thread), distinguished from real child links via boolean flags (`lthread`, `rthread`).
- **Advantage:** Enables fast **non-recursive, stackless Inorder traversal** in **$O(1)$ auxiliary space**.

### 4.2 AVL Trees (Height-Balanced BST)
A standard BST can become skewed ($O(n)$ search). An **AVL Tree** (Adelson-Velsky & Landis) enforces a strict **Balance Factor (`BF`)** at every node:
$$\text{BF}(u) = \text{Height}(\text{Left Subtree}) - \text{Height}(\text{Right Subtree}) \in \{-1, 0, +1\}$$

When an insertion/deletion causes $|\text{BF}| = 2$, balance is restored via **four rotations** (guaranteeing **$O(\log n)$** height):

| Imbalance Case | Cause of Imbalance | Fix (Rotation) |
| :---: | :--- | :--- |
| **LL** | Inserted into Left subtree of Left child | **Single Right Rotation** |
| **RR** | Inserted into Right subtree of Right child | **Single Left Rotation** |
| **LR** | Inserted into Right subtree of Left child | **Left Rotation on child, then Right Rotation on root** |
| **RL** | Inserted into Left subtree of Right child | **Right Rotation on child, then Left Rotation on root** |

```text
  LL Case (Single Right Rotation):       RR Case (Single Left Rotation):
       z (BF=+2)            y               z (BF=-2)              y
      /                    / \               \                    / \
     y          ===>      x   z               y       ===>       z   x
    /                                          \
   x                                            x
```

### 4.3 Applications of Trees
- **Expression Trees** (compilers/calculators), **Hierarchical File Systems** (OS folders), **Database Indexing** (B/B+ trees), **Huffman Coding** (data compression), **DOM Trees** (HTML), **Decision Trees** (Machine Learning).

---

## 5. University Examination Questions

- **Short (2–4 Marks):** Full vs. Complete Binary Tree; Number of `NULL` links in an $n$-node binary tree ($n+1$); Why BST degrades to $O(n)$; Define AVL Balance Factor; Purpose of Threaded Binary Trees.
- **Long (6–10 Marks):** Write recursive C functions for Inorder, Preorder, and Postorder traversals and trace on a given tree; Construct a BST from a key sequence and explain all 3 cases of BST deletion with C code; Explain AVL rotations (LL, RR, LR, RL) and construct an AVL tree step-by-step.

---

# COMPLETE UNIT REVISION

## 1. Complete Concept Recap
- **Trees:** Non-linear hierarchical ($N$ nodes, $N-1$ edges). Types: Full (0/2 children), Complete (left-filled, array `2i+1, 2i+2`), Perfect, Skewed, Expression.
- **Traversals ($O(n)$):** Inorder (LNR — sorted on BST), Preorder (NLR), Postorder (LRN), Level-Order (BFS).
- **BST:** `Left < Root < Right`; Search/Insert/Delete in $O(h)$. 2-child deletion replaces with **Inorder Successor** (min of right subtree).
- **Threaded BT:** Replaces `n+1` `NULL` pointers with inorder predecessor/successor threads for $O(1)$-space traversal.
- **AVL Tree:** Self-balancing BST with $BF = h_L - h_R \in \{-1, 0, +1\}$; fixed by LL (R), RR (L), LR (L+R), RL (R+L) rotations $\implies$ guaranteed $O(\log n)$.

## 2. Important Definitions
- **BST:** Binary tree where every left-subtree key $<$ root $<$ every right-subtree key.
- **Balance Factor:** $h(\text{Left}) - h(\text{Right})$ of a node in an AVL tree.
- **Threaded Binary Tree:** Binary tree using `NULL` child pointers as threads to inorder predecessors/successors.

## 3. Important Formulas
- **Edges in $n$-node tree:** $n - 1$ | **`NULL` pointers in $n$-node binary tree:** $n + 1$
- **Array Binary Tree (0-indexed):** Left $= 2i+1$, Right $= 2i+2$, Parent $= \lfloor(i-1)/2\rfloor$
- **Max nodes at level $L$ (root=0):** $2^L$ | **Max nodes of height $h$:** $2^{h+1} - 1$

## 4. Important Diagrams
```text
BST Deletion (2 children): Replace node with findMin(node->right), then delete that min node.
```

## 5. Comparison Tables
| Feature | Standard BST | AVL Tree |
| :--- | :--- | :--- |
| **Worst-Case Search** | $O(n)$ (skewed) | **$O(\log n)$** (guaranteed) |
| **Insertion Overhead** | None | Rotations to maintain $|BF| \le 1$ |

## 6. Important Technical Points
- **Inorder traversal of a BST** always yields keys in **ascending sorted order**.
- A unique binary tree can be reconstructed from **Inorder + Preorder** or **Inorder + Postorder** (NOT Preorder + Postorder alone).

## 7. Frequently Confused Concepts
- **Full vs. Complete Binary Tree:** Full = every node has 0 or 2 children; Complete = all levels full except possibly the last, filled left-to-right.
- **Height vs. Depth:** Depth counts edges **down from the root**; Height counts edges **up from the deepest leaf**.

## 8. Important University Examination Questions
- **Short:** Full vs Complete; $n+1$ NULL links; BST property; Balance Factor; Threaded BT.
- **Long:** Traversals in C; BST Insert & 3-case Delete; AVL tree construction & 4 rotations.

## 9. One-Page Rapid Revision
- **Traversals ($O(n)$):** Inorder (LNR, sorted BST), Preorder (NLR), Postorder (LRN).
- **BST ($O(h)$):** `Left < Root < Right`; Delete 2-child $\to$ **Inorder Successor** (`min(right)`).
- **Threaded BT:** `n+1` `NULL`s $\to$ inorder threads $\to$ stackless $O(1)$-space traversal.
- **AVL ($O(\log n)$):** $BF = h_L - h_R \in \{-1,0,+1\}$; **LL** $\to$ Right, **RR** $\to$ Left, **LR** $\to$ Left+Right, **RL** $\to$ Right+Left.
