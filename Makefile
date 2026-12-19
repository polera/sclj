HUGO ?= hugo
CLOJURE ?= clojure
BB ?= bb
PYTHON ?= python3
COMPOSE ?= podman compose

.PHONY: all build test test-clojure test-site repl nrepl bb-repl bb-nrepl serve container-build container-up clean

all: build

build:
	$(HUGO) --source site --destination public --gc --minify --panicOnWarning

test: test-clojure test-site

test-clojure:
	$(CLOJURE) -M:test -e "(require 'clojure.test 'sclj.core-test) (when-not (clojure.test/successful? (clojure.test/run-tests 'sclj.core-test)) (System/exit 1))"

test-site: build
	$(PYTHON) -m unittest discover -s site/tests -p '*_test.py' -v

repl:
	$(CLOJURE) -M -e "(require '[sclj.core :refer :all])" -r

nrepl:
	$(CLOJURE) -M:nrepl -e "(require '[sclj.core :refer :all])" -m nrepl.cmdline

bb-repl:
	$(BB) --classpath src -e "(require '[sclj.core :refer :all] 'clojure.main) (clojure.main/repl)"

bb-nrepl:
	$(BB) --classpath src -e "(require '[sclj.core :refer :all] '[babashka.nrepl.server :as nrepl]) (let [s (nrepl/start-server! {:host \"127.0.0.1\" :port 1667})] (spit \".nrepl-port\" (:port s)) @(promise))"

serve:
	$(HUGO) server --source site --destination public --bind 0.0.0.0 --port 1313 --panicOnWarning

container-build:
	$(COMPOSE) build

container-up:
	$(COMPOSE) up --build

clean:
	rm -rf site/public site/resources .hugo_build.lock
