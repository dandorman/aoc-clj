(ns aoc.y2019.d03-test
  (:require [aoc.util :as u]
            [aoc.y2019.d03 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2019 3 "example"))

(def input (u/input 2019 3))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 6
                      input 768))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 30
                      input 8684))
