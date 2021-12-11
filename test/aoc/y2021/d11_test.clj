(ns aoc.y2021.d11-test
  (:require [aoc.y2021.d11 :refer [part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input
  "5483143223
2745854711
5264556173
6141336146
6357385478
4167524645
2176841721
6882881134
4846848554
5283751526")

(def input (data/input 2021 11))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    1656 example-input
    1755 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    195 example-input
    212 input))
