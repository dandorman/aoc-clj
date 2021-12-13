(ns aoc.y2021.d13-test
  (:require [aoc.y2021.d13 :refer [part-1]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input
  "6,10
0,14
9,10
0,3
10,4
4,11
6,0
6,12
4,1
0,13
10,12
3,4
3,0
8,4
1,10
2,14
8,10
9,0

fold along y=7
fold along x=5")

(def input (data/input 2021 13))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    17 example-input
    621 input))

