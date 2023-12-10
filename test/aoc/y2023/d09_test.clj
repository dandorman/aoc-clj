(ns aoc.y2023.d09-test
  (:require [aoc.util :as u]
            [aoc.y2023.d09 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 9 "example"))

(def input (u/input 2023 9))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 114
                      input 1861775706))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 2
                      input 1082))
