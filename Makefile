HUGO ?= hugo
CLOJURE ?= clojure
BB ?= bb
JANK ?= jank
NODE ?= node
PYTHON ?= python3
COMPOSE ?= podman compose

.PHONY: all build test test-clojure test-cljs test-bb test-jank test-site repl nrepl cljs-repl bb-repl bb-nrepl jank-repl serve container-build container-up clean

all: build

build:
	$(HUGO) --source site --destination public --gc --minify --panicOnWarning

test: test-clojure test-site

test-clojure:
	$(CLOJURE) -M:test -e "(require 'clojure.test 'sclj.core-test) (when-not (clojure.test/successful? (clojure.test/run-tests 'sclj.core-test)) (System/exit 1))"

test-cljs:
	$(CLOJURE) -M:test:cljs -m cljs.main -t node -d target/cljs-test -o target/cljs-test/main.js -c sclj.test-runner
	$(NODE) target/cljs-test/main.js

test-bb:
	$(BB) --classpath src:test -e "(require 'clojure.test 'sclj.core-test) (when-not (clojure.test/successful? (clojure.test/run-tests 'sclj.core-test)) (System/exit 1))"

test-jank:
	$(JANK) --module-path src:test run-main sclj.test-runner

test-site: build
	$(PYTHON) -m unittest discover -s site/tests -p '*_test.py' -v

repl:
	$(CLOJURE) -M -e "(require '[sclj.core :refer :all])" -r

nrepl:
	$(CLOJURE) -M:nrepl -e "(require '[sclj.core :refer :all])" -m nrepl.cmdline

cljs-repl:
	$(CLOJURE) -M:cljs -e "(require 'sclj.core 'cljs.main 'cljs.repl) (let [syms (vec (remove #{'lambda} (sort (keys (ns-publics 'sclj.core))))) orig-read cljs.repl/repl-read] (with-redefs [cljs.repl/repl-read (fn [request-prompt request-exit & more] (let [form (apply orig-read request-prompt request-exit more)] (if (or (= form '(exit)) (= form '(sclj.core/exit))) request-exit form)))] (cljs.main/-main \"-re\" \"node\" \"-d\" \"target/cljs-repl\" \"-e\" (str \"(require '[sclj.core :refer \" syms \"] '[sclj.core :refer-macros [lambda]])\") \"-r\")))"

bb-repl:
	$(BB) --classpath src -e "(require '[sclj.core :refer :all] 'clojure.main) (clojure.main/repl)"

bb-nrepl:
	$(BB) --classpath src -e "(require '[sclj.core :refer :all] '[babashka.nrepl.server :as nrepl]) (let [s (nrepl/start-server! {:host \"127.0.0.1\" :port 1667})] (spit \".nrepl-port\" (:port s)) @(promise))"

jank-repl:
	$(JANK) --module-path src repl sclj.core

serve:
	$(HUGO) server --source site --destination public --bind 0.0.0.0 --port 1313 --panicOnWarning

container-build:
	$(COMPOSE) build

container-up:
	$(COMPOSE) up --build

clean:
	rm -rf site/public site/resources .hugo_build.lock
