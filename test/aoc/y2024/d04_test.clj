(ns aoc.y2024.d04-test
  (:require [aoc.util :as u]
            [aoc.y2024.d04 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2024 4 "example"))

(def input (u/input 2024 4))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 18
                      input 2547))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 9
                      input 1939))
