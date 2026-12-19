(ns sclj.core
  "Scheme built-in functions and utilities for Clojure, ClojureScript, Babashka, and jank.

  Designed with zero `clojure.core` symbol conflicts so it can be used via
  `(:require [sclj.core :as s])` or `(:require [sclj.core :refer :all])`."
  #?(:cljs (:require-macros [sclj.core]))
  (:require [clojure.string :as str]))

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
  falling back to floating-point exponentiation otherwise."
  [base exp]
  #?(:cljs
     (js/Math.pow base exp)
     :default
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
       #?(:clj (/ 1 (expt base (- exp)))
          :jank (let [d (expt base (- exp))]
                  (if (integer? d)
                    (read-string (str "1/" d))
                    (/ 1 d))))

       :else
       #?(:clj (Math/pow (double base) (double exp))
          :jank (cpp/pow (cpp/cast cpp/double (double base))
                         (cpp/cast cpp/double (double exp)))))))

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
    (abs (#?(:cljs * :default *') (quot a (gcd-2 a b)) b))))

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
  #?(:clj
     (let [r (rationalize n)]
       (if (and (ratio? r) (= 1 (denominator r)))
         (numerator r)
         r))
     :cljs
     n
     :jank
     (cond
       (or (integer? n) (ratio? n)) n
       :else
       (let [d (double n)]
         (loop [scaled d
                denom 1
                steps 0]
           (let [whole (long scaled)]
             (if (or (== scaled whole) (>= steps 53))
               (if (= denom 1)
                 whole
                 (read-string (str whole "/" denom)))
               (recur (* scaled 2.0) (* denom 2) (inc steps)))))))))

#?(:jank
   (def ^:private radix-digits "0123456789abcdefghijklmnopqrstuvwxyz")
   :cljs
   (def ^:private radix-digits "0123456789abcdefghijklmnopqrstuvwxyz"))

#?(:jank
   (defn- integer->radix-string [n radix]
     (when (or (< radix 2) (> radix 36))
       (throw (ex-info "Radix must be between 2 and 36" {:radix radix})))
     (if (zero? n)
       "0"
       (let [neg (neg? n)]
         (loop [v (abs n)
                chars '()]
           (if (zero? v)
             (apply str (if neg (cons \- chars) chars))
             (recur (quot v radix)
                    (cons (nth radix-digits (rem v radix)) chars))))))))

