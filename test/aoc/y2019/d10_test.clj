(ns aoc.y2019.d10-test
  (:require [aoc.util :as u]
            [aoc.y2019.d10 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example1-input (u/input 2019 10 "example1"))
(def example2-input (u/input 2019 10 "example2"))
(def example3-input (u/input 2019 10 "example3"))
(def example4-input (u/input 2019 10 "example4"))
(def example5-input (u/input 2019 10 "example5"))

(def input (u/input 2019 10))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example1-input 8
                      example2-input 33
                      example3-input 35
                      example4-input 41
                      example5-input 210
                      input 267))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example5-input 802
                      input 1309))
