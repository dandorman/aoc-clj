(ns aoc.y2023.d15-test
  (:require [aoc.util :as u]
            [aoc.y2023.d15 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 15 "example"))

(def input (u/input 2023 15))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 1320
                      input 497373))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 145
                      input 259356))
