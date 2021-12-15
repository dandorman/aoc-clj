(ns aoc.y2021.d14-test
  (:require [aoc.y2021.d14 :refer [part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input
  "NNCB

CH -> B
HH -> N
CB -> H
NH -> C
HB -> C
HC -> B
HN -> C
NN -> C
BH -> H
NC -> B
NB -> B
BN -> B
BB -> N
BC -> B
CC -> N
CN -> C")

(def input (data/input 2021 14))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    1588 example-input
    2967 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    2188189693529 example-input
    3692219987038 input))
