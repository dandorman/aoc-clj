(ns aoc.y2021.d09-test
  (:require [aoc.y2021.d09 :refer [parse-input part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input
  "2199943210
3987894921
9856789892
8767896789
9899965678")

(def input (data/input 2021 9))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    15 example-input
    462 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    1134 example-input
    1397760 input))
