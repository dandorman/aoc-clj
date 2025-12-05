(ns aoc.y2025.d04-test
  (:require [aoc.util :as u]
            [aoc.y2025.d04 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2025 4 "example"))

(def input (u/input 2025 4))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 13
                      input 1495))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 43
                      input 8768))
