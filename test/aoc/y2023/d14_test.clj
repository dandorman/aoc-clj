(ns aoc.y2023.d14-test
  (:require [aoc.util :as u]
            [aoc.y2023.d14 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 14 "example"))

(def input (u/input 2023 14))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 136
                      input 109654))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 64
                      input 94876))
