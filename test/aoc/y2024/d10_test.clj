(ns aoc.y2024.d10-test
  (:require [aoc.util :as u]
            [aoc.y2024.d10 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 10 "example"))

(def input (u/input 2024 10))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 36
                      input 786))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 81
                      input 1722))
