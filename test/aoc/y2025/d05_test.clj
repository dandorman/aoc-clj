(ns aoc.y2025.d05-test
  (:require [aoc.util :as u]
            [aoc.y2025.d05 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2025 5 "example"))

(def input (u/input 2025 5))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 3
                      input 698))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 14
                      input 352807801032167))
