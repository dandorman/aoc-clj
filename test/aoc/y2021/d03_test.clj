(ns aoc.y2021.d03-test
  (:require [aoc.y2021.d03 :refer [parse-input part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer :all]))

(def example-input
  ["00100"
   "11110"
   "10110"
   "10111"
   "10101"
   "01111"
   "00111"
   "11100"
   "10000"
   "11001"
   "00010"
   "01010"])

(def input (parse-input (data/input 2021 3)))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    198 example-input
    4139586 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    230 example-input
    1800151 input))
