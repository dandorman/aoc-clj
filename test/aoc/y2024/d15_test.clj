(ns aoc.y2024.d15-test
  (:require [aoc.util :as u]
            [aoc.y2024.d15 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 15 "example"))

(def input (u/input 2024 15))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      (u/input 2024 15 "p1.example1") 2028
                      example-input 10092
                      input 1486930))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 9021
                      input 1492011))
