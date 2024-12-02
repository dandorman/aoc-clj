(ns aoc.y2024.d01-test
  (:require [aoc.util :as u]
            [aoc.y2024.d01 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 1 "example"))

(def input (u/input 2024 1))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 11
                      input 2742123))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 31
                      input 21328497))
