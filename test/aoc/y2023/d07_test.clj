(ns aoc.y2023.d07-test
  (:require [aoc.util :as u]
            [aoc.y2023.d07 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 7 "example"))

(def input (u/input 2023 7))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 6440
                      input 248812215))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 5905
                      input 250057090))
