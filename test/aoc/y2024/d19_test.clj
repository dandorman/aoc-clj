(ns aoc.y2024.d19-test
  (:require [aoc.util :as u]
            [aoc.y2024.d19 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 19 "example"))

(def input (u/input 2024 19))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 6
                      input 355))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 16
                      input 732978410442050))
