(ns sclj.core
  "Scheme built-in functions and utilities for Clojure.

  Designed with zero `clojure.core` symbol conflicts so it can be used via
  `(:require [sclj.core :as s])` or `(:require [sclj.core :refer :all])`.")

;; ---------------------------------------------------------------------------
;; Arithmetic & Numbers
;; ---------------------------------------------------------------------------

(defn add1
  "Returns `n` plus 1."
  [n]
  (inc n))

(defn sub1
  "Returns `n` minus 1."
  [n]
  (dec n))

(defn expt
  "Returns `base` raised to the power `exp`.
  Uses exact arithmetic for non-negative integer exponents with exact bases,
  falling back to floating-point `Math/pow` otherwise."
  [base exp]
  (cond
    (and (integer? exp) (not (neg? exp)) (not (float? base)) (not (double? base)))
    (loop [b base
           e exp
           acc 1]
      (cond
        (zero? e) acc
        (even? e) (recur (*' b b) (quot e 2) acc)
        :else (recur (*' b b) (quot e 2) (*' acc b))))

    (and (integer? exp) (neg? exp) (not (float? base)) (not (double? base)))
    (/ 1 (expt base (- exp)))

    :else
    (Math/pow (double base) (double exp))))

(defn quotient
  "Returns the integer quotient of `n` divided by `d`, truncated toward zero."
  [n d]
  (quot n d))

(defn remainder
  "Returns the remainder of dividing `n` by `d` (sign matches `n`)."
  [n d]
  (rem n d))

(defn modulo
  "Returns the modulus of `n` and `d` (sign matches `d`)."
  [n d]
  (mod n d))

(defn- gcd-2 [a b]
  (loop [x (abs a)
         y (abs b)]
    (if (zero? y)
      x
      (recur y (rem x y)))))

(defn gcd
  "Returns the greatest common divisor of its integer arguments.
  Returns 0 when called with no arguments."
  ([] 0)
  ([a] (abs a))
  ([a b] (gcd-2 a b))
  ([a b & more] (reduce gcd-2 (gcd-2 a b) more)))

(defn- lcm-2 [a b]
  (if (or (zero? a) (zero? b))
    0
    (abs (*' (quot a (gcd-2 a b)) b))))

(defn lcm
  "Returns the least common multiple of its integer arguments.
  Returns 1 when called with no arguments."
  ([] 1)
  ([a] (abs a))
  ([a b] (lcm-2 a b))
  ([a b & more] (reduce lcm-2 (lcm-2 a b) more)))

(defn exact->inexact
  "Converts a number `n` to an inexact floating-point double."
  [n]
  (double n))

(defn inexact->exact
  "Converts a number `n` to an exact integer or rational."
  [n]
  (let [r (rationalize n)]
    (if (and (ratio? r) (= 1 (denominator r)))
      (numerator r)
      r)))

(defn number->string
  "Converts number `n` to a string, optionally in base `radix` (2-36, integers only)."
  ([n] (str n))
  ([n radix]
   (when-not (integer? n)
     (throw (ex-info "Radix conversion requires an integer" {:n n :radix radix})))
   (if (instance? clojure.lang.BigInt n)
     (.toString (biginteger n) (int radix))
     (Long/toString (long n) (int radix)))))

(defn string->number
  "Parses string `s` as a number, optionally in base `radix` (2-36).
  Returns `nil` if `s` cannot be parsed as a valid number."
  ([s]
   (when (string? s)
     (let [s (.trim ^String s)]
       (when (seq s)
         (or (try (Long/parseLong s) (catch NumberFormatException _ nil))
             (try (BigInteger. s) (catch NumberFormatException _ nil))
             (try (Double/parseDouble s) (catch NumberFormatException _ nil)))))))
  ([s radix]
   (when (string? s)
     (let [s (.trim ^String s)]
       (when (seq s)
         (or (try (Long/parseLong s (int radix)) (catch NumberFormatException _ nil))
             (try (BigInteger. s (int radix)) (catch NumberFormatException _ nil))))))))

;; ---------------------------------------------------------------------------
;; Pairs, Lists & Predicates
;; ---------------------------------------------------------------------------

(defn null?
  "Returns true if `x` is empty (`nil`, `()`, `[]`, etc.)."
  [x]
  (or (nil? x)
      (and (sequential? x) (empty? x))))

(defn pair?
  "Returns true if `x` is a non-empty sequential collection."
  [x]
  (boolean (and (sequential? x) (seq x))))

(defn atom?
  "Returns true if `x` is an atom (neither a pair nor null), per The Little Schemer."
  [x]
  (and (not (pair? x)) (not (null? x))))

(defn car
  "Returns the first element of pair/list `x`."
  [x]
  (first x))

(defn cdr
  "Returns the rest of pair/list `x`."
  [x]
  (rest x))

(defn caar   [x] (car (car x)))
(defn cadr   [x] (car (cdr x)))
(defn cdar   [x] (cdr (car x)))
(defn cddr   [x] (cdr (cdr x)))

(defn caaar  [x] (car (car (car x))))
(defn caadr  [x] (car (car (cdr x))))
(defn cadar  [x] (car (cdr (car x))))
(defn caddr  [x] (car (cdr (cdr x))))
(defn cdaar  [x] (cdr (car (car x))))
(defn cdadr  [x] (cdr (car (cdr x))))
(defn cddar  [x] (cdr (cdr (car x))))
(defn cdddr  [x] (cdr (cdr (cdr x))))
(defn cadddr [x] (car (cdr (cdr (cdr x)))))

(defn append
  "Concatenates zero or more lists/sequences into a single sequence."
  ([] '())
  ([xs] (apply list xs))
  ([xs & more] (apply concat xs more)))

(defn length
  "Returns the number of elements in `xs`."
  [xs]
  (count xs))

(defn list-ref
  "Returns the `k`th element of `lst` (0-indexed)."
  [lst k]
  (nth lst k))

(defn list-tail
  "Returns the sublist of `lst` obtained by omitting the first `k` elements."
  [lst k]
  (drop k lst))

(defn make-list
  "Returns a list of `k` elements, each initialized to `fill` (default `nil`)."
  ([k] (make-list k nil))
  ([k fill] (apply list (repeat k fill))))

(defn iota
  "Returns a list of `n` numbers starting at `start` (default 0), incrementing by `step` (default 1)."
  ([n] (iota n 0 1))
  ([n start] (iota n start 1))
  ([n start step]
   (if (<= n 0)
     '()
     (take n (iterate #(+ % step) start)))))

(defn build-list
  "Returns a list of `n` elements by applying `proc` to `0, 1, ..., (- n 1)`."
  [n proc]
  (map proc (range n)))

;; ---------------------------------------------------------------------------
;; Equality & Search
;; ---------------------------------------------------------------------------

(defn eq?
  "Returns true if `x` and `y` are the exact same object (`identical?`).
  Note: unlike Scheme, Clojure symbols are not interned; use `eqv?` or `equal?`
  for value equality of symbols."
  [x y]
  (identical? x y))

(defn eqv?
  "Returns true if `x` and `y` are operationally equivalent:
  identical objects, equal primitives/symbols/keywords, or numbers with both
  equal value and matching exactness."
  [x y]
  (cond
    (identical? x y) true
    (and (number? x) (number? y))
    (let [inexact? #(or (float? %) (double? %))]
      (and (= (boolean (inexact? x)) (boolean (inexact? y)))
           (== x y)))
    (or (symbol? x) (keyword? x) (char? x) (boolean? x))
    (= x y)
    :else false))

(defn equal?
  "Returns true if `x` and `y` are structurally equal (`=`)."
  [x y]
  (= x y))

(defn member
  "Finds the first element of `lst` matching `x` (using `eq-fn`, default `equal?`)
  and returns the sublist starting at that element, or `nil` if not found."
  ([x lst] (member x lst equal?))
  ([x lst eq-fn]
   (loop [s (seq lst)]
     (when s
       (if (eq-fn x (first s))
         s
         (recur (next s)))))))

(defn memq
  "Like `member`, using `eq?` for comparison."
  [x lst]
  (member x lst eq?))

(defn memv
  "Like `member`, using `eqv?` for comparison."
  [x lst]
  (member x lst eqv?))

(defn assq
  "Finds the first pair in association list `alist` whose `car` is `eq?` to `k`,
  or returns `nil`."
  [k alist]
  (some #(when (eq? k (car %)) %) alist))

(defn assv
  "Finds the first pair in association list `alist` whose `car` is `eqv?` to `k`,
  or returns `nil`."
  [k alist]
  (some #(when (eqv? k (car %)) %) alist))

;; ---------------------------------------------------------------------------
;; Higher-Order & Control Utilities
;; ---------------------------------------------------------------------------

(defn foldl
  "Left fold over one or more lists, following Scheme/Racket argument order:
  calls `(f elem1 ... acc)` starting from `init`."
  ([f init lst]
   (reduce (fn [acc x] (f x acc)) init lst))
  ([f init lst & more]
   (loop [acc init
          seqs (map seq (cons lst more))]
     (if (every? identity seqs)
       (recur (apply f (concat (map first seqs) [acc]))
              (map next seqs))
       acc))))

(defn foldr
  "Right fold over one or more lists, following Scheme/Racket argument order:
  calls `(f elem1 ... acc)` starting from `init` at the right end."
  ([f init lst]
   (reduce (fn [acc x] (f x acc)) init (reverse lst)))
  ([f init lst & more]
   (let [len (apply min (map count (cons lst more)))
         rev-seqs (map #(reverse (take len %)) (cons lst more))]
     (apply foldl f init rev-seqs))))

(defn for-each
  "Applies `f` to corresponding elements of `lst` (and any additional lists)
  for side effects, returning `nil`."
  ([f lst]
   (doseq [x lst]
     (f x))
   nil)
  ([f lst & more]
   (loop [seqs (map seq (cons lst more))]
     (when (every? identity seqs)
       (apply f (map first seqs))
       (recur (map next seqs))))
   nil))

(defn andmap
  "Applies `pred` to elements of `lst` (and any additional lists) left to right.
  Returns `false` on the first falsy result, otherwise the last truthy result
  (or `true` if the list is empty)."
  ([pred lst]
   (loop [s (seq lst)
          res true]
     (if s
       (let [v (pred (first s))]
         (if v
           (recur (next s) v)
           false))
       res)))
  ([pred lst & more]
   (loop [seqs (map seq (cons lst more))
          res true]
     (if (every? identity seqs)
       (let [v (apply pred (map first seqs))]
         (if v
           (recur (map next seqs) v)
           false))
       res))))

(defn ormap
  "Applies `pred` to elements of `lst` (and any additional lists) left to right.
  Returns the first truthy result, or `false` if none match."
  ([pred lst]
   (loop [s (seq lst)]
     (if s
       (or (pred (first s))
           (recur (next s)))
       false)))
  ([pred lst & more]
   (loop [seqs (map seq (cons lst more))]
     (if (every? identity seqs)
       (or (apply pred (map first seqs))
           (recur (map next seqs)))
       false))))

(defn filter-map
  "Applies `f` to elements of `lst` (and any additional lists) and returns a
  sequence of the truthy results."
  ([f lst]
   (keep #(let [v (f %)] (when v v)) lst))
  ([f lst & more]
   (filter identity (apply map f lst more))))

(def compose
  "Alias for `clojure.core/comp`."
  comp)

(def curry
  "Alias for `clojure.core/partial`."
  partial)

(def negate
  "Alias for `clojure.core/complement`."
  complement)

(defn void
  "Accepts any arguments and returns `nil`."
  [& _]
  nil)

(defmacro lambda
  "Scheme alias for `fn`."
  [& body]
  `(fn ~@body))

;; ---------------------------------------------------------------------------
;; Procedures, Symbols, Strings & I/O
;; ---------------------------------------------------------------------------

(defn procedure?
  "Returns true if `x` is a function or multimethod."
  [x]
  (or (fn? x) (instance? clojure.lang.MultiFn x)))

(defn symbol->string
  "Converts symbol `sym` to its string representation."
  [sym]
  (when-not (symbol? sym)
    (throw (ex-info "Expected a symbol" {:value sym})))
  (if-let [ns-part (namespace sym)]
    (str ns-part "/" (name sym))
    (name sym)))

(defn string->symbol
  "Converts string `s` to a symbol."
  [s]
  (when-not (string? s)
    (throw (ex-info "Expected a string" {:value s})))
  (symbol s))

(defn string-length
  "Returns the length of string `s`."
  [^String s]
  (count s))

(defn string-ref
  "Returns the character at index `k` of string `s`."
  [^String s k]
  (nth s k))

(defn string-append
  "Concatenates zero or more strings."
  [& strs]
  (apply str strs))

(defn substring
  "Returns the substring of `s` from `start` to `end` (or the end of `s`)."
  ([s start] (subs s start))
  ([s start end] (subs s start end)))

(defn string->list
  "Converts string `s` to a list of characters."
  [s]
  (apply list s))

(defn list->string
  "Converts a sequence of characters `chars` to a string."
  [chars]
  (apply str chars))

(defn string=?  [s1 s2] (zero? (compare s1 s2)))
(defn string<?  [s1 s2] (neg?  (compare s1 s2)))
(defn string>?  [s1 s2] (pos?  (compare s1 s2)))
(defn string<=? [s1 s2] (<=    (compare s1 s2) 0))
(defn string>=? [s1 s2] (>=    (compare s1 s2) 0))

(defn display
  "Prints `x` to `*out*` without a trailing newline (Scheme `display`)."
  [x]
  (print x))

(defn exit
  "Exits like a scheme does"
  []
  (System/exit 0))
