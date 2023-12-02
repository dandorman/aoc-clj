(ns aoc.y2023.d02-test
  (:require [aoc.util :as u]
            [aoc.y2023.d02 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 2 "example"))

(def input (u/input 2023 2))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 8
                      input 2551))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 2286
                      input 62811))
