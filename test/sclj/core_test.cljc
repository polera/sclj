(ns sclj.core-test
  (:require [clojure.set :as set]
            [clojure.test :refer [deftest is testing]]
            [sclj.core :as s]))

(deftest arithmetic-test
  (testing "add1 and sub1"
    (is (= 1 (s/add1 0)))
    (is (= 42 (s/add1 41)))
    (is (= -1 (s/sub1 0)))
    (is (= 40 (s/sub1 41))))

  (testing "expt"
    (is (= 1 (s/expt 2 0)))
    (is (= 1024 (s/expt 2 10)))
    (is (= #?(:cljs 0.125 :default 1/8) (s/expt 2 -3)))
    (is (= 8.0 (s/expt 2.0 3)))
    (is (= 3.0 (s/expt 9 0.5))))

  (testing "quotient, remainder, modulo"
    (is (= 3 (s/quotient 13 4)))
    (is (= -3 (s/quotient -13 4)))
    (is (= 1 (s/remainder 13 4)))
    (is (= -1 (s/remainder -13 4)))
    (is (= 1 (s/modulo 13 4)))
    (is (= 3 (s/modulo -13 4))))

  (testing "gcd and lcm"
    (is (= 0 (s/gcd)))
    (is (= 5 (s/gcd -5)))
    (is (= 4 (s/gcd 32 -36)))
    (is (= 6 (s/gcd 12 18 24)))
    (is (= 1 (s/lcm)))
    (is (= 5 (s/lcm -5)))
    (is (= 288 (s/lcm 32 -36)))
    (is (= 0 (s/lcm 0 5)))
    (is (= 72 (s/lcm 12 18 24))))

  (testing "exactness and string conversions"
    (is (= 5.0 (s/exact->inexact 5)))
    (is (double? (s/exact->inexact 5)))
    (is (= 5 (s/inexact->exact 5.0)))
    (is (= #?(:cljs 0.5 :default 1/2) (s/inexact->exact 0.5)))
    (is (= "42" (s/number->string 42)))
    (is (= "ff" (s/number->string 255 16)))
    (is (= "1010" (s/number->string 10 2)))
    (is (= 42 (s/string->number "42")))
    (is (= 3.14 (s/string->number "3.14")))
    (is (= 255 (s/string->number "ff" 16)))
    (is (nil? (s/string->number "not-a-number")))
    (is (nil? (s/string->number "")))))

(deftest pairs-and-lists-test
  (testing "null?, pair?, atom?"
    (is (true? (s/null? nil)))
    (is (true? (s/null? '())))
    (is (true? (s/null? [])))
    (is (false? (s/null? '(1))))
    (is (false? (s/null? 42)))

    (is (true? (s/pair? '(1 2))))
    (is (true? (s/pair? [1])))
    (is (false? (s/pair? '())))
    (is (false? (s/pair? nil)))
    (is (false? (s/pair? 42)))

    (is (true? (s/atom? 42)))
    (is (true? (s/atom? 'foo)))
    (is (true? (s/atom? "hi")))
    (is (true? (s/atom? :kw)))
    (is (false? (s/atom? '())))
    (is (false? (s/atom? nil)))
    (is (false? (s/atom? '(1 2)))))

  (testing "car, cdr, and c*r accessors"
    (is (= 1 (s/car '(1 2 3))))
    (is (= '(2 3) (s/cdr '(1 2 3))))
    (is (= '() (s/cdr '(1))))
    (is (= 1 (s/caar '((1 2) 3))))
    (is (= 2 (s/cadr '(1 2 3))))
    (is (= '(2) (s/cdar '((1 2) 3))))
    (is (= '(3) (s/cddr '(1 2 3))))
    (is (= 3 (s/caddr '(1 2 3 4))))
    (is (= 4 (s/cadddr '(1 2 3 4)))))

  (testing "list operations"
    (is (= '() (s/append)))
    (is (= '(1 2 3 4) (s/append '(1 2) '(3 4))))
    (is (= 3 (s/length '(a b c))))
    (is (= 'b (s/list-ref '(a b c) 1)))
    (is (= '(b c) (s/list-tail '(a b c) 1)))
    (is (= '(nil nil nil) (s/make-list 3)))
    (is (= '(:x :x :x) (s/make-list 3 :x)))
    (is (= '(0 1 2 3) (s/iota 4)))
    (is (= '(5 6 7) (s/iota 3 5)))
    (is (= '(0 2 4 6) (s/iota 4 0 2)))
    (is (= '(0 1 4 9) (s/build-list 4 #(* % %))))))

(deftest equality-and-search-test
  (testing "eq?, eqv?, equal?"
    (let [v (vector 1 2)]
      (is (true? (s/eq? v v)))
      (is (false? (s/eq? (vector 1 2) (vector 1 2)))))
    (is (true? (s/eqv? 2 2)))
    #?(:cljs nil :default (is (false? (s/eqv? 2 2.0))))
    (is (true? (s/eqv? 'a 'a)))
    (is (false? (s/eqv? (list 1 2) (list 1 2))))
    (is (true? (s/equal? '(1 2) '(1 2)))))

  (testing "member, memq, memv, assq, assv"
    (is (= '(2 3) (s/member 2 '(1 2 3))))
    (is (nil? (s/member 9 '(1 2 3))))
    (is (= '((2) (3)) (s/member '(2) '((1) (2) (3)))))
    (is (nil? (s/memv '(2) '((1) (2) (3)))))
    (is (= '(:b :c) (s/memq :b '(:a :b :c))))
    (is (= '(:b 2) (s/assq :b '((:a 1) (:b 2) (:c 3)))))
    (is (= '(2 :two) (s/assv 2 '((1 :one) (2 :two)))))
    #?(:cljs nil :default (is (nil? (s/assv 2.0 '((1 :one) (2 :two))))))))

(deftest higher-order-test
  (testing "foldl and foldr"
    (is (= '(3 2 1) (s/foldl cons '() '(1 2 3))))
    (is (= '(1 2 3) (s/foldr cons '() '(1 2 3))))
    (is (= 32 (s/foldl (fn [a b acc] (+ (* a b) acc)) 0 '(1 2 3) '(4 5 6))))
    (is (= '([1 4] [2 5] [3 6])
           (s/foldr (fn [a b acc] (cons [a b] acc)) '() '(1 2 3) '(4 5 6)))))

  (testing "for-each"
    (let [seen (atom [])]
      (is (nil? (s/for-each #(swap! seen conj %) '(1 2 3))))
      (is (= [1 2 3] @seen)))
    (let [seen (atom [])]
      (is (nil? (s/for-each #(swap! seen conj (+ %1 %2)) '(1 2) '(10 20 30))))
      (is (= [11 22] @seen))))

  (testing "andmap, ormap, filter-map"
    (is (true? (s/andmap even? '())))
    (is (true? (s/andmap even? '(2 4 6))))
    (is (false? (s/andmap even? '(2 3 6))))
    (is (= 10 (s/andmap #(when (pos? %) (* 2 %)) '(1 3 5))))
    (is (true? (s/andmap < '(1 2 3) '(2 3 4))))

    (is (false? (s/ormap even? '())))
    (is (false? (s/ormap even? '(1 3 5))))
    (is (= 6 (s/ormap #(when (even? %) (+ % 2)) '(1 4 5))))
    (is (true? (s/ormap = '(1 2 3) '(4 2 6))))

    (is (= '(4 8) (s/filter-map #(when (even? %) (* 2 %)) '(1 2 3 4 5)))))

  (testing "compose, curry, negate, void, lambda"
    (is (= 6.0 ((s/compose s/add1 #(* % 2)) 2.5)))
    (is (= 10 ((s/curry + 4) 6)))
    (is (true? ((s/negate even?) 3)))
    (is (nil? (s/void 1 2 3)))
    (is (= 9 ((s/lambda [x] (* x x)) 3)))))

(deftest strings-symbols-io-test
  (testing "procedure?"
    (is (true? (s/procedure? inc)))
    (is (true? (s/procedure? (s/lambda [x] x))))
    (is (false? (s/procedure? :kw))))

  (testing "symbols and strings"
    (is (= "foo" (s/symbol->string 'foo)))
    (is (= "a/b" (s/symbol->string 'a/b)))
    (is (= 'foo (s/string->symbol "foo")))
    (is (= 5 (s/string-length "hello")))
    (is (= \e (s/string-ref "hello" 1)))
    (is (= "abcdef" (s/string-append "ab" "cd" "ef")))
    (is (= "ell" (s/substring "hello" 1 4)))
    (is (= '(\a \b \c) (s/string->list "abc")))
    (is (= "abc" (s/list->string '(\a \b \c))))
    (is (true? (s/string=? "abc" "abc")))
    (is (true? (s/string<? "abc" "abd")))
    (is (true? (s/string>? "abd" "abc")))
    (is (true? (s/string<=? "abc" "abc")))
    (is (true? (s/string>=? "abd" "abc"))))

  (testing "display"
    (is (= "hello" (with-out-str (s/display "hello"))))))

#?(:cljs nil
   :default
   (deftest no-core-collisions-test
     (let [core-syms (set (keys (ns-publics 'clojure.core)))
           sclj-syms (set (keys (ns-publics 'sclj.core)))]
       (is (empty? (set/intersection core-syms sclj-syms))))))
