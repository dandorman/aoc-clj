(ns aoc.y2019.d07-test
  (:require [aoc.util :as u]
            [aoc.y2019.d07 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example1-input (u/input 2019 7 "example1"))
(def example2-input (u/input 2019 7 "example2"))
(def example3-input (u/input 2019 7 "example3"))
(def example4-input (u/input 2019 7 "example4"))
(def example5-input (u/input 2019 7 "example5"))

(def input (u/input 2019 7))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example1-input 43210
                      example2-input 54321
                      example3-input 65210
                      input 255590))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example4-input 139629729
                      example5-input 18216
                      input 58285150))
