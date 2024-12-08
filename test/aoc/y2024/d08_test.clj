(ns aoc.y2024.d08-test
  (:require [aoc.util :as u]
            [aoc.y2024.d08 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 8 "example"))

(def input (u/input 2024 8))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 14
                      input 295))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 34
                      input 1034))
