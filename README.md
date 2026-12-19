# sclj

A small Clojure library providing classic Scheme built-in functions (`add1`, `sub1`, `car`, `cdr`, `null?`, `atom?`, `foldl`, `foldr`, `iota`, etc.) with zero `clojure.core` symbol conflicts. Compatible with Clojure (JVM), ClojureScript, Babashka, and jank/ClojureNative.

## Quickstart

Start a REPL with all Scheme built-ins available without a namespace prefix:

```sh
make repl       # Clojure (JVM)
make bb-repl    # Babashka
make jank-repl  # jank/ClojureNative (also starts an nREPL server)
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

Because `sclj.core` does not shadow any `clojure.core` vars, you can also `:refer :all` cleanly on Clojure (JVM), Babashka, and jank/ClojureNative:

```clojure
(ns my.app
  (:require [sclj.core :refer :all]))

(add1 (cadr '(10 20 30))) ;; => 21
```

In ClojureScript, refer functions explicitly and load the `lambda` macro with `:refer-macros`:

```clojure
(ns my.app
  (:require [sclj.core :refer [add1 cadr]]
            [sclj.core :refer-macros [lambda]]))

(add1 (cadr '(10 20 30)))   ;; => 21
((lambda [x] (* x x)) 3)    ;; => 9
```

## Runtimes

- **Clojure (JVM):** Full exact integer, ratio, and floating-point arithmetic.
- **Babashka:** Uses `src/sclj/core.cljc` directly via `--classpath src` with full test suite compatibility.
- **jank/ClojureNative:** Resolved as a `.cljc` module via `--module-path src`, with C++ interop for `expt` and `exit`.
- **ClojureScript:** Uses JavaScript numbers (IEEE-754 floats) and `js/Math.pow`; `eq?` uses `keyword-identical?` for keywords and `exit` invokes `js/process.exit` in standalone Node scripts.

## Included Built-ins

- **Arithmetic & Numbers:** `add1`, `sub1`, `expt`, `quotient`, `remainder`, `modulo`, `gcd`, `lcm`, `exact->inexact`, `inexact->exact`, `number->string`, `string->number`
- **Pairs & Lists:** `null?`, `pair?`, `atom?`, `car`, `cdr`, `caar`..`cdddr`, `cadddr`, `append`, `length`, `list-ref`, `list-tail`, `make-list`, `iota`, `build-list`
- **Equality & Search:** `eq?`, `eqv?`, `equal?`, `member`, `memq`, `memv`, `assq`, `assv`
- **Higher-Order & Control:** `foldl`, `foldr`, `for-each`, `andmap`, `ormap`, `filter-map`, `compose`, `curry`, `negate`, `void`, `lambda`
- **Procedures, Symbols, Strings & I/O:** `procedure?`, `symbol->string`, `string->symbol`, `string-length`, `string-ref`, `string-append`, `substring`, `string->list`, `list->string`, `string=?`, `string<?`, `string>?`, `string<=?`, `string>=?`, `display`, `exit`

## Running Tests

```sh
make test       # Clojure (JVM) and site checks
make test-cljs  # ClojureScript on Node
make test-bb    # Babashka
make test-jank  # jank/ClojureNative
```
