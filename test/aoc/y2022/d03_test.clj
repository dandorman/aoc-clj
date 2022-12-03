(ns aoc.y2022.d03-test
  (:require [aoc.util :as u]
            [aoc.y2022.d03 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 3 "example"))

(def input (u/input 2022 3))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 157
                      input 7795))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 70
                      input 2703))
