(ns aoc.y2023.d12-test
  (:require [aoc.util :as u]
            [aoc.y2023.d12 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 12 "example"))

(def input (u/input 2023 12))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 21
                      input 7460))

(deftest ^:slow part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 525152
                      input 0))
