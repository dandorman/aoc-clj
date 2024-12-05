(ns aoc.y2024.d05-test
  (:require [aoc.util :as u]
            [aoc.y2024.d05 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 5 "example"))

(def input (u/input 2024 5))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 143
                      input 5955))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 123
                      input 4030))
