(ns aoc.y2021.d21-test
  (:require [aoc.util :as u]
            [aoc.y2021.d21 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 21 "example"))

(def input (u/input 2021 21))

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
