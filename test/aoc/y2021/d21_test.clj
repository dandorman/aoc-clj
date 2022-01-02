(ns aoc.y2021.d21-test
  (:require [aoc.y2021.d21 :refer [part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input
  "Player 1 starting position: 4
Player 2 starting position: 8")

(def input (data/input 2021 21))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    739785 example-input
    598416 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    444356092776315 example-input
    27674034218179 input))
