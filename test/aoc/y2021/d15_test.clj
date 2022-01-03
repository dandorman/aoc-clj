(ns aoc.y2021.d15-test
  (:require [aoc.util :as u]
            [aoc.y2021.d15 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 15 "example"))

(def input (u/input 2021 15))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    40 example-input
    824 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    315 example-input
    3063 input))
