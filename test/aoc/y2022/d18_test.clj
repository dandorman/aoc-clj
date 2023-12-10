(ns aoc.y2022.d18-test
  (:require [aoc.util :as u]
            [aoc.y2022.d18 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 18 "example"))

(def input (u/input 2022 18))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 64
                      input 4456))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 58
                      #_#_input 0))
