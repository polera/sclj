# sclj

A small Clojure library providing classic Scheme built-in functions (`add1`, `sub1`, `car`, `cdr`, `null?`, `atom?`, `foldl`, `foldr`, `iota`, etc.) with zero `clojure.core` symbol conflicts. Compatible with Clojure (JVM), ClojureScript, Babashka, and jank.

## Quickstart

Start a REPL with all Scheme built-ins available without a namespace prefix:

```sh
make repl       # Clojure (JVM)
make bb-repl    # Babashka
make jank-repl  # jank (also starts an nREPL server)
make cljs-repl  # ClojureScript on Node
```

For editor integration on JVM Clojure or Babashka, start an nREPL server with `make nrepl` or `make bb-nrepl`.

```clojure
user=> (add1 (cadr '(10 20 30)))
21
user=> (iota 5 1 2)
(1 3 5 7 9)
```

## Usage

```clojure
(require '[sclj.core :as s])

(s/add1 41)              ;; => 42
(s/sub1 42)              ;; => 41
(s/cadr '(1 2 3))        ;; => 2
(s/atom? 'foo)           ;; => true
(s/iota 5 1 2)           ;; => (1 3 5 7 9)
(s/foldr cons '() [1 2]) ;; => (1 2)
```

Because `sclj.core` does not shadow any `clojure.core` vars, you can also `:refer :all` cleanly:

```clojure
(ns my.app
  (:require [sclj.core :refer :all]))

(add1 (cadr '(10 20 30))) ;; => 21
```

## Included Built-ins

- **Arithmetic & Numbers:** `add1`, `sub1`, `expt`, `quotient`, `remainder`, `modulo`, `gcd`, `lcm`, `exact->inexact`, `inexact->exact`, `number->string`, `string->number`
- **Pairs & Lists:** `null?`, `pair?`, `atom?`, `car`, `cdr`, `caar`..`cdddr`, `cadddr`, `append`, `length`, `list-ref`, `list-tail`, `make-list`, `iota`, `build-list`
- **Equality & Search:** `eq?`, `eqv?`, `equal?`, `member`, `memq`, `memv`, `assq`, `assv`
- **Higher-Order & Control:** `foldl`, `foldr`, `for-each`, `andmap`, `ormap`, `filter-map`, `compose`, `curry`, `negate`, `void`, `lambda`
- **Procedures, Symbols, Strings & I/O:** `procedure?`, `symbol->string`, `string->symbol`, `string-length`, `string-ref`, `string-append`, `substring`, `string->list`, `list->string`, `string=?`, `string<?`, `string>?`, `string<=?`, `string>=?`, `display`

## Running Tests

```sh
clojure -M:test -e "(require 'clojure.test 'sclj.core-test) (when-not (clojure.test/successful? (clojure.test/run-tests 'sclj.core-test)) (System/exit 1))"
```
