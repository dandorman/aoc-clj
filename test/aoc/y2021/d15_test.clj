(ns aoc.y2021.d15-test
  (:require [aoc.y2021.d15 :refer [part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input
  "1163751742
1381373672
2136511328
3694931569
7463417111
1319128137
1359912421
3125421639
1293138521
2311944581")

(def input (data/input 2021 15))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    40 example-input
    824 input))

(deftest ^:slow part-2-test
  (are [out in]
    (= out (part-2 in))
    315 example-input
    3063 input))
