(ns aoc.y2025.d02-test
  (:require [aoc.util :as u]
            [aoc.y2025.d02 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2025 2 "example"))

(def input (u/input 2025 2))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 1227775554
                      input 18700015741))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 4174379265
                      input 20077272987))