#?(:jank
   (defn- parse-radix-string [s radix]
     (when (and (>= radix 2) (<= radix 36))
       (let [s (str/lower-case s)
             neg (= \- (first s))
             digits (if (or neg (= \+ (first s))) (subs s 1) s)]
         (when (seq digits)
           (loop [cs (seq digits)
                  acc 0]
             (if-not cs
               (if neg (- acc) acc)
               (let [idx (str/index-of radix-digits (first cs))]
                 (when (and idx (< idx radix))
                   (recur (next cs) (+ (*' acc radix) idx))))))))))
   :cljs
   (defn- parse-radix-string [s radix]
     (when (and (>= radix 2) (<= radix 36))
       (let [s (str/lower-case s)
             neg (= "-" (first s))
             digits (if (or neg (= "+" (first s))) (subs s 1) s)]
         (when (seq digits)
           (loop [cs (seq digits)
                  acc 0]
             (if-not cs
               (if neg (- acc) acc)
               (let [idx (str/index-of radix-digits (first cs))]
                 (when (and idx (< idx radix))
                   (recur (next cs) (+ (* acc radix) idx)))))))))))

(defn number->string
  "Converts number `n` to a string, optionally in base `radix` (2-36, integers only)."
  ([n] (str n))
  ([n radix]
   (when-not (integer? n)
     (throw (ex-info "Radix conversion requires an integer" {:n n :radix radix})))
   #?(:clj
      (if (instance? clojure.lang.BigInt n)
        (.toString (biginteger n) (int radix))
        (Long/toString (long n) (int radix)))
      :cljs
      (do
        (when (or (< radix 2) (> radix 36))
          (throw (ex-info "Radix must be between 2 and 36" {:radix radix})))
        (.toString n radix))
      :jank
      (integer->radix-string n radix))))

(defn string->number
  "Parses string `s` as a number, optionally in base `radix` (2-36).
  Returns `nil` if `s` cannot be parsed as a valid number."
  ([s]
   (when (string? s)
     (let [s (str/trim s)]
       (when (seq s)
         #?(:clj
            (or (try (Long/parseLong s) (catch NumberFormatException _ nil))
                (try (BigInteger. s) (catch NumberFormatException _ nil))
                (try (Double/parseDouble s) (catch NumberFormatException _ nil)))
            :cljs
            (let [n (js/Number s)]
              (when-not (js/isNaN n) n))
            :jank
            (or (parse-long s)
                (parse-double s)))))))
  ([s radix]
   (when (string? s)
     (let [s (str/trim s)]
       (when (seq s)
         #?(:clj
            (or (try (Long/parseLong s (int radix)) (catch NumberFormatException _ nil))
                (try (BigInteger. s (int radix)) (catch NumberFormatException _ nil)))
            :cljs
            (parse-radix-string s radix)
            :jank
            (parse-radix-string s radix)))))))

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

(defn caar
  "Returns `(car (car x))`."
  [x]
  (car (car x)))

(defn cadr
  "Returns `(car (cdr x))`, the second element of `x`."
  [x]
  (car (cdr x)))

(defn cdar
  "Returns `(cdr (car x))`."
  [x]
  (cdr (car x)))

(defn cddr
  "Returns `(cdr (cdr x))`, dropping the first two elements of `x`."
  [x]
  (cdr (cdr x)))

(defn caaar
  "Returns `(car (car (car x)))`."
  [x]
  (car (car (car x))))

(defn caadr
  "Returns `(car (car (cdr x)))`."
  [x]
  (car (car (cdr x))))

(defn cadar
  "Returns `(car (cdr (car x)))`."
  [x]
  (car (cdr (car x))))

(defn caddr
  "Returns `(car (cdr (cdr x)))`, the third element of `x`."
  [x]
  (car (cdr (cdr x))))

(defn cdaar
  "Returns `(cdr (car (car x)))`."
  [x]
  (cdr (car (car x))))

(defn cdadr
  "Returns `(cdr (car (cdr x)))`."
  [x]
  (cdr (car (cdr x))))

(defn cddar
  "Returns `(cdr (cdr (car x)))`."
  [x]
  (cdr (cdr (car x))))

(defn cdddr
  "Returns `(cdr (cdr (cdr x)))`, dropping the first three elements of `x`."
  [x]
  (cdr (cdr (cdr x))))

(defn cadddr
  "Returns `(car (cdr (cdr (cdr x))))`, the fourth element of `x`."
  [x]
  (car (cdr (cdr (cdr x)))))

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

(defn eq?
  "Returns true if `x` and `y` are the exact same object (`identical?`).
  Note: unlike Scheme, Clojure symbols are not interned; use `eqv?` or `equal?`
  for value equality of symbols."
  [x y]
  #?(:cljs (or (identical? x y)
               (and (keyword? x) (keyword? y) (keyword-identical? x y)))
     :default (identical? x y)))

(defn eqv?
  "Returns true if `x` and `y` are operationally equivalent:
  identical objects, equal primitives/symbols/keywords, or numbers with both
  equal value and matching exactness."
  [x y]
  (cond
    (identical? x y) true
    (and (number? x) (number? y))
    #?(:cljs (== x y)
       :default
       (let [inexact? #(or (float? %) (double? %))]
         (and (= (boolean (inexact? x)) (boolean (inexact? y)))
              (== x y))))
    (or (symbol? x) (keyword? x) #?(:cljs false :default (char? x)) (boolean? x))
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
   (if-let [s (seq lst)]
     (loop [s s]
       (let [v (pred (first s))]
         (if v
           (if-let [nxt (next s)]
             (recur nxt)
             v)
           false)))
     true))
  ([pred lst & more]
   (let [seqs (map seq (cons lst more))]
     (if (every? identity seqs)
       (loop [seqs seqs]
         (let [v (apply pred (map first seqs))]
           (if v
             (let [nxts (map next seqs)]
               (if (every? identity nxts)
                 (recur nxts)
                 v))
             false)))
       true))))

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

#?(:cljs nil
   :default
   (defmacro lambda
     "Scheme alias for `fn`."
     [& body]
     `(fn ~@body)))

(defn procedure?
  "Returns true if `x` is a function or multimethod."
  [x]
  (or (fn? x)
      #?(:clj (instance? clojure.lang.MultiFn x)
         :cljs (instance? MultiFn x)
         :jank (= "multi_function" (str (type x))))))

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
  [s]
  (count s))

(defn string-ref
  "Returns the character at index `k` of string `s`."
  [s k]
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

(defn string=?
  "Returns true if string `s1` is lexicographically equal to `s2`."
  [s1 s2]
  (zero? (compare s1 s2)))

(defn string<?
  "Returns true if string `s1` is lexicographically less than `s2`."
  [s1 s2]
  (neg? (compare s1 s2)))

(defn string>?
  "Returns true if string `s1` is lexicographically greater than `s2`."
  [s1 s2]
  (pos? (compare s1 s2)))

(defn string<=?
  "Returns true if string `s1` is lexicographically less than or equal to `s2`."
  [s1 s2]
  (<= (compare s1 s2) 0))

(defn string>=?
  "Returns true if string `s1` is lexicographically greater than or equal to `s2`."
  [s1 s2]
  (>= (compare s1 s2) 0))

(defn display
  "Prints `x` to `*out*` without a trailing newline (Scheme `display`)."
  [x]
  (print x))

#?(:jank
   (defn- terminate []
     (cpp/std.exit (cpp/int. 0))))

(defn exit
  "Exits like a scheme does"
  []
  #?(:clj (System/exit 0)
     :cljs (when (and (exists? js/process) (.-exit js/process))
             (.exit js/process 0))
     :jank (terminate)))
