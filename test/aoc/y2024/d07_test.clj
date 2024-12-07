(ns aoc.y2024.d07-test
  (:require [aoc.util :as u]
            [aoc.y2024.d07 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 7 "example"))

(def input (u/input 2024 7))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 3749
                      input 14711933466277))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 11387
                      input 286580387663654))
