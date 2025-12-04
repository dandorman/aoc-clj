(ns aoc.y2025.d03-test
  (:require [aoc.util :as u]
            [aoc.y2025.d03 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2025 3 "example"))

(def input (u/input 2025 3))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 357
                      input 17263))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 3121910778619
                      input 170731717900423))
