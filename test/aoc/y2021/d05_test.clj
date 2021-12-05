(ns aoc.y2021.d05-test
  (:require [aoc.y2021.d05 :refer [parse-input part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input
  "0,9 -> 5,9
8,0 -> 0,8
9,4 -> 3,4
2,2 -> 2,1
7,0 -> 7,4
6,4 -> 2,0
0,9 -> 2,9
3,4 -> 1,4
0,0 -> 8,8
5,5 -> 8,2")

(def input (data/input 2021 5))

(time (parse-input input))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    5 example-input
    4655 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    12 example-input
    20500 input))
