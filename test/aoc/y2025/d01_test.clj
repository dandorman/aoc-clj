(ns aoc.y2025.d01-test
  (:require [aoc.util :as u]
            [aoc.y2025.d01 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2025 1 "example"))

(def input (u/input 2025 1))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 3
                      input 1145))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 6
                      input 6561))

; 2951 is too low
