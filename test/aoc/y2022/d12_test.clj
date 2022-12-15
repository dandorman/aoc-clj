(ns aoc.y2022.d12-test
  (:require [aoc.util :as u]
            [aoc.y2022.d12 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 12 "example"))

(def input (u/input 2022 12))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 31
                      input 456))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 29
                      input 454))
